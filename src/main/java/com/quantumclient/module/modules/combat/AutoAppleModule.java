package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

public class AutoAppleModule extends Module {

    private final NumberSetting healthThreshold = new NumberSetting("Health", 1.0, 20.0, 14.0, 0.5);

    private int oldSlot = -1;
    private boolean isEating = false;

    public AutoAppleModule() {
        super("AutoApple", "Automatically eats Gapples and returns to previous slot.", Category.COMBAT, 0);
        addSetting(healthThreshold);
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onUpdate() {
        if (mc.player == null) return;

        double currentHealth = mc.player.getHealth();

        if (currentHealth <= healthThreshold.getValue()) {
            if (mc.player.isUsingItem() && isHoldingApple()) return;

            if (isApple(mc.player.getOffHandStack())) {
                startEating(Hand.OFF_HAND);
                isEating = true;
                return;
            }

            int appleSlot = findAppleInHotbar();
            if (appleSlot != -1) {
                if (!isEating) {
                    oldSlot = mc.player.getInventory().selectedSlot;
                    isEating = true;
                }

                mc.player.getInventory().selectedSlot = appleSlot;
                startEating(Hand.MAIN_HAND);
            }

        } else if (isEating && currentHealth > healthThreshold.getValue() + 1.0) {
            stopEating();
        }
    }

    private void startEating(Hand hand) {
        if (mc.interactionManager != null) {
            mc.interactionManager.interactItem(mc.player, hand);
            mc.options.useKey.setPressed(true);
        }
    }

    private void stopEating() {
        mc.options.useKey.setPressed(false);

        if (oldSlot != -1) {
            mc.player.getInventory().selectedSlot = oldSlot;
            oldSlot = -1;
        }
        isEating = false;
    }

    private int findAppleInHotbar() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.ENCHANTED_GOLDEN_APPLE) return i;
        }
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.GOLDEN_APPLE) return i;
        }
        return -1;
    }

    private boolean isHoldingApple() {
        return isApple(mc.player.getMainHandStack()) || isApple(mc.player.getOffHandStack());
    }

    private boolean isApple(ItemStack stack) {
        return stack.getItem() == Items.GOLDEN_APPLE || stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE;
    }

    @Override
    public void onDisable() {
        stopEating();
    }
}