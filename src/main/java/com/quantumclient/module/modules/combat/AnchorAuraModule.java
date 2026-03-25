package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class AnchorAuraModule extends Module {

    private final NumberSetting range = new NumberSetting("Range", 1.0, 5.0, 4.5, 0.1);
    private int tickDelay = 0;

    public AnchorAuraModule() {
        super("AnchorAura", "Silent & Fast Anchor Exploit", Category.COMBAT, 0);
        addSetting(range);
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    private BlockPos lastAnchorPos = null;

    @Override
    public void onUpdate() {
        if (mc.player == null || mc.world == null) return;

        if (tickDelay > 0) {
            tickDelay--;
            return;
        }

        PlayerEntity target = getNearestTarget();
        if (target == null) {
            lastAnchorPos = null;
            return;
        }

        if (lastAnchorPos == null || mc.world.getBlockState(lastAnchorPos).isAir()) {
            for (Direction dir : Direction.Type.HORIZONTAL) {
                BlockPos check = target.getBlockPos().offset(dir);
                if (mc.world.getBlockState(check).isAir()) {
                    lastAnchorPos = check;
                    break;
                }
            }
        }

        if (lastAnchorPos == null) return;

        boolean isAnchor = mc.world.getBlockState(lastAnchorPos).getBlock() == Blocks.RESPAWN_ANCHOR;

        if (!isAnchor) {
            int anchorSlot = findItem(Items.RESPAWN_ANCHOR);
            if (anchorSlot != -1) {
                int oldSlot = mc.player.getInventory().selectedSlot;
                mc.player.getInventory().selectedSlot = anchorSlot;

                silentInteract(lastAnchorPos.down(), Direction.UP);

                mc.player.getInventory().selectedSlot = oldSlot;
                tickDelay = 5;
            }
        } else {
            int charges = mc.world.getBlockState(lastAnchorPos).get(RespawnAnchorBlock.CHARGES);

            if (charges == 0) {
                int glowSlot = findItem(Items.GLOWSTONE);
                if (glowSlot != -1) {
                    int oldSlot = mc.player.getInventory().selectedSlot;
                    mc.player.getInventory().selectedSlot = glowSlot;

                    silentInteract(lastAnchorPos, Direction.UP);

                    mc.player.getInventory().selectedSlot = oldSlot;
                    tickDelay = 3;
                }
            } else {
                if (mc.player.getMainHandStack().getItem() == Items.GLOWSTONE) {
                    mc.player.getInventory().selectedSlot = (mc.player.getInventory().selectedSlot + 1) % 9;
                }

                silentInteract(lastAnchorPos, Direction.UP);
                tickDelay = 4;
            }
        }
    }

    private void silentInteract(BlockPos pos, Direction side) {
        Vec3d hitVec = new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);

        float[] rotations = getRotations(hitVec);

        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                    rotations[0], rotations[1], mc.player.isOnGround(), false
            ));
        }

        BlockHitResult hit = new BlockHitResult(hitVec, side, pos, false);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private float[] getRotations(Vec3d target) {
        double diffX = target.x - mc.player.getX();
        double diffY = target.y - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
        double diffZ = target.z - mc.player.getZ();
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float yaw = (float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90F;
        float pitch = (float) -Math.toDegrees(Math.atan2(diffY, diffXZ));
        return new float[]{yaw, pitch};
    }

    private int findItem(net.minecraft.item.Item item) {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == item) return i;
        }
        return -1;
    }

    private PlayerEntity getNearestTarget() {
        return mc.world.getPlayers().stream()
                .filter(p -> p != mc.player && p.isAlive() && !p.isCreative())
                .filter(p -> mc.player.distanceTo(p) <= range.getValue())
                .min((p1, p2) -> Float.compare(mc.player.distanceTo(p1), mc.player.distanceTo(p2)))
                .orElse(null);
    }
}