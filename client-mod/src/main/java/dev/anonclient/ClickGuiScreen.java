package dev.anonclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.text.Text;

import java.util.List;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL = 0xE9121218;
    private static final int PANEL_DARK = 0xEE0D0D12;
    private static final int PANEL_LIGHT = 0xF01B1B25;
    private static final int BORDER = 0xFF30303B;
    private static final int PURPLE = 0xFF9B68E8;
    private static final int PURPLE_DARK = 0xFF49305F;
    private static final int WHITE = 0xFFE7E5EC;
    private static final int MUTED = 0xFF96939F;
    private static final int GREEN = 0xFF72C99B;

    private String category = "Combat";
    private String selectedModule = "TriggerBot";
    private boolean draggingMain;
    private int mainOffsetX;
    private int mainOffsetY;
    private float openProgress;
    private long lastFrameNanos = System.nanoTime();

    public ClickGuiScreen() {
        super(Text.literal("AnonClient"));
    }

    private int sx(int x) { return x * width / 1280; }
    private int sy(int y) { return y * height / 720; }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        float seconds = Math.min(0.05f, (now - lastFrameNanos) / 1_000_000_000.0f);
        lastFrameNanos = now;
        openProgress = Math.min(1.0f, openProgress + seconds / 0.20f);
        float eased = 1.0f - (float)Math.pow(1.0f - openProgress, 3.0f);

        ctx.fill(0, 0, width, height, (Math.round(0x66 * eased) << 24));

        var matrices = ctx.getMatrices();
        matrices.pushMatrix();
        float scale = 0.975f + 0.025f * eased;
        matrices.translate(width / 2.0f, height / 2.0f);
        matrices.scale(scale, scale);
        matrices.translate(-width / 2.0f, -height / 2.0f);

        MinecraftClient client = MinecraftClient.getInstance();

        // Compact top status + notifications.
        panel(ctx, 20, 20, 215, 20, PANEL_DARK);
        txt(ctx, "◈  ANONCLIENT     ▣ " + client.getCurrentFps() + " FPS", 29, 26, WHITE);
        panel(ctx, 300, 34, 210, 143, PANEL);
        heading(ctx, "Notifications", 311, 47);
        txt(ctx, "Client ready", 311, 69, GREEN);
        txt(ctx, "Config: default", 311, 92, MUTED);
        txt(ctx, "Fabric 1.21.11", 311, 115, MUTED);
        txt(ctx, "Right Shift — close menu", 311, 138, MUTED);

        // Cooldowns panel uses the vanilla attack cooldown.
        panel(ctx, 545, 59, 145, 104, PANEL);
        heading(ctx, "Cooldowns", 556, 72);
        float attackCharge = client.player == null ? 0f : client.player.getAttackCooldownProgress(0.5f);
        smallRow(ctx, "Attack", Math.round(attackCharge * 100) + "%", 556, 99);
        smallRow(ctx, "FPS", Integer.toString(client.getCurrentFps()), 556, 123);

        // Events panel becomes a compact module status panel, no fabricated server event data.
        panel(ctx, 705, 68, 135, 86, PANEL);
        heading(ctx, "Modules", 716, 81);
        smallRow(ctx, "Enabled", Integer.toString(AnonClient.MODULES.enabledNames().size()), 716, 105);
        smallRow(ctx, "Category", category, 716, 127);

        // Main ClickGUI.
        int x = 356 + mainOffsetX, y = 193 + mainOffsetY, w = 568, h = 334;
        panel(ctx, x, y, w, h, PANEL_DARK);
        panel(ctx, x, y, w, 31, PANEL_LIGHT);
        ctx.fill(sx(x), sy(y + 30), sx(x + w), sy(y + 31), PURPLE_DARK);
        txt(ctx, "◈", x + 17, y + 10, PURPLE);
        txt(ctx, "Combat  /  " + category, x + 130, y + 11, WHITE);
        txt(ctx, "Right Shift  •  ClickGUI", x + 407, y + 11, MUTED);

        // Navigation.
        panel(ctx, x + 8, y + 40, 112, 282, PANEL);
        heading(ctx, "Categories", x + 18, y + 53);
        String[] nav = {"Combat", "Movement", "Render", "Player", "Misc"};
        for (int i = 0; i < nav.length; i++) {
            int yy = y + 80 + i * 31;
            boolean selected = category.equals(nav[i]);
            if (selected) {
                panel(ctx, x + 12, yy - 5, 104, 24, PURPLE_DARK);
                ctx.fill(sx(x + 12), sy(yy - 5), sx(x + 14), sy(yy + 19), PURPLE);
            }
            txt(ctx, nav[i], x + 23, yy + 2, selected ? WHITE : MUTED);
        }

        // Real module list.
        List<String> modules = AnonClient.MODULES.namesFor(category);
        panel(ctx, x + 128, y + 40, 238, 282, PANEL);
        heading(ctx, "Modules", x + 140, y + 53);
        for (int i = 0; i < modules.size(); i++) {
            String name = modules.get(i);
            int yy = y + 82 + i * 25;
            boolean selected = selectedModule.equals(name);
            boolean hovered = mouseX >= sx(x + 136) && mouseX <= sx(x + 358)
                    && mouseY >= sy(yy - 5) && mouseY <= sy(yy + 20);
            if (selected || hovered) {
                panel(ctx, x + 136, yy - 3, 222, 22, selected ? 0xFF282333 : 0xFF211D2B);
                if (selected) ctx.fill(sx(x + 136), sy(yy - 3), sx(x + 138), sy(yy + 19), PURPLE);
            }
            txt(ctx, name, x + 146, yy + 3, selected ? WHITE : (hovered ? 0xFFD8C5F5 : MUTED));
            toggle(ctx, x + 339, yy + 5, AnonClient.MODULES.isEnabled(name));
        }
        if (modules.isEmpty()) txt(ctx, "No modules yet", x + 146, y + 88, MUTED);

        // Selected module detail.
        panel(ctx, x + 374, y + 40, 185, 282, PANEL);
        heading(ctx, selectedModule.isEmpty() ? "Module" : selectedModule, x + 386, y + 53);
        drawWrapped(ctx, selectedModule.isEmpty() ? "Choose a module." : AnonClient.MODULES.description(selectedModule),
                x + 386, y + 78, 158, 3, MUTED);
        txt(ctx, "STATUS", x + 386, y + 135, MUTED);
        txt(ctx, AnonClient.MODULES.isEnabled(selectedModule) ? "ON" : "OFF",
                x + 386, y + 154, AnonClient.MODULES.isEnabled(selectedModule) ? PURPLE : MUTED);
        txt(ctx, "HOTKEYS", x + 386, y + 195, MUTED);
        txt(ctx, "Right Shift  GUI", x + 386, y + 215, WHITE);
        txt(ctx, "F6  Fullbright", x + 386, y + 235, WHITE);
        txt(ctx, "F7  AutoSprint", x + 386, y + 253, WHITE);
        txt(ctx, "F8  AutoTool", x + 386, y + 271, WHITE);
        txt(ctx, "F9  TriggerBot", x + 386, y + 289, WHITE);
        txt(ctx, "C   Zoom (hold)", x + 386, y + 307, WHITE);

        // Keybinds panel.
        panel(ctx, 180, 203, 164, 157, PANEL);
        heading(ctx, "Keybinds", 191, 216);
        smallRow(ctx, "ClickGUI", "RSHIFT", 191, 243);
        smallRow(ctx, "Fullbright", "F6", 191, 265);
        smallRow(ctx, "AutoSprint", "F7", 191, 287);
        smallRow(ctx, "AutoTool", "F8", 191, 309);
        smallRow(ctx, "TriggerBot", "F9", 191, 331);
        smallRow(ctx, "Zoom", "C hold", 191, 353);

        // Real active effects.
        panel(ctx, 166, 363, 178, 135, PANEL);
        heading(ctx, "Effects", 178, 376);
        if (client.player != null && !client.player.getStatusEffects().isEmpty()) {
            int row = 0;
            for (StatusEffectInstance effect : client.player.getStatusEffects()) {
                if (row >= 4) break;
                String name = Text.translatable(effect.getTranslationKey()).getString();
                int sec = Math.max(0, effect.getDuration() / 20);
                smallRow(ctx, name, String.format("%d:%02d", sec / 60, sec % 60), 178, 402 + row * 22);
                row++;
            }
        } else {
            txt(ctx, "No active effects", 178, 407, MUTED);
        }

        // Color preview.
        panel(ctx, 932, 193, 165, 206, PANEL);
        heading(ctx, "Theme", 943, 207);
        txt(ctx, "Anon Purple", 943, 230, WHITE);
        panel(ctx, 943, 245, 143, 57, 0xFF44305F);
        ctx.fill(sx(943), sy(302), sx(1086), sy(306), PURPLE);
        txt(ctx, "#9B68E8", 943, 316, WHITE);
        txt(ctx, "Accent / Active state", 943, 345, MUTED);
        txt(ctx, "Dark translucent panels", 943, 374, MUTED);

        // Right-side real player information.
        panel(ctx, 1107, 193, 137, 83, PANEL);
        heading(ctx, "Player", 1118, 207);
        if (client.player != null) {
            smallRow(ctx, "Health", Math.round(client.player.getHealth()) + " HP", 1118, 231);
            smallRow(ctx, "Food", Integer.toString(client.player.getHungerManager().getFoodLevel()), 1118, 251);
        } else {
            txt(ctx, "Not in world", 1118, 235, MUTED);
        }

        panel(ctx, 1107, 286, 137, 84, PANEL);
        heading(ctx, "World", 1118, 300);
        if (client.player != null) {
            smallRow(ctx, "X", Integer.toString(client.player.getBlockX()), 1118, 324);
            smallRow(ctx, "Y", Integer.toString(client.player.getBlockY()), 1118, 344);
            smallRow(ctx, "Z", Integer.toString(client.player.getBlockZ()), 1118, 364);
        } else txt(ctx, "Not connected", 1118, 337, MUTED);

        panel(ctx, 1107, 380, 137, 86, PANEL);
        heading(ctx, "Enabled", 1118, 394);
        List<String> active = AnonClient.MODULES.enabledNames();
        for (int i = 0; i < Math.min(3, active.size()); i++) {
            txt(ctx, active.get(i), 1118, 418 + i * 18, PURPLE);
        }
        if (active.isEmpty()) txt(ctx, "No modules", 1118, 421, MUTED);

        // Inventory preview with actual hotbar item icons.
        panel(ctx, 22, 576, 282, 120, PANEL);
        heading(ctx, "Inventory", 33, 590);
        if (client.player != null) {
            for (int slot = 0; slot < 9; slot++) {
                int bx = 31 + slot * 29, by = 615;
                panel(ctx, bx, by, 25, 25, 0xA91A1A22);
                ItemStackSafe.draw(client, ctx, slot, sx(bx + 4), sy(by + 4));
            }
        } else {
            txt(ctx, "Join a world to preview items", 33, 624, MUTED);
        }

        // Bottom-right lightweight status/chat placeholder: no fake messages or pretend network chat.
        panel(ctx, 956, 516, 300, 184, PANEL_DARK);
        heading(ctx, "Session", 968, 530);
        txt(ctx, "AnonClient client-side modules", 968, 554, WHITE);
        txt(ctx, "Module settings are saved locally.", 968, 576, MUTED);
        txt(ctx, "No external chat connection.", 968, 598, MUTED);
        panel(ctx, 966, 666, 280, 24, PANEL_LIGHT);
        txt(ctx, "Use game chat for server messages", 976, 674, MUTED);

        matrices.popMatrix();
    }

    private void panel(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(sx(x), sy(y), sx(x + w), sy(y + h), color);
        c.fill(sx(x), sy(y), sx(x + w), sy(y + 1), BORDER);
        c.fill(sx(x), sy(y + h - 1), sx(x + w), sy(y + h), BORDER);
    }
    private void txt(DrawContext c, String text, int x, int y, int color) {
        c.drawText(textRenderer, text, sx(x), sy(y), color, false);
    }
    private void heading(DrawContext c, String text, int x, int y) {
        txt(c, text, x, y, WHITE);
    }
    private void drawWrapped(DrawContext c, String text, int x, int y, int maxWidth, int maxLines, int color) {
        var lines = textRenderer.wrapLines(Text.literal(text), sx(maxWidth));
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++) {
            c.drawText(textRenderer, lines.get(i), sx(x), sy(y + i * 11), color, false);
        }
    }
    private void smallRow(DrawContext c, String left, String right, int x, int y) {
        txt(c, left, x, y, MUTED);
        int rx = x + Math.max(70, 112 - right.length() * 5);
        txt(c, right, rx, y, WHITE);
    }
    private void toggle(DrawContext c, int x, int y, boolean on) {
        panel(c, x, y, 18, 10, on ? PURPLE : 0xFF45434D);
        c.fill(sx(x + (on ? 10 : 1)), sy(y + 1),
                sx(x + (on ? 17 : 8)), sy(y + 9), WHITE);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        int mx = (int) (mouseX * 1280 / width);
        int my = (int) (mouseY * 720 / height);
        int x = 356 + mainOffsetX, y = 193 + mainOffsetY;

        if (button == 0 && mx >= x && mx <= x + 568 && my >= y && my <= y + 31) {
            draggingMain = true;
            setDragging(true);
            return true;
        }

        if (button == 0 && mx >= x + 12 && mx <= x + 116 && my >= y + 75 && my <= y + 239) {
            String[] nav = {"Combat", "Movement", "Render", "Player", "Misc"};
            int index = (my - (y + 75)) / 31;
            if (index >= 0 && index < nav.length) {
                category = nav[index];
                List<String> names = AnonClient.MODULES.namesFor(category);
                selectedModule = names.isEmpty() ? "" : names.get(0);
                return true;
            }
        }

        List<String> modules = AnonClient.MODULES.namesFor(category);
        if (button == 0 && mx >= x + 136 && mx <= x + 358 && my >= y + 77 && my <= y + 310) {
            int index = (my - (y + 77)) / 25;
            if (index >= 0 && index < modules.size()) {
                selectedModule = modules.get(index);
                AnonClient.MODULES.toggle(selectedModule, MinecraftClient.getInstance().runDirectory.toPath());
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (draggingMain && click.button() == 0) {
            mainOffsetX = Math.max(-300, Math.min(300, mainOffsetX + (int) Math.round(offsetX * 1280.0 / width)));
            mainOffsetY = Math.max(-150, Math.min(150, mainOffsetY + (int) Math.round(offsetY * 720.0 / height)));
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == 0 && draggingMain) {
            draggingMain = false;
            setDragging(false);
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    // Small local helper avoids building a separate HUD slot widget.
    private static final class ItemStackSafe {
        private static void draw(MinecraftClient client, DrawContext context, int hotbarSlot, int x, int y) {
            context.drawItem(client.player.getInventory().getStack(hotbarSlot), x, y);
        }
    }
}
