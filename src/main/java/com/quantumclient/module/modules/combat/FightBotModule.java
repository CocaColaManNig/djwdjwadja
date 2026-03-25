package com.quantumclient.module.modules.combat;

import com.quantumclient.QuantumClient;
import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import java.util.Comparator;
import java.util.stream.StreamSupport;

public class FightBotModule extends Module {

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public final NumberSetting range = new NumberSetting("Range", 2.0, 100.0, 20.0, 1.0);
    public final NumberSetting attackRange = new NumberSetting("Attack Range", 1.0, 6.0, 3.8, 0.1);
    public final BooleanSetting stopAtRange = new BooleanSetting("Stop At Range", true);
    public final BooleanSetting ignoreFalls = new BooleanSetting("Ignore Falls", true);

    private Entity target;

    public FightBotModule() {
        super("FightBot", "An intelligent bot that fights for you.", Category.COMBAT, 0);
        addSettings(range, attackRange, stopAtRange, ignoreFalls);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        target = findTarget();

        if (target == null) {
            stopMovement();
            return;
        }

        double distance = mc.player.distanceTo(target);

        lookAtEntity(target);

        if (distance > (stopAtRange.isEnabled() ? attackRange.getValue() - 0.5 : 0.5)) {
            mc.options.forwardKey.setPressed(true);

            if (!mc.player.isSprinting() && mc.player.getHungerManager().getFoodLevel() > 6) {
                mc.player.setSprinting(true);
            }

            if (mc.player.horizontalCollision && mc.player.isOnGround()) {
                mc.player.jump();
            }

            int dropHeight = getDropHeight();

            if (dropHeight > 0) {
                if (ignoreFalls.isEnabled()) {
                    mc.options.sneakKey.setPressed(dropHeight > 3);
                } else {
                    mc.options.sneakKey.setPressed(true);
                }
            } else {
                mc.options.sneakKey.setPressed(false);
            }

        } else {
            stopMovement();
        }

        if (distance <= attackRange.getValue() && mc.player.getAttackCooldownProgress(0) >= 1.0f) {
            attack(target);
        }
    }

    private int getDropHeight() {
        Vec3d lookVec = mc.player.getRotationVec(1.0F).multiply(0.5);
        BlockPos posInFront = BlockPos.ofFloored(mc.player.getX() + lookVec.x, mc.player.getY(), mc.player.getZ() + lookVec.z);

        if (mc.world.getBlockState(posInFront).isSolid()) return 0;

        for (int i = 1; i <= 5; i++) {
            if (mc.world.getBlockState(posInFront.down(i)).isSolid()) {
                return i;
            }
        }
        return 6;
    }

    private void stopMovement() {
        mc.options.forwardKey.setPressed(false);
        mc.options.sneakKey.setPressed(false);
    }

    private void lookAtEntity(Entity entity) {
        Vec3d targetVec = entity.getEyePos();
        Vec3d playerVec = mc.player.getEyePos();
        double diffX = targetVec.x - playerVec.x;
        double diffY = targetVec.y - playerVec.y;
        double diffZ = targetVec.z - playerVec.z;
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);
        float yaw = (float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90F;
        float pitch = (float) -Math.toDegrees(Math.atan2(diffY, diffXZ));
        mc.player.setYaw(yaw);
        mc.player.setPitch(pitch);
    }

    private void attack(Entity entity) {
        if (QuantumClient.INSTANCE.moduleManager != null) {
            CriticalsModule critMod = QuantumClient.INSTANCE.moduleManager.getModule(CriticalsModule.class);
            if (critMod != null && critMod.isEnabled()) {
                critMod.onAttack(entity);
            }
        }
        mc.interactionManager.attackEntity(mc.player, entity);
        mc.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
    }

    private Entity findTarget() {
        return StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e instanceof PlayerEntity && e != mc.player && e.isAlive())
                .filter(e -> mc.player.distanceTo(e) <= range.getValue())
                .min(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .orElse(null);
    }

    @Override
    public void onDisable() {
        stopMovement();
        target = null;
    }
}