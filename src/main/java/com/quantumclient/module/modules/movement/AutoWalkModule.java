package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class AutoWalkModule extends Module {

    private final BooleanSetting jumpOnBlocks = new BooleanSetting("Jump On Blocks", true);
    private final BooleanSetting autoSprint = new BooleanSetting("Auto Sprint", true);
    private final BooleanSetting avoidVoids = new BooleanSetting("Avoid Voids", true);

    public AutoWalkModule() {
        super("AutoWalk", "Walks forward with optional jumping, sprinting and void protection", Category.MOVEMENT, 0);
        addSettings(jumpOnBlocks, autoSprint, avoidVoids);
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onDisable() {
        if (mc.options != null) {
            mc.options.forwardKey.setPressed(false);
            mc.options.jumpKey.setPressed(false);
        }
        if (mc.player != null) {
            mc.player.setSprinting(false);
        }
        super.onDisable();
    }

    @Override
    public void onTick() {
        if (!this.isEnabled() || mc.player == null || mc.world == null) return;

        if (avoidVoids.isEnabled() && mc.player.isOnGround()) {
            if (isVoidInFront()) {
                mc.options.forwardKey.setPressed(false);
                mc.player.setSprinting(false);
                return;
            }
        }

        mc.options.forwardKey.setPressed(true);

        if (autoSprint.isEnabled() && !mc.player.horizontalCollision && mc.player.getHungerManager().getFoodLevel() > 6) {
            mc.player.setSprinting(true);
        }

        if (mc.player.horizontalCollision) {
            if (jumpOnBlocks.isEnabled() && mc.player.isOnGround()) {
                if (canJumpOver()) {
                    mc.player.jump();
                }
            }
        }
    }

    private boolean isVoidInFront() {
        Vec3d lookVec = mc.player.getRotationVec(1.0f).multiply(1.0, 0, 1).normalize();
        BlockPos posInFront = BlockPos.ofFloored(mc.player.getPos().add(lookVec.multiply(0.8)));

        for (int i = 0; i <= 5; i++) {
            if (!mc.world.getBlockState(posInFront.down(i)).getCollisionShape(mc.world, posInFront.down(i)).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private boolean canJumpOver() {
        Vec3d lookVec = mc.player.getRotationVec(1.0f).multiply(1.0, 0, 1).normalize();
        BlockPos posInFront = BlockPos.ofFloored(mc.player.getPos().add(lookVec.multiply(0.8)));
        BlockPos headSpace = posInFront.up(2);
        return mc.world.getBlockState(headSpace).getCollisionShape(mc.world, headSpace).isEmpty();
    }
}