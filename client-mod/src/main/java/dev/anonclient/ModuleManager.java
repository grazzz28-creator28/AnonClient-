package dev.anonclient;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public final class ModuleManager {
    public static final class ModuleInfo {
        public final String name;
        public final String category;
        public final String description;
        private boolean enabled;

        private ModuleInfo(String name, String category, String description, boolean enabled) {
            this.name = name;
            this.category = category;
            this.description = description;
            this.enabled = enabled;
        }

        public boolean isEnabled() {
            return enabled;
        }
    }

    private final Map<String, ModuleInfo> modules = new LinkedHashMap<>();
    private Double originalGamma;
    private int originalFov;
    private boolean zoomWasApplied;
    private int respawnCooldown;
    private int toolOriginalSlot = -1;
    private int toolSelectedSlot = -1;

    public void registerDefaults() {
        register("TriggerBot", "Combat", "Атакует цель под прицелом при удержании ЛКМ.", false);
        register("AutoTool", "Combat", "Выбирает лучший инструмент при добыче блока.", false);
        register("AutoSprint", "Movement", "Автоматически включает бег при движении вперёд.", false);
        register("Fullbright", "Render", "Устанавливает максимальную штатную гамму Minecraft и восстанавливает исходное значение.", false);
        register("Coordinates", "Render", "Показывает текущие координаты.", true);
        register("FPS Counter", "Render", "Показывает текущий FPS.", true);
        register("Potion Status", "Render", "Показывает активные эффекты и оставшееся время.", true);
        register("Armor HUD", "Render", "Показывает надетую броню.", true);
        register("Totem Counter", "Render", "Считает тотемы в инвентаре.", true);
        register("Active Modules", "Render", "Показывает список включённых модулей.", true);
        register("Target HUD", "Render", "Показывает имя и здоровье сущности прямо под прицелом.", false);
        register("Speedometer", "Render", "Показывает горизонтальную скорость игрока.", false);
        register("AutoRespawn", "Player", "Запрашивает возрождение после смерти.", false);
        register("Inventory HUD", "Player", "Показывает иконки предметов хотбара в нижней части экрана.", false);
        register("Zoom", "Misc", "Удерживай C для плавного приближения.", false);
    }

    private void register(String name, String category, String description, boolean enabled) {
        modules.put(name, new ModuleInfo(name, category, description, enabled));
    }

    public boolean contains(String name) {
        return modules.containsKey(name);
    }

    public boolean isEnabled(String name) {
        ModuleInfo info = modules.get(name);
        return info != null && info.enabled;
    }

    public String description(String name) {
        ModuleInfo info = modules.get(name);
        return info == null ? "Этот модуль ещё не реализован." : info.description;
    }

    public List<String> namesFor(String category) {
        List<String> result = new ArrayList<>();
        for (ModuleInfo info : modules.values()) {
            if (info.category.equalsIgnoreCase(category)) result.add(info.name);
        }
        return result;
    }

    public List<String> enabledNames() {
        List<String> result = new ArrayList<>();
        for (ModuleInfo info : modules.values()) {
            if (info.enabled) result.add(info.name);
        }
        return result;
    }

    public void toggle(String name, Path runDirectory) {
        ModuleInfo info = modules.get(name);
        if (info == null) return;
        info.enabled = !info.enabled;
        if (!info.enabled && name.equals("Fullbright")) restoreGamma();
        save(runDirectory);
    }

    public void setEnabled(String name, boolean enabled) {
        ModuleInfo info = modules.get(name);
        if (info != null) info.enabled = enabled;
    }

    public void setZoomKeyDown(boolean down, MinecraftClient client) {
        if (!isEnabled("Zoom") || !down || client.currentScreen != null) {
            restoreFov(client);
            return;
        }
        if (client.player == null) return;
        if (!zoomWasApplied) {
            originalFov = client.options.getFov().getValue();
            zoomWasApplied = true;
        }
        int target = Math.max(25, Math.round(originalFov * 0.42f));
        int current = client.options.getFov().getValue();
        int next = current + Math.round((target - current) * 0.35f);
        client.options.getFov().setValue(next == current && current != target ? target : next);
    }

    private void restoreFov(MinecraftClient client) {
        if (!zoomWasApplied) return;
        int current = client.options.getFov().getValue();
        int delta = originalFov - current;
        if (Math.abs(delta) <= 1) {
            client.options.getFov().setValue(originalFov);
            zoomWasApplied = false;
            return;
        }
        int step = Math.max(1, Math.round(Math.abs(delta) * 0.35f));
        client.options.getFov().setValue(current + Integer.signum(delta) * step);
    }

    private void restoreGamma() {
        if (originalGamma != null) {
            MinecraftClient.getInstance().options.getGamma().setValue(originalGamma);
            originalGamma = null;
        }
    }

    public void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            restoreGamma();
            restoreFov(client);
            return;
        }

        // Fullbright is a client-side gamma setting; restore the user's value on disable/disconnect.
        if (isEnabled("Fullbright")) {
            if (originalGamma == null) originalGamma = client.options.getGamma().getValue();
            if (client.options.getGamma().getValue() < 0.99) {
                client.options.getGamma().setValue(1.0);
            }
        } else {
            restoreGamma();
        }

        // AutoSprint follows normal forward input and respects sneaking/item use.
        if (isEnabled("AutoSprint")) {
            boolean canSprint = client.player.input.hasForwardMovement()
                    && !client.player.isSneaking()
                    && !client.player.isUsingItem()
                    && !client.player.isTouchingWater();
            if (canSprint && !client.player.isSprinting()) client.player.setSprinting(true);
        }

        // AutoTool only changes the hotbar while the player is actively mining a targeted block.
        tickAutoTool(client);

        // TriggerBot attacks only the entity already under the crosshair, while the player holds LMB.
        if (isEnabled("TriggerBot")
                && client.options.attackKey.isPressed()
                && client.crosshairTarget instanceof EntityHitResult entityHit
                && client.interactionManager != null
                && client.player.getAttackCooldownProgress(0.5f) >= 1.0f) {
            if (entityHit.getEntity() instanceof LivingEntity target
                    && target != client.player
                    && !target.isDead()
                    && !target.isSpectator()) {
                client.interactionManager.attackEntity(client.player, target);
                client.player.swingHand(Hand.MAIN_HAND);
            }
        }

        // AutoRespawn waits until the death screen is present, then asks the client to respawn.
        if (respawnCooldown > 0) respawnCooldown--;
        if (isEnabled("AutoRespawn")
                && respawnCooldown == 0
                && client.player.isDead()
                && client.currentScreen instanceof DeathScreen) {
            client.player.requestRespawn();
            respawnCooldown = 30;
        }
    }

    private void tickAutoTool(MinecraftClient client) {
        boolean mining = isEnabled("AutoTool")
                && client.options.attackKey.isPressed()
                && client.crosshairTarget instanceof BlockHitResult
                && client.interactionManager != null;

        if (!mining) {
            if (toolOriginalSlot >= 0
                    && client.player.getInventory().getSelectedSlot() == toolSelectedSlot) {
                client.player.getInventory().setSelectedSlot(toolOriginalSlot);
            }
            toolOriginalSlot = -1;
            toolSelectedSlot = -1;
            return;
        }

        BlockHitResult hit = (BlockHitResult) client.crosshairTarget;
        BlockState state = client.world.getBlockState(hit.getBlockPos());
        PlayerInventory inventory = client.player.getInventory();
        int bestSlot = inventory.getSelectedSlot();
        float bestSpeed = inventory.getStack(bestSlot).getMiningSpeedMultiplier(state);

        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getStack(slot);
            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = slot;
            }
        }

        if (bestSlot != inventory.getSelectedSlot()) {
            if (toolOriginalSlot < 0) toolOriginalSlot = inventory.getSelectedSlot();
            inventory.setSelectedSlot(bestSlot);
            toolSelectedSlot = bestSlot;
        }
    }

    public void renderHud(MinecraftClient client, DrawContext context) {
        if (client.player == null || client.world == null || client.currentScreen != null) return;

        int x = 10;
        int y = 10;
        int line = 12;

        if (isEnabled("Coordinates")) {
            context.drawText(client.textRenderer,
                    String.format("XYZ  %.1f  %.1f  %.1f", client.player.getX(), client.player.getY(), client.player.getZ()),
                    x, y, 0xFFE7E0F2, true);
            y += line;
        }
        if (isEnabled("FPS Counter")) {
            context.drawText(client.textRenderer, "FPS  " + client.getCurrentFps(),
                    x, y, 0xFFB88BFF, true);
            y += line;
        }
        if (isEnabled("Speedometer")) {
            double speed = Math.sqrt(client.player.getVelocity().x * client.player.getVelocity().x
                    + client.player.getVelocity().z * client.player.getVelocity().z) * 20.0;
            context.drawText(client.textRenderer, String.format(java.util.Locale.ROOT, "Speed  %.2f m/s", speed),
                    x, y, 0xFFE7E0F2, true);
            y += line;
        }
        if (isEnabled("Totem Counter")) {
            int total = 0;
            PlayerInventory inventory = client.player.getInventory();
            for (int i = 0; i < inventory.size(); i++) {
                ItemStack stack = inventory.getStack(i);
                if (stack.isOf(Items.TOTEM_OF_UNDYING)) total += stack.getCount();
            }
            context.drawText(client.textRenderer, "Totems  " + total, x, y, 0xFFE7E0F2, true);
            y += line;
        }
        if (isEnabled("Potion Status")) {
            for (StatusEffectInstance effect : client.player.getStatusEffects()) {
                if (y > context.getScaledWindowHeight() - 24) break;
                String name = net.minecraft.text.Text.translatable(effect.getTranslationKey()).getString();
                int seconds = Math.max(0, effect.getDuration() / 20);
                String duration = String.format("%d:%02d", seconds / 60, seconds % 60);
                context.drawText(client.textRenderer, name + "  " + duration,
                        x, y, 0xFFD4C8E6, true);
                y += line;
            }
        }
        if (isEnabled("Armor HUD")) {
            int armorY = context.getScaledWindowHeight() - 28;
            EquipmentSlot[] armorSlots = {
                    EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
            };
            for (int i = 0; i < armorSlots.length; i++) {
                ItemStack stack = client.player.getEquippedStack(armorSlots[i]);
                if (!stack.isEmpty()) context.drawItem(stack, 10 + i * 22, armorY);
            }
        }
        if (isEnabled("Active Modules")) {
            List<String> active = enabledNames();
            int right = context.getScaledWindowWidth() - 8;
            int top = 10;
            for (String name : active) {
                int textWidth = client.textRenderer.getWidth(name);
                context.drawText(client.textRenderer, name, right - textWidth, top, 0xFFB88BFF, true);
                top += line;
            }
        }
        if (isEnabled("Target HUD") && client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target && target != client.player) {
            String targetName = target.getName().getString();
            String health = String.format(java.util.Locale.ROOT, "%.1f HP", Math.max(0.0f, target.getHealth()));
            int width = Math.max(client.textRenderer.getWidth(targetName), client.textRenderer.getWidth(health)) + 16;
            int left = (context.getScaledWindowWidth() - width) / 2;
            int top = context.getScaledWindowHeight() / 2 + 28;
            context.fill(left, top, left + width, top + 28, 0xB8100E18);
            context.drawText(client.textRenderer, targetName, left + 8, top + 5, 0xFFE7E0F2, true);
            context.drawText(client.textRenderer, health, left + 8, top + 16, 0xFFB88BFF, true);
        }
        if (isEnabled("Inventory HUD")) {
            int slotSize = 22;
            int gap = 2;
            int totalWidth = 9 * slotSize + 8 * gap;
            int left = (context.getScaledWindowWidth() - totalWidth) / 2;
            int top = context.getScaledWindowHeight() - 42;
            for (int slot = 0; slot < 9; slot++) {
                int cellX = left + slot * (slotSize + gap);
                int bg = client.player.getInventory().getSelectedSlot() == slot ? 0xD0442D5B : 0xA91A1A22;
                context.fill(cellX, top, cellX + slotSize, top + slotSize, bg);
                context.drawItem(client.player.getInventory().getStack(slot), cellX + 3, top + 3);
            }
        }
    }

    public void load(Path runDirectory) {
        Path file = configFile(runDirectory);
        if (!Files.exists(file)) return;
        Properties properties = new Properties();
        try (var input = Files.newInputStream(file)) {
            properties.load(input);
            for (ModuleInfo info : modules.values()) {
                String value = properties.getProperty(info.name);
                if (value != null) info.enabled = Boolean.parseBoolean(value);
            }
        } catch (IOException exception) {
            System.err.println("[AnonClient] Config load failed: " + exception.getMessage());
        }
    }

    public void save(Path runDirectory) {
        Path file = configFile(runDirectory);
        Properties properties = new Properties();
        for (ModuleInfo info : modules.values()) {
            properties.setProperty(info.name, Boolean.toString(info.enabled));
        }
        try {
            Files.createDirectories(file.getParent());
            try (var output = Files.newOutputStream(file)) {
                properties.store(output, "AnonClient module configuration");
            }
        } catch (IOException exception) {
            System.err.println("[AnonClient] Config save failed: " + exception.getMessage());
        }
    }

    private Path configFile(Path runDirectory) {
        return runDirectory.resolve("config").resolve("anonclient").resolve("modules.properties");
    }
}
