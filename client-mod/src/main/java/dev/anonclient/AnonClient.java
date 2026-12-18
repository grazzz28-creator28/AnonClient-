package dev.anonclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class AnonClient implements ClientModInitializer {
    public static final String NAME = "AnonClient";
    public static final ModuleManager MODULES = new ModuleManager();

    private KeyBinding openGuiKey;
    private KeyBinding zoomKey;
    private KeyBinding toggleFullbrightKey;
    private KeyBinding toggleSprintKey;
    private KeyBinding toggleAutoToolKey;
    private KeyBinding toggleTriggerBotKey;

    @Override
    public void onInitializeClient() {
        MODULES.registerDefaults();
        MODULES.load(MinecraftClient.getInstance().runDirectory.toPath());

        openGuiKey = registerKey("key.anonclient.open_gui", GLFW.GLFW_KEY_RIGHT_SHIFT);
        zoomKey = registerKey("key.anonclient.zoom", GLFW.GLFW_KEY_C);
        toggleFullbrightKey = registerKey("key.anonclient.toggle_fullbright", GLFW.GLFW_KEY_F6);
        toggleSprintKey = registerKey("key.anonclient.toggle_sprint", GLFW.GLFW_KEY_F7);
        toggleAutoToolKey = registerKey("key.anonclient.toggle_auto_tool", GLFW.GLFW_KEY_F8);
        toggleTriggerBotKey = registerKey("key.anonclient.toggle_triggerbot", GLFW.GLFW_KEY_F9);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                } else if (client.currentScreen instanceof ClickGuiScreen) {
                    client.setScreen(null);
                }
            }

            while (toggleFullbrightKey.wasPressed()) toggle("Fullbright", client);
            while (toggleSprintKey.wasPressed()) toggle("AutoSprint", client);
            while (toggleAutoToolKey.wasPressed()) toggle("AutoTool", client);
            while (toggleTriggerBotKey.wasPressed()) toggle("TriggerBot", client);

            MODULES.setZoomKeyDown(zoomKey.isPressed(), client);
            MODULES.tick(client);
        });

        HudElementRegistry.addLast(Identifier.of("anonclient", "client_hud"),
                (drawContext, tickCounter) -> MODULES.renderHud(MinecraftClient.getInstance(), drawContext));
    }

    private KeyBinding registerKey(String translationKey, int keyCode) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                translationKey,
                InputUtil.Type.KEYSYM,
                keyCode,
                KeyBinding.Category.MISC
        ));
    }

    private void toggle(String module, MinecraftClient client) {
        MODULES.toggle(module, client.runDirectory.toPath());
    }
}
