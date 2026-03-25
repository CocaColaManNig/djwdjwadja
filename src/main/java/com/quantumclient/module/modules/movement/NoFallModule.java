package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import net.minecraft.client.MinecraftClient;
import com.quantumclient.core.Client;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.lwjgl.glfw.GLFW;

public class NoFallModule extends Module {

    public enum NoFallMode {
        PACKET("Packet"),
        GROUND("Ground"),
        EDIT("Edit");

        private String displayName;
        NoFallMode(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }

    private NoFallMode mode = NoFallMode.PACKET;
    private double minFallDistance = 1.5;
    private double startY = 0;
    private boolean wasInAir = false;

    public NoFallModule() {
        super("NoFall", "Prevents fall damage.", Category.MOVEMENT, 0);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        FlightModule flight = getFlightModule();
        boolean flightProtection = flight != null && flight.isEnabled() && flight.isNoFlyDamage();

        boolean onGround = mc.player.isOnGround();
        boolean inAir = !onGround;
        double currentY = mc.player.getY();

        if (flightProtection && inAir) {
            if (!wasInAir) {
                startY = currentY;
                wasInAir = true;
            }

            double fallDistance = startY - currentY;

            if (fallDistance > minFallDistance) {
                handleNoFall(mc);
                mc.player.fallDistance = 0;
            }
        } else {
            boolean normalInAir = !onGround && mc.player.getVelocity().y < 0;

            if (normalInAir && !wasInAir) {
                startY = currentY;
                wasInAir = true;
            }

            if (wasInAir && normalInAir) {
                double fallDistance = startY - currentY;

                if (fallDistance > minFallDistance) {
                    handleNoFall(mc);
                    mc.player.fallDistance = 0;
                    startY = currentY;
                }
            }
        }

        if (mc.player.isOnGround() && wasInAir) {
            wasInAir = false;
        }
    }

    private void handleNoFall(MinecraftClient mc) {
        switch (mode) {
            case PACKET:
                mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.Full(
                        mc.player.getX(),
                        mc.player.getY(),
                        mc.player.getZ(),
                        mc.player.getYaw(),
                        mc.player.getPitch(),
                        true, // ON GROUND = TRUE
                        mc.player.horizontalCollision
                ));
                break;
            case GROUND:
                mc.player.setOnGround(true);
                break;
            case EDIT:
                break;
        }
    }

    private FlightModule getFlightModule() {
        for (Module module : Client.getInstance().getModuleManager().getModules()) {
            if (module instanceof FlightModule) {
                return (FlightModule) module;
            }
        }
        return null;
    }

    public NoFallMode getMode() { return mode; }
    public void setMode(NoFallMode mode) { this.mode = mode; }
    public double getMinFallDistance() { return minFallDistance; }
    public void setMinFallDistance(double distance) { this.minFallDistance = distance; }
}