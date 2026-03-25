package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class FastLadderModule extends Module {

    public FastLadderModule() {
        super("FastLadder", "Allows you to climb ladders and vines faster.", Category.MOVEMENT, 0);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        if (!mc.player.isClimbing()) return;

        if (!mc.player.horizontalCollision || mc.player.input.movementForward == 0 && mc.player.input.movementSideways == 0) {
            return;
        }

        Vec3d velocity = mc.player.getVelocity();

        mc.player.setVelocity(velocity.x, 0.2872, velocity.z);
    }
}