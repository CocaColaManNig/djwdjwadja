package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.AbstractCommandBlockScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

public class InvWalkModule extends Module {

    private final BooleanSetting allowClickGUI = new BooleanSetting("Allow ClickGUI", true);
    private final BooleanSetting allowContainers = new BooleanSetting("Allow Containers", true);

    public InvWalkModule() {
        super("InvWalk", "Walk while in inventory.", Category.MOVEMENT, 0);
        addSettings(allowClickGUI, allowContainers);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.currentScreen == null) return;

        if (mc.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen) return;

        if (isAllowed(mc.currentScreen)) {
            updateKeys(mc);
        }
    }

    private boolean isAllowed(Screen screen) {
        if (screen instanceof InventoryScreen) return true;
        if (allowContainers.isEnabled() && screen instanceof AbstractCommandBlockScreen) return true;


        return false;
    }

    private void updateKeys(MinecraftClient mc) {
        KeyBinding[] bindings = {
                mc.options.forwardKey,
                mc.options.backKey,
                mc.options.leftKey,
                mc.options.rightKey,
                mc.options.jumpKey,
                mc.options.sprintKey
        };

        for (KeyBinding bind : bindings) {
            bind.setPressed(GLFW.glfwGetKey(mc.getWindow().getHandle(), bind.getDefaultKey().getCode()) == GLFW.GLFW_PRESS);
        }
    }
}