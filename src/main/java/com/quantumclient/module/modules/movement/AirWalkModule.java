package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.event.listeners.TickListener;
import com.quantumclient.event.listeners.PacketListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import com.quantumclient.util.IPlayerMoveC2SPacket;
import net.minecraft.util.math.Vec3d;

public class AirWalkModule extends Module implements TickListener, PacketListener {
    private double hoverY = Double.NaN;
    private boolean jumpWasDown;

    public AirWalkModule() {
        super("AirWalk", "Walk on air like a god.", Category.MOVEMENT, 0);
        setRisk(Risk.RISKY);
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onTick() {
        if (mc.player == null) return;

        if (mc.player.isOnGround() || mc.player.isTouchingWater() || mc.player.isClimbing()) {
            hoverY = Double.NaN;
            return;
        }

        if (Double.isNaN(hoverY)) hoverY = mc.player.getY();

        if (mc.options.jumpKey.isPressed() && !jumpWasDown) {
            hoverY += 1.0;
        }
        jumpWasDown = mc.options.jumpKey.isPressed();

        Vec3d v = mc.player.getVelocity();
        mc.player.setVelocity(v.x, 0, v.z);
        mc.player.setPosition(mc.player.getX(), hoverY, mc.player.getZ());
        mc.player.fallDistance = 0;
    }

    @Override
    public void onPacketSend(Object packet) {
        if (packet instanceof PlayerMoveC2SPacket movePacket) {
            ((IPlayerMoveC2SPacket) movePacket).setOnGround(true);
        }
    }
}