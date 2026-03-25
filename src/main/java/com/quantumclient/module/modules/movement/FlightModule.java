package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.ModeSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.lwjgl.glfw.GLFW;

public class FlightModule extends Module {

    private final ModeSetting mode = new ModeSetting("Mode", "Motion", "Vanilla", "Motion");
    private final NumberSetting speed = new NumberSetting("Speed", 0.1, 10.0, 2.0, 0.1);
    private final BooleanSetting noFlyDamage = new BooleanSetting("No Damage", true);

    public FlightModule() {
        super("Flight", "Allows you to fly.", Category.MOVEMENT, GLFW.GLFW_KEY_F);
        addSetting(mode);
        addSetting(speed);
        addSetting(noFlyDamage);
        setRisk(Risk.RISKY);
    }

    public boolean isNoFlyDamage() {
        return noFlyDamage.isEnabled();
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        if (noFlyDamage.isEnabled()) {
            mc.player.fallDistance = 0;
        }

        if (mode.getMode().equals("Vanilla")) {
            vanillaFlight(mc);
        } else {
            motionFlight(mc);
        }
    }

    private void vanillaFlight(MinecraftClient mc) {
        mc.player.getAbilities().flying = true;
    }

    private void motionFlight(MinecraftClient mc) {
        mc.player.getAbilities().flying = false;

        // Pobieramy wartość z suwaka
        double currentSpeed = speed.getValue();

        // Opcjonalnie: Boost za sprint (możesz to wyłączyć, jeśli Grim cofa)
        if (mc.options.sprintKey.isPressed()) currentSpeed *= 1.3;

        // Pobieramy kierunek (wektor o długości 1)
        double[] dir = directionSpeed(mc.player.getYaw());

        // OBLICZANIE FINALNEJ PRĘDKOŚCI X i Z
        double moveX = dir[0] * currentSpeed;
        double moveZ = dir[1] * currentSpeed;

        // Pionowa stabilizacja (Vertical Bypass)
        double velY = (mc.player.age % 2 == 0) ? -0.01 : 0.01;

        if (mc.options.jumpKey.isPressed()) {
            velY = 0.25; // Stała wartość wznoszenia (bezpieczna)
        } else if (mc.options.sneakKey.isPressed()) {
            velY = -0.25;
        }

        // Ustawiamy prędkość - TERAZ PRĘDKOŚĆ ZALEŻY OD SUWAKA
        mc.player.setVelocity(moveX, velY, moveZ);

        // Zapobieganie kickowi za latanie
        if (mc.player.age % 40 == 0) {
            mc.getNetworkHandler().sendPacket(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly(true, true));
        }
    }
    private double[] directionSpeed(float yaw) {
        MinecraftClient mc = MinecraftClient.getInstance();
        double forward = 0, strafe = 0;

        if (mc.options.forwardKey.isPressed()) forward = 1;
        if (mc.options.backKey.isPressed()) forward = -1;
        if (mc.options.rightKey.isPressed()) strafe = -1;
        if (mc.options.leftKey.isPressed()) strafe = 1;

        if (forward == 0 && strafe == 0) return new double[]{0, 0};

        if (forward != 0) {
            if (strafe > 0) yaw += (forward > 0 ? -45 : 45);
            else if (strafe < 0) yaw += (forward > 0 ? 45 : -45);
            strafe = 0;
            if (forward > 0) forward = 1;
            else if (forward < 0) forward = -1;
        }

        double rad = Math.toRadians(yaw + 90);
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);

        return new double[]{
                forward * cos + strafe * sin,
                forward * sin - strafe * cos
        };
    }

    @Override
    public void onDisable() {
        super.onDisable();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            mc.player.getAbilities().flying = false;
        }
    }
}