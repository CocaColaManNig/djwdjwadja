package com.quantumclient.module.modules.world;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import com.quantumclient.settings.ModeSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.text.Text;
import java.util.Arrays;

public class AutoLeaveModule extends Module {

    private final NumberSetting health = new NumberSetting("Health", 1.0, 8.0, 4.0, 0.5);
    private final ModeSetting mode = new ModeSetting("Mode", "Quit", "Quit", "Chars", "SelfHurt");
    private final NumberSetting totems = new NumberSetting("Totems", 0, 11, 11, 1);

    public AutoLeaveModule() {
        super("AutoLeave", "Automaticly leaves server when you have low HP.", Category.WORLD, 0);
        addSetting(health);
        addSetting(mode);
        addSetting(totems);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.player.getAbilities().creativeMode) return;

        float currentHealth = mc.player.getHealth();
        if (currentHealth <= 0 || currentHealth > health.getValue() * 2) return;

        if (totems.getValue() < 11) {
            long totemCount = countTotems(mc);
            if (totemCount > totems.getValue()) return;
        }

        leave(mc);
        this.setEnabled(false);
    }

    private void leave(MinecraftClient mc) {
        String selectedMode = mode.getMode();

        if (selectedMode.equals("Quit")) {
            if (mc.world != null) {
                mc.world.disconnect();
            }
        }
        else if (selectedMode.equals("Chars")) {
            mc.player.networkHandler.sendChatMessage("§");
        }
        else if (selectedMode.equals("SelfHurt")) {
            mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(mc.player, mc.player.isSneaking()));
        }
    }

    private long countTotems(MinecraftClient mc) {
        return mc.player.getInventory().main.stream().filter(itemStack -> itemStack.getItem() == Items.TOTEM_OF_UNDYING).count() +
                (mc.player.getOffHandStack().getItem() == Items.TOTEM_OF_UNDYING ? 1 : 0);
    }
}