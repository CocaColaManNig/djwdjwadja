package com.quantumclient.module.modules.render;

import com.quantumclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class ChestStealerModule extends Module {

    private int timer = 0;
    private final int delay = 1;

    public ChestStealerModule() {
        super("ChestStealer", "Steals items from chests automatically.", Category.RENDER, 0);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (!(mc.currentScreen instanceof GenericContainerScreen)) {
            timer = 0;
            return;
        }

        GenericContainerScreenHandler container = ((GenericContainerScreen) mc.currentScreen).getScreenHandler();

        int size = container.getInventory().size();

        if (timer > 0) {
            timer--;
            return;
        }

        for (int i = 0; i < size; i++) {
            ItemStack stack = container.getSlot(i).getStack();

            if (!stack.isEmpty()) {
                mc.interactionManager.clickSlot(container.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                timer = delay;
                return;
            }
        }

        if (mc.player != null) {
            mc.player.closeHandledScreen();
        }
    }
}