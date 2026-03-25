package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class ArrowDmgModule extends Module {

    public final NumberSetting strength = new NumberSetting("Strength", 5.0, 100.0, 40.0, 1.0);

    public ArrowDmgModule() {
        super("ArrowDamage", "Makes the arrow damage increase.", Category.COMBAT, 0);
        addSetting(strength);
    }

    public void onShoot() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        boolean isWeapon = mc.player.getMainHandStack().getItem() == Items.BOW ||
                mc.player.getMainHandStack().getItem() == Items.TRIDENT;

        if (isWeapon) {
            double x = mc.player.getX();
            double y = mc.player.getY();
            double z = mc.player.getZ();

            for (int i = 0; i < (int) strength.getValue(); i++) {
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 0.000000001, z, false, mc.player.horizontalCollision));
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y - 0.000000001, z, true, mc.player.horizontalCollision));
            }
        }
    }
}