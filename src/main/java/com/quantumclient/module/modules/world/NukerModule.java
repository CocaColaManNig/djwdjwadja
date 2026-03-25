package com.quantumclient.module.modules.world;

import com.quantumclient.module.Module;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.lwjgl.glfw.GLFW;

public class NukerModule extends Module {

    private final int range = 4;

    public NukerModule() {
        super("Nuker", "Hardcore block destroyer.", Category.WORLD, 0);
        setRisk(Risk.RISKY);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;

        BlockPos playerPos = mc.player.getBlockPos();

        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {

                    BlockPos pos = playerPos.add(x, y, z);
                    BlockState state = mc.world.getBlockState(pos);

                    if (state.isAir() || state.isLiquid()) continue;

                    mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(
                            PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, pos, Direction.UP));

                    mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(
                            PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, pos, Direction.UP));

                    mc.player.swingHand(Hand.MAIN_HAND);

                    mc.world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState());

                    return;
                }
            }
        }
    }
}