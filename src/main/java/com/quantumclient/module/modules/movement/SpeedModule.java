package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class SpeedModule extends Module {

    private final NumberSetting maxSpeed = new NumberSetting("Max Speed", 0.65, 0.1, 5.0, 0.05);
    private final NumberSetting groundAccel = new NumberSetting("Ground Accel", 0.35, 0.01, 1.0, 0.05);
    private final BooleanSetting autoSprint = new BooleanSetting("Auto Sprint", true);

    public SpeedModule() {
        super("Speed", "Move faster than normal.", Category.MOVEMENT, 0);
        setRisk(Risk.RISKY);
        addSettings(maxSpeed, groundAccel, autoSprint);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.player.isSneaking()) return;

        if (mc.player.forwardSpeed == 0 && mc.player.sidewaysSpeed == 0) return;

        if (autoSprint.isEnabled() && mc.player.forwardSpeed > 0 && !mc.player.horizontalCollision) {
            mc.player.setSprinting(true);
        }

        Vec3d dir = getMoveDir(mc);

        Vec3d velocity = mc.player.getVelocity();

        double targetX = dir.x * maxSpeed.getValue();
        double targetZ = dir.z * maxSpeed.getValue();

        double accel = mc.player.isOnGround() ? groundAccel.getValue() : 0.02;

        double newX = velocity.x + (targetX - velocity.x) * accel;
        double newZ = velocity.z + (targetZ - velocity.z) * accel;

        mc.player.setVelocity(newX, velocity.y, newZ);
    }

    private Vec3d getMoveDir(MinecraftClient mc) {
        float forward = mc.player.forwardSpeed;
        float side = mc.player.sidewaysSpeed;

        float yaw = mc.player.getYaw();

        double angle = Math.toRadians(yaw);
        if (forward < 0) angle += Math.toRadians(180);
        if (side > 0) angle -= Math.toRadians(90 * (forward > 0 ? 0.5 : forward < 0 ? -0.5 : 1));
        if (side < 0) angle += Math.toRadians(90 * (forward > 0 ? 0.5 : forward < 0 ? -0.5 : 1));

        return new Vec3d(-Math.sin(angle), 0, Math.cos(angle)).normalize();
    }
}