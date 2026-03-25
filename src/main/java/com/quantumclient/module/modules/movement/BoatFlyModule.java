package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class BoatFlyModule extends Module {

    private final BooleanSetting changeForwardSpeed = new BooleanSetting("Change Forward Speed", false);
    private final NumberSetting forwardSpeed = new NumberSetting("Forward Speed", 0.05, 5.0, 1.0, 0.05);
    private final NumberSetting upwardSpeed = new NumberSetting("Upward Speed", 0.0, 5.0, 0.3, 0.05);
    private final BooleanSetting stopFalling = new BooleanSetting("Stop Falling", true);

    public BoatFlyModule() {
        super("BoatFly", "Flying in a boat.", Category.MOVEMENT, 0);
        addSettings(changeForwardSpeed, forwardSpeed, upwardSpeed, stopFalling);
    }

    private final MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onUpdate() {
        if (mc.player == null || !mc.player.hasVehicle()) return;

        Entity vehicle = mc.player.getVehicle();
        if (vehicle == null) return;

        Vec3d velocity = vehicle.getVelocity();

        double motionX = velocity.x;
        double motionY = stopFalling.isEnabled() ? 0 : velocity.y;
        double motionZ = velocity.z;

        if (mc.options.jumpKey.isPressed()) {
            motionY = upwardSpeed.getValue();
        }
        else if (mc.options.sneakKey.isPressed()) {
            motionY = -upwardSpeed.getValue();
        }

        if (changeForwardSpeed.isEnabled() && mc.options.forwardKey.isPressed()) {
            double speed = forwardSpeed.getValue();
            float yawRad = vehicle.getYaw() * MathHelper.RADIANS_PER_DEGREE;

            motionX = MathHelper.sin(-yawRad) * speed;
            motionZ = MathHelper.cos(yawRad) * speed;
        }

        vehicle.setVelocity(motionX, motionY, motionZ);
    }
}