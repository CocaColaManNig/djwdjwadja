package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

public class JesusModule extends Module {

    public JesusModule() {
        super("Jesus", "Allows you to walk on water.", Category.MOVEMENT, 0);
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        BlockPos posBelow = mc.player.getBlockPos().down();
        boolean waterBelow = isWater(posBelow);
        boolean isInWater = mc.player.isTouchingWater();

        if (!waterBelow && !isInWater) return;

        double waterLevel = posBelow.getY() + 0.9;
        double currentY = mc.player.getY();

        if (mc.options.jumpKey.isPressed()) {
            if (isInWater) {
                mc.player.setVelocity(mc.player.getVelocity().x, 0.3, mc.player.getVelocity().z);
            }
            return;
        }

        if (waterBelow && !isInWater) {
            if (currentY > waterLevel + 0.2) {
                mc.player.setVelocity(mc.player.getVelocity().x, -0.05, mc.player.getVelocity().z);
            } else if (currentY < waterLevel - 0.1) {
                mc.player.setVelocity(mc.player.getVelocity().x, 0.05, mc.player.getVelocity().z);
            } else {
                mc.player.setVelocity(mc.player.getVelocity().x, 0, mc.player.getVelocity().z);
                mc.player.setOnGround(true);
            }
        }

        if (isInWater) {
            if (currentY < waterLevel) {
                mc.player.setVelocity(mc.player.getVelocity().x, 0.15, mc.player.getVelocity().z);
            } else {
                mc.player.setVelocity(mc.player.getVelocity().x, 0, mc.player.getVelocity().z);
                mc.player.setOnGround(true);
            }
        }

        mc.player.setSwimming(false);
    }

    private boolean isWater(BlockPos pos) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return false;

        return mc.world.getFluidState(pos).getFluid() == Fluids.WATER ||
                mc.world.getFluidState(pos).getFluid() == Fluids.FLOWING_WATER;
    }
}