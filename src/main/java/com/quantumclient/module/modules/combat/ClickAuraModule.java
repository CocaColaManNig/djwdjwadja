package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.ModeSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class ClickAuraModule extends Module {

    public final NumberSetting range = new NumberSetting("Range", 1.0, 6.0, 4.0, 0.1);
    public final NumberSetting fov = new NumberSetting("FOV", 10.0, 360.0, 90.0, 10.0);
    public final ModeSetting priority = new ModeSetting("Priority", "Angle", "Distance", "Angle", "Health");
    public final BooleanSetting playersOnly = new BooleanSetting("Players Only", true);
    public final BooleanSetting smoothAim = new BooleanSetting("Smooth Aim", true);

    private final MinecraftClient mc = MinecraftClient.getInstance();
    private int attackDelay = 0;

    public ClickAuraModule() {
        super("ClickAura", "Attacks player when you click LMB without looking at him.", Category.COMBAT, 0);
        addSettings(range, fov, priority, playersOnly, smoothAim);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        if (mc.options.attackKey.isPressed()) {
            Entity target = findTarget();
            if (target != null) {
                if (smoothAim.isEnabled()) {
                    aim(target);
                }

                if (mc.player.getAttackCooldownProgress(0.5f) >= 1.0f) {
                    attack(target);
                }
            }
        }
    }

    private Entity findTarget() {
        List<Entity> targets = StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e instanceof LivingEntity && e != mc.player && ((LivingEntity) e).isAlive())
                .filter(e -> mc.player.distanceTo(e) <= range.getValue())
                .filter(e -> !playersOnly.isEnabled() || e instanceof PlayerEntity)
                .filter(this::isInFOV)
                .sorted(getComparator())
                .collect(Collectors.toList());

        return targets.isEmpty() ? null : targets.get(0);
    }

    private Comparator<Entity> getComparator() {
        switch (priority.getMode()) {
            case "Distance":
                return Comparator.comparingDouble(e -> mc.player.distanceTo(e));
            case "Health":
                return Comparator.comparingDouble(e -> ((LivingEntity) e).getHealth());
            default: // Angle
                return Comparator.comparingDouble(this::getRotationDiff);
        }
    }

    private void aim(Entity target) {
        float delta = mc.getRenderTickCounter().getTickDelta(false);

        double targetX = MathHelper.lerp(delta, target.prevX, target.getX());
        double targetY = MathHelper.lerp(delta, target.prevY, target.getY());
        double targetZ = MathHelper.lerp(delta, target.prevZ, target.getZ());

        Vec3d targetVec = new Vec3d(targetX, targetY + target.getStandingEyeHeight() * 0.72, targetZ);

        double diffX = targetVec.x - mc.player.getX();
        double diffY = targetVec.y - (mc.player.getY() + mc.player.getStandingEyeHeight());
        double diffZ = targetVec.z - mc.player.getZ();
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float targetYaw = MathHelper.wrapDegrees((float) Math.toDegrees(MathHelper.atan2(diffZ, diffX)) - 90F);
        float targetPitch = MathHelper.wrapDegrees((float) -Math.toDegrees(MathHelper.atan2(diffY, diffXZ)));

        float yawDiff = MathHelper.wrapDegrees(targetYaw - mc.player.getYaw());
        float pitchDiff = MathHelper.wrapDegrees(targetPitch - mc.player.getPitch());

        float speedMult = 0.02f * (float)range.getValue();

        mc.player.setYaw(mc.player.getYaw() + yawDiff * speedMult);
        mc.player.setPitch(mc.player.getPitch() + pitchDiff * speedMult);
    }

    private void attack(Entity target) {
        float yawBefore = mc.player.getYaw();
        float pitchBefore = mc.player.getPitch();

        Vec3d targetVec = target.getPos().add(0, target.getStandingEyeHeight() * 0.72, 0);
        double diffX = targetVec.x - mc.player.getX();
        double diffY = targetVec.y - (mc.player.getY() + mc.player.getStandingEyeHeight());
        double diffZ = targetVec.z - mc.player.getZ();
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float targetYaw = MathHelper.wrapDegrees((float) Math.toDegrees(MathHelper.atan2(diffZ, diffX)) - 90F);
        float targetPitch = MathHelper.wrapDegrees((float) -Math.toDegrees(MathHelper.atan2(diffY, diffXZ)));

        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);

    }
    private double getRotationDiff(Entity entity) {
        Vec3d center = entity.getBoundingBox().getCenter();
        double diffX = center.x - mc.player.getX();
        double diffZ = center.z - mc.player.getZ();
        float yaw = (float) (MathHelper.atan2(diffZ, diffX) * 180 / Math.PI) - 90;
        return Math.abs(MathHelper.wrapDegrees(yaw - mc.player.getYaw()));
    }

    private boolean isInFOV(Entity entity) {
        if (fov.getValue() >= 360) return true;
        return getRotationDiff(entity) <= fov.getValue() / 2f;
    }
    public void onLeftClick() {
        if (!this.isEnabled() || mc.player == null || mc.world == null) return;

        Entity target = findTarget();
        if (target != null) {
            attack(target);
        }
    }
}