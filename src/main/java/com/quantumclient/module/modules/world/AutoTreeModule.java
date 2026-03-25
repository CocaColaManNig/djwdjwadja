package com.quantumclient.module.modules.world;

import com.quantumclient.module.Module;
import com.quantumclient.settings.ModeSetting;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AutoTreeModule extends Module {

    public final ModeSetting type = new ModeSetting("Wood Type", "All", "All", "Oak", "Birch", "Spruce", "Dark Oak", "Jungle", "Acacia");
    private BlockPos targetPos = null;

    public AutoTreeModule() {
        super("AutoTree", "Automaticly goes to trees and breaks them.", Category.WORLD, 0);
        setRisk(Risk.LAGGY);
        addSettings(type);
    }

    @Override
    public void onDisable() {
        resetMovement();
        targetPos = null;
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    private void resetMovement() {
        if (mc.options != null) {
            mc.options.forwardKey.setPressed(false);
            mc.options.jumpKey.setPressed(false);
            if (mc.player != null) mc.player.setSprinting(false);
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.player.isGliding()) return;

        if (targetPos == null || !isValidLog(mc.world.getBlockState(targetPos).getBlock())) {
            targetPos = findNearestLog();
        }

        if (targetPos != null) {
            Vec3d playerPos = mc.player.getPos();
            Vec3d targetVec = Vec3d.ofCenter(targetPos);

            double dx = targetVec.x - playerPos.x;
            double dz = targetVec.z - playerPos.z;
            double distanceXZ = Math.sqrt(dx * dx + dz * dz);

            BlockPos posInFront = mc.player.getBlockPos().offset(mc.player.getHorizontalFacing());
            BlockPos headPosInFront = posInFront.up();

            boolean leafAtFeet = mc.world.getBlockState(posInFront).isIn(net.minecraft.registry.tag.BlockTags.LEAVES);
            boolean leafAtHead = mc.world.getBlockState(headPosInFront).isIn(net.minecraft.registry.tag.BlockTags.LEAVES);

            if (leafAtFeet || leafAtHead) {
                mc.options.forwardKey.setPressed(false);
                BlockPos leafToBreak = leafAtHead ? headPosInFront : posInFront;

                lookAt(leafToBreak, false);
                mc.interactionManager.updateBlockBreakingProgress(leafToBreak, Direction.UP);
                mc.player.swingHand(Hand.MAIN_HAND);
                return;
            }

            if (distanceXZ > 1.3) {
                lookAt(targetPos, true);
                mc.options.forwardKey.setPressed(true);

                if (distanceXZ > 2.5) mc.player.setSprinting(true);

                if (mc.player.horizontalCollision && mc.player.isOnGround()) {
                    if (mc.world.getBlockState(posInFront.up(2)).isAir()) {
                        mc.options.jumpKey.setPressed(true);
                    }
                } else {
                    mc.options.jumpKey.setPressed(false);
                }

            } else {
                resetMovement();
                lookAt(targetPos, false);

                mc.interactionManager.updateBlockBreakingProgress(targetPos, Direction.UP);
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        } else {
            resetMovement();
        }
    }

    private void lookAt(BlockPos pos, boolean walking) {
        Vec3d target = Vec3d.ofCenter(pos);
        double dx = target.x - mc.player.getX();
        double dy = target.y - (mc.player.getY() + mc.player.getStandingEyeHeight());
        double dz = target.z - mc.player.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, dist));

        mc.player.setYaw(mc.player.getYaw() + MathHelper.wrapDegrees(yaw - mc.player.getYaw()));

        if (walking) {
            mc.player.setPitch(0f);
        } else {
            mc.player.setPitch(MathHelper.clamp(pitch, -80f, 80f));
        }
    }

    private boolean isValidLog(Block block) {
        String mode = type.getMode();
        if (mode.equals("All")) return block.getTranslationKey().contains("log") || block.getTranslationKey().contains("stem");
        return switch (mode) {
            case "Oak" -> block == Blocks.OAK_LOG;
            case "Birch" -> block == Blocks.BIRCH_LOG;
            case "Spruce" -> block == Blocks.SPRUCE_LOG;
            case "Dark Oak" -> block == Blocks.DARK_OAK_LOG;
            case "Jungle" -> block == Blocks.JUNGLE_LOG;
            case "Acacia" -> block == Blocks.ACACIA_LOG;
            default -> false;
        };
    }

    private BlockPos findNearestLog() {
        int r = 24;
        BlockPos p = mc.player.getBlockPos();
        BlockPos best = null;
        double minD = Double.MAX_VALUE;
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = p.add(x, y, z);
                    if (isValidLog(mc.world.getBlockState(pos).getBlock())) {
                        double d = p.getSquaredDistance(pos);
                        if (d < minD) { minD = d; best = pos; }
                    }
                }
            }
        }
        return best;
    }
}