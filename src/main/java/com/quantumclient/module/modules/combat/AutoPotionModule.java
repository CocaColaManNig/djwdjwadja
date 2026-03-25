package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

public class AutoPotionModule extends Module {

    private final NumberSetting health = new NumberSetting("Health", 1.0, 20.0, 10.0, 1.0);
    private int timer = 0;

    public AutoPotionModule() {
        super("AutoPotion", "Automaticly throws healing potion at you when you're low HP.", Category.COMBAT, 0);
        addSetting(health);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        if (timer > 0) {
            timer--;
            return;
        }

        if (findPotion(0, 9) == -1) {
            int potInInv = findPotion(9, 36);
            if (potInInv != -1) {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, potInInv, 0, SlotActionType.QUICK_MOVE, mc.player);
                timer = 2;
                return;
            }
        }

        if (mc.player.getHealth() <= (float) health.getValue()) {
            int potSlot = findPotion(0, 9);
            if (potSlot != -1) {
                executePhysicalThrow(potSlot);
                timer = 12;
            }
        }
    }

    private void executePhysicalThrow(int slot) {
        MinecraftClient mc = MinecraftClient.getInstance();

        int oldSlot = mc.player.getInventory().selectedSlot;
        float oldPitch = mc.player.getPitch();

        mc.player.getInventory().selectedSlot = slot;

        mc.player.setPitch(90.0f);

        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        mc.player.swingHand(Hand.MAIN_HAND);

        mc.player.setPitch(oldPitch);
        mc.player.getInventory().selectedSlot = oldSlot;
    }

    private int findPotion(int start, int end) {
        MinecraftClient mc = MinecraftClient.getInstance();
        for (int i = start; i < end; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            String name = stack.getItem().toString().toLowerCase();

            if (name.contains("splash") && name.contains("potion")) {
                return i;
            }
        }
        return -1;
    }
}