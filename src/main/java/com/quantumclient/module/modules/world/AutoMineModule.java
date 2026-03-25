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

public class AutoMineModule extends Module {

    public final ModeSetting targetOre = new ModeSetting("Ore", "Diamond", "All", "Diamond", "Coal", "Gold", "Iron", "Netherite");
    private BlockPos targetPos = null;

    public AutoMineModule() {
        super("AutoMine", "Automaticly finds ores and mines them.", Category.WORLD, 0);
        setRisk(Risk.LAGGY);
        addSettings(targetOre);
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        if (targetPos == null || !isTargetBlock(mc.world.getBlockState(targetPos).getBlock())) {
            targetPos = findNearestOre(32);
        }

        if (targetPos == null) {
            resetMovement();
            return;
        }

        BlockPos pPos = mc.player.getBlockPos();
        Direction facing = mc.player.getHorizontalFacing();

        BlockPos forwardFeet = pPos.offset(facing);
        BlockPos forwardHead = forwardFeet.up();
        BlockPos aboveHead = pPos.up(2);

        double distToTarget = mc.player.getPos().distanceTo(Vec3d.ofCenter(targetPos));
        int yDiff = targetPos.getY() - pPos.getY();

        if (distToTarget > 1.5) {
            if (yDiff > 0) {
                if (mineIfSolid(aboveHead)) return;
                if (mineIfSolid(forwardHead.up())) return;
                if (mineIfSolid(forwardHead)) return;
                if (mineIfSolid(forwardFeet)) return;

                if (mc.player.horizontalCollision && mc.player.isOnGround()) mc.player.jump();
            } else if (yDiff < 0) {
                if (mineIfSolid(forwardFeet)) return;
                if (mineIfSolid(forwardFeet.down())) return;
            } else {
                if (mineIfSolid(forwardHead)) return;
                if (mineIfSolid(forwardFeet)) return;
            }

            lookAt(targetPos, true);
            mc.options.forwardKey.setPressed(true);
            mc.player.setSprinting(true);
        }
        else {
            resetMovement();
            lookAt(targetPos, false);
            mineBlock(targetPos);
            if (mc.world.getBlockState(targetPos).isAir()) targetPos = null;
        }
    }

    private boolean mineIfSolid(BlockPos pos) {
        if (!mc.world.getBlockState(pos).isAir() && !mc.world.getBlockState(pos).isLiquid()) {
            mc.options.forwardKey.setPressed(false);

            lookAt(pos, false);
            mineBlock(pos);
            return true;
        }
        return false;
    }

    private void mineBlock(BlockPos pos) {
        mc.interactionManager.updateBlockBreakingProgress(pos, Direction.UP);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private void lookAt(BlockPos pos, boolean walking) {
        Vec3d target = Vec3d.ofCenter(pos);
        double dx = target.x - mc.player.getX();
        double dy = target.y - (mc.player.getY() + mc.player.getStandingEyeHeight());
        double dz = target.z - mc.player.getZ();

        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));

        mc.player.setYaw(mc.player.getYaw() + MathHelper.wrapDegrees(yaw - mc.player.getYaw()));
        mc.player.setPitch(walking ? 0 : MathHelper.clamp(pitch, -85f, 85f));
    }

    private void resetMovement() {
        mc.options.forwardKey.setPressed(false);
        mc.player.setSprinting(false);
    }

    private boolean isTargetBlock(Block block) {
        String mode = targetOre.getMode();
        if (mode.equals("All")) return block.getTranslationKey().contains("ore") || block == Blocks.ANCIENT_DEBRIS;
        return block.getTranslationKey().toLowerCase().contains(mode.toLowerCase());
    }

    private BlockPos findNearestOre(int range) {
        BlockPos p = mc.player.getBlockPos();
        BlockPos closest = null;
        double minD = Double.MAX_VALUE;

        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    BlockPos pos = p.add(x, y, z);
                    if (isTargetBlock(mc.world.getBlockState(pos).getBlock())) {
                        double d = p.getSquaredDistance(pos);
                        if (d < minD) { minD = d; closest = pos; }
                    }
                }
            }
        }
        return closest;
    }
}