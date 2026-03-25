package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.notification.Notification;
import com.quantumclient.imgui.ImGuiIntegration;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.entity.player.PlayerInventory;

public class AutoTotemModule extends Module {

    private int totems;
    private int nextTickSlot = -1;
    private int timer = 0;
    private boolean wasTotemInOffhand = false;

    private float healthThreshold = 0f;

    public AutoTotemModule() {
        super("AutoTotem", "Automatically puts totems in your offhand", Category.COMBAT, 0);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        finishMovingTotem(mc);

        this.totems = countTotems(mc);

        if (isTotem(mc.player.getOffHandStack())) {
            if (!wasTotemInOffhand) {
                wasTotemInOffhand = true;
            }
            return;
        }

        if (wasTotemInOffhand) {
            ImGuiIntegration.getInstance().addNotification(
                    "AutoTotem",
                    "Totem popped! Remaining: " + totems,
                    Notification.Type.WARNING
            );
            wasTotemInOffhand = false;
            timer = 2;
        }

        if (timer > 0) {
            timer--;
            return;
        }

        if (healthThreshold > 0 && mc.player.getHealth() > healthThreshold) return;

        int slot = findTotemSlot(mc);
        if (slot != -1) {
            moveToOffhand(mc, slot);
        }
    }

    private void moveToOffhand(MinecraftClient mc, int slot) {
        mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, slot, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, 45, 0, SlotActionType.PICKUP, mc.player);

        nextTickSlot = slot;
    }

    private void finishMovingTotem(MinecraftClient mc) {
        if (nextTickSlot == -1) return;
        mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, nextTickSlot, 0, SlotActionType.PICKUP, mc.player);
        nextTickSlot = -1;
    }

    private int findTotemSlot(MinecraftClient mc) {
        PlayerInventory inv = mc.player.getInventory();
        for (int i = 0; i < 36; i++) {
            if (inv.getStack(i).getItem() == Items.TOTEM_OF_UNDYING) {
                if (i < 9) return i + 36;
                return i;
            }
        }
        return -1;
    }

    private int countTotems(MinecraftClient mc) {
        int count = 0;
        PlayerInventory inv = mc.player.getInventory();
        for (int i = 0; i < 45; i++) {
            if (isTotem(inv.getStack(i))) count++;
        }
        return count;
    }

    private boolean isTotem(ItemStack stack) {
        return stack != null && stack.getItem() == Items.TOTEM_OF_UNDYING;
    }
}