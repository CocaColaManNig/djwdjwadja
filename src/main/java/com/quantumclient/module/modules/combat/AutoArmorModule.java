package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

public class AutoArmorModule extends Module {

    private final BooleanSetting useEnchantments = new BooleanSetting("Use Enchantments", true);
    private final NumberSetting delay = new NumberSetting("Delay", 0.0, 20.0, 1.0, 1.0);
    private int timer = 0;

    public AutoArmorModule() {
        super("AutoArmor", "Automaticly puts the armor on you.", Category.COMBAT, 0);
        addSetting(useEnchantments);
        addSetting(delay);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.currentScreen != null) return;

        if (timer > 0) {
            timer--;
            return;
        }

        if (equipBest(EquipmentSlot.HEAD)) { timer = (int) delay.getValue(); return; }
        if (equipBest(EquipmentSlot.CHEST)) { timer = (int) delay.getValue(); return; }
        if (equipBest(EquipmentSlot.LEGS)) { timer = (int) delay.getValue(); return; }
        if (equipBest(EquipmentSlot.FEET)) { timer = (int) delay.getValue(); return; }
    }

    private boolean equipBest(EquipmentSlot slot) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int bestSlot = -1;
        ItemStack currentArmor = mc.player.getEquippedStack(slot);
        double bestValue = getArmorValue(currentArmor);

        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem armor)) continue;

            String itemName = stack.getItem().toString().toLowerCase();
            if (isCorrectSlot(itemName, slot)) {
                double value = getArmorValue(stack);
                if (value > bestValue) {
                    bestValue = value;
                    bestSlot = i;
                }
            }
        }

        if (bestSlot != -1) {
            int slotToClick = bestSlot < 9 ? bestSlot + 36 : bestSlot;
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slotToClick, 0, SlotActionType.QUICK_MOVE, mc.player);
            return true;
        }
        return false;
    }

    private double getArmorValue(ItemStack stack) {
        if (stack.isEmpty()) return -1.0;
        String name = stack.getItem().toString().toLowerCase();
        double score = 0;

        if (name.contains("netherite")) score = 20;
        else if (name.contains("diamond")) score = 15;
        else if (name.contains("iron")) score = 10;
        else if (name.contains("chainmail")) score = 8;
        else if (name.contains("gold")) score = 6;
        else if (name.contains("leather")) score = 4;

        if (useEnchantments.isEnabled()) {
            score += 2.0;
        }
        return score;
    }

    private boolean isCorrectSlot(String name, EquipmentSlot slot) {
        if (slot == EquipmentSlot.HEAD) return name.contains("helmet");
        if (slot == EquipmentSlot.CHEST) return name.contains("chestplate");
        if (slot == EquipmentSlot.LEGS) return name.contains("leggings");
        if (slot == EquipmentSlot.FEET) return name.contains("boots");
        return false;
    }
}