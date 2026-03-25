package com.quantumclient.module.modules.misc;

import com.quantumclient.module.Module;
import com.quantumclient.imgui.ImGuiWrapperScreen;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class ClickGUIModule extends Module {
    private static ClickGUIModule instance;

    public ClickGUIModule() {
        super("ClickGUI", "Keybind of the menu.", Category.MISC, 0);
        this.setKeyBind(GLFW.GLFW_KEY_RIGHT_SHIFT);
        instance = this;
    }

    public static ClickGUIModule getInstance() {
        return instance;
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onEnable() {
        if (mc.player != null) {
            mc.setScreen(ImGuiWrapperScreen.getInstance());
        }
        this.setEnabled(false);
    }
}