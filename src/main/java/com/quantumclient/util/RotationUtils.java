package com.quantumclient.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class RotationUtils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static float[] getPlaceRotations(BlockPos pos, Direction side) {
        Vec3d eyesPos = mc.player.getEyePos();

        Vec3d hitVec = Vec3d.ofCenter(pos)
                .add(Vec3d.of(side.getVector()).multiply(0.5))
                .add(new Vec3d(
                        (Math.random() - 0.5) * 0.2,
                        (Math.random() - 0.5) * 0.2,
                        (Math.random() - 0.5) * 0.2
                ));

        double diffX = hitVec.x - eyesPos.x;
        double diffY = hitVec.y - eyesPos.y;
        double diffZ = hitVec.z - eyesPos.z;

        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float targetYaw = (float) (Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0f);
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(diffY, diffXZ)));

        float currentYaw = mc.player.getYaw();
        float currentPitch = mc.player.getPitch();

        // 🔥 DIFFERENCE
        float yawDiff = MathHelper.wrapDegrees(targetYaw - currentYaw);
        float pitchDiff = targetPitch - currentPitch;

        // 🔥 SMOOTH SPEED (LOSOWY)
        float yawSpeed = 6.0f + (float)Math.random() * 6.0f;     // 6–12
        float pitchSpeed = 6.0f + (float)Math.random() * 6.0f;

        // 🔥 APPLY SMOOTH
        float newYaw = currentYaw + yawDiff / yawSpeed;
        float newPitch = currentPitch + pitchDiff / pitchSpeed;

        // 🔥 OVERSHOOT (czasami)
        if (Math.random() < 0.2) {
            newYaw += (Math.random() - 0.5f) * 2.0f;
        }

        // 🔥 FINAL JITTER
        newYaw += (Math.random() - 0.5f) * 1.2f;
        newPitch += (Math.random() - 0.5f) * 1.2f;

        return new float[]{
                newYaw,
                MathHelper.clamp(newPitch, -90, 90)
        };
    }
}