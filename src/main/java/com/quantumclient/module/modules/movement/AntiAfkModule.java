package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

import java.util.Random;

public class AntiAfkModule extends Module {

    private final NumberSetting delay = new NumberSetting("Delay (s)", 1.0, 60.0, 5.0, 1.0);
    private final BooleanSetting spin = new BooleanSetting("Smooth Spin", true);
    private final BooleanSetting jump = new BooleanSetting("Jump", true);
    private final BooleanSetting walk = new BooleanSetting("Walk", true);

    private static final float ROTATION_SPEED = 2.0f;

    private int timer = 0;
    private float targetYaw = 0;
    private boolean isRotating = false;
    private final Random random = new Random();

    public AntiAfkModule() {
        super("AntiAFK", "Prevents inactivity kick with smooth rotations.", Category.MOVEMENT, 0);
        addSetting(delay);
        addSetting(spin);
        addSetting(jump);
        addSetting(walk);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        if (spin.isEnabled() && isRotating) {
            float currentYaw = mc.player.getYaw();
            float yawDiff = MathHelper.wrapDegrees(targetYaw - currentYaw);

            if (Math.abs(yawDiff) > 1.0f) {
                float step = yawDiff > 0 ? ROTATION_SPEED : -ROTATION_SPEED;

                if (Math.abs(yawDiff) < ROTATION_SPEED) {
                    mc.player.setYaw(targetYaw);
                    isRotating = false;
                } else {
                    mc.player.setYaw(currentYaw + step);
                }
            } else {
                isRotating = false;
            }
        }

        if (timer > 0) {
            timer--;
            return;
        }

        timer = (int) (delay.getValue() * 20);

        if (jump.isEnabled() && mc.player.isOnGround()) {
            mc.player.jump();
        }

        if (spin.isEnabled()) {
            targetYaw = mc.player.getYaw() + (random.nextFloat() * 180 - 90);
            isRotating = true;
        }

        if (walk.isEnabled()) {
            double motionX = (random.nextDouble() - 0.5) * 0.4;
            double motionZ = (random.nextDouble() - 0.5) * 0.4;
            mc.player.setVelocity(motionX, mc.player.getVelocity().y, motionZ);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        timer = 0;
        isRotating = false;
    }
}