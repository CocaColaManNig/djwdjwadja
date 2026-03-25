package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.ModeSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class CriticalsModule extends Module {

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public final ModeSetting mode = new ModeSetting("Mode", "Packet",
            "Packet", "Mini Jump", "Full Jump");

    public CriticalsModule() {
        super("Criticals", "Always hits with critical hits.", Category.COMBAT, 0);
        addSettings(mode);
        setRisk(Risk.LAGGY);
    }

    public void onAttack(Entity target) {
        if (!this.isEnabled() || mc.player == null) return;

        if (!(target instanceof LivingEntity)) return;

        if (mc.player.getMainHandStack().isOf(Items.MACE)) return;

        if (!mc.player.isOnGround() || mc.player.isInSwimmingPose() || mc.player.isSubmergedInWater()) return;

        switch (mode.getMode()) {
            case "Packet":
                doPacketJump();
                break;
            case "Mini Jump":
                doMiniJump();
                break;
            case "Full Jump":
                doFullJump();
                break;
        }
    }

    private void doPacketJump() {
        sendFakeY(0.0625, true);
        sendFakeY(0.0, false);
        sendFakeY(1.1e-5, false);
        sendFakeY(0.0, false);
    }

    private void sendFakeY(double offset, boolean onGround) {
        if (mc.player.networkHandler == null) return;

        mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                mc.player.getX(),
                mc.player.getY() + offset,
                mc.player.getZ(),
                onGround,
                mc.player.horizontalCollision
        ));
    }

    private void doMiniJump() {
        mc.player.addVelocity(0, 0.1, 0);
        mc.player.fallDistance = 0.1F;
        mc.player.setOnGround(false);
    }

    private void doFullJump() {
        // Zwykły skok
        mc.player.jump();
    }
}