package com.quantumclient.module.modules.world;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class AirPlaceModule extends Module {

    private final NumberSetting range = new NumberSetting("Range", 1.0, 6.0, 4.5, 0.1);

    public AirPlaceModule() {
        super("AirPlace", "Allows you to place blocks in the air.", Category.WORLD, 0);
        addSetting(range);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;

        if (mc.options.useKey.isPressed() && mc.player.getMainHandStack().getItem() instanceof BlockItem) {

            HitResult hit = mc.player.raycast(range.getValue(), 0.0f, false);

            if (hit.getType() == HitResult.Type.MISS) {
                Vec3d pos = hit.getPos();
                BlockPos blockPos = BlockPos.ofFloored(pos);

                BlockHitResult airHit = new BlockHitResult(pos, Direction.UP, blockPos, false);

                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, airHit);

            }
        }
    }
}