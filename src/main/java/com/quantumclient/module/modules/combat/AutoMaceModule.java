package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.module.modules.render.SkeletonESPModule;
import com.quantumclient.settings.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

public class AutoMaceModule extends Module {

    private final NumberSetting range = new NumberSetting("Range", 1.0, 10.0, 5.5, 0.5);
    private final NumberSetting minDistance = new NumberSetting("Min Distance", 0.0, 5.0, 3.5, 0.5);
    private final BooleanSetting autoSwitch = new BooleanSetting("Auto Switch", true);
    private final BooleanSetting lookAt = new BooleanSetting("Look At", true);
    private final BooleanSetting highlight = new BooleanSetting("Highlight Target", true);

    public AutoMaceModule() {
        super("AutoMace", "An adanvced combat system, hitting players automaticly with a mace, in perfect timing.", Category.COMBAT, 0);
        addSettings(range, minDistance, autoSwitch, lookAt, highlight);
    }

    private final MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onUpdate() {
        if (mc.player == null || mc.world == null) {
            SkeletonESPModule.targetFromModules = null;
            return;
        }

        Entity target = findTarget();

        if (highlight.isEnabled()) {
            SkeletonESPModule.targetFromModules = target;
        } else {
            SkeletonESPModule.targetFromModules = null;
            return;
        }

        if (target != null) {
            if (autoSwitch.isEnabled() && !mc.player.getMainHandStack().isOf(Items.MACE)) {
                for (int i = 0; i < 9; i++) {
                    if (mc.player.getInventory().getStack(i).isOf(Items.MACE)) {
                        mc.player.getInventory().selectedSlot = i;
                        break;
                    }
                }
            }

            if (!mc.player.getMainHandStack().isOf(Items.MACE)) return;

            double dist = mc.player.distanceTo(target);

            if (!mc.player.isOnGround() && dist <= minDistance.getValue()) {

                if (lookAt.isEnabled()) {
                    lookAtEntity(target);
                }

                if (mc.player.getAttackCooldownProgress(0.5f) >= 0.95f) {
                    mc.interactionManager.attackEntity(mc.player, target);
                    mc.player.swingHand(Hand.MAIN_HAND);
                }
            }
        }
    }

    private Entity findTarget() {
        Entity bestTarget = null;
        double closestDist = range.getValue();

        for (Entity e : mc.world.getEntities()) {
            if (e instanceof LivingEntity && e != mc.player && e.isAlive()) {
                double dist = mc.player.distanceTo(e);
                if (dist <= closestDist) {
                    closestDist = dist;
                    bestTarget = e;
                }
            }
        }
        return bestTarget;
    }

    private void lookAtEntity(Entity target) {
        double dx = target.getX() - mc.player.getX();
        double dy = (target.getY() + target.getStandingEyeHeight() * 0.5) - (mc.player.getY() + mc.player.getStandingEyeHeight());
        double dz = target.getZ() - mc.player.getZ();
        double d = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.atan2(dz, dx) * 180 / Math.PI) - 90;
        float pitch = (float) -(Math.atan2(dy, d) * 180 / Math.PI);
        mc.player.setYaw(yaw);
        mc.player.setPitch(pitch);
    }

    @Override
    public void onDisable() {
        SkeletonESPModule.targetFromModules = null;
        super.onDisable();
    }
}