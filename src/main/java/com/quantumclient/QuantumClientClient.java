package com.quantumclient;

import com.quantumclient.core.Client;
import com.quantumclient.module.Module;
import com.quantumclient.imgui.ImGuiIntegration;
import com.quantumclient.imgui.ImGuiWrapperScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback; // WAŻNE
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.MinecraftClient;

import java.util.HashMap;
import java.util.Map;

public class QuantumClientClient implements ClientModInitializer {

    private static Client client;
    private Map<Integer, Boolean> keyStates = new HashMap<>();
    private KeyBinding guiKeyBind;

    private ImGuiIntegration imgui;
    private boolean isImguiInitialized = false;

    @Override
    public void onInitializeClient() {
        client = new Client();
        client.init();

        imgui = ImGuiIntegration.getInstance();

        net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            if (isImguiInitialized && imgui != null) {
                imgui.renderExternalNotifications();
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            if (minecraft.getWindow() != null && !isImguiInitialized) {
                long handle = minecraft.getWindow().getHandle();
                imgui.initialize(handle);
                isImguiInitialized = true;
            }

            client.getEventManager().onUpdate();

            if (minecraft.player == null || minecraft.currentScreen != null) return;

            for (Module module : client.getModuleManager().getModules()) {
                int key = module.getKeyBind();
                if (key <= 0) continue;

                boolean pressed = GLFW.glfwGetKey(minecraft.getWindow().getHandle(), key) == GLFW.GLFW_PRESS;
                boolean wasPressed = keyStates.getOrDefault(key, false);

                if (pressed && !wasPressed) {
                    if (minecraft.currentScreen instanceof ImGuiWrapperScreen && module.getName().equals("ClickGUI")) {
                        minecraft.setScreen(null);
                    } else if (minecraft.currentScreen == null) {
                        module.toggle();

                        if (!module.getName().equals("ClickGUI")) {
                            if (com.quantumclient.module.modules.misc.NotificationsControlModule.isModuleNotificationsEnabled() && imgui != null) {
                                String status = module.isEnabled() ? "§aON" : "§cOFF";
                                minecraft.player.sendMessage(Text.literal("§7[§5Quantum§7] §f" + module.getName() + " §7" + status), true);
                            }
                        }
                    }
                }
                keyStates.put(key, pressed);
            }
        });
    }

    public static Client getClient() { return client; }
}