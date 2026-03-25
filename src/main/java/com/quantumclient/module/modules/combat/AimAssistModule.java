package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class AimAssistModule extends Module {

    public final NumberSetting range = new NumberSetting("Range", 1.0, 6.0, 4.5, 0.1);
    public final NumberSetting speed = new NumberSetting("Speed", 1.0, 20.0, 5.0, 0.5);
    public final NumberSetting fov = new NumberSetting("FOV", 10.0, 360.0, 120.0, 10.0);
    public final BooleanSetting lockOn = new BooleanSetting("Lock-on", false);
    public final BooleanSetting checkLOS = new BooleanSetting("Check Line of Sight", true);
    public final BooleanSetting playersOnly = new BooleanSetting("Players Only", true);
    public final BooleanSetting pauseOnContainers = new BooleanSetting("Pause on Containers", true);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public AimAssistModule() {
        super("AimAssist", "Automaticly aims at player.", Category.COMBAT, 0);
        addSettings(range, speed, fov, lockOn, checkLOS, playersOnly, pauseOnContainers);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        if (pauseOnContainers.isEnabled() && mc.currentScreen instanceof HandledScreen) return;

        Entity target = StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e instanceof LivingEntity && e != mc.player && ((LivingEntity) e).isAlive())
                .filter(e -> mc.player.distanceTo(e) <= range.getValue())
                .filter(e -> !playersOnly.isEnabled() || e instanceof PlayerEntity)
                .filter(this::isInFOV)
                .filter(this::hasLineOfSight)
                .sorted(Comparator.comparingDouble(this::getRotationDiff))
                .findFirst()
                .orElse(null);

        if (target != null) {
            aim(target);
        }
    }

    private void aim(Entity target) {
        float delta = mc.getRenderTickCounter().getTickDelta(false);

        double targetX = MathHelper.lerp(delta, target.prevX, target.getX());
        double targetY = MathHelper.lerp(delta, target.prevY, target.getY());
        double targetZ = MathHelper.lerp(delta, target.prevZ, target.getZ());

        Vec3d targetVec = new Vec3d(targetX, targetY + target.getStandingEyeHeight() * 0.72, targetZ);

        double playerX = MathHelper.lerp(delta, mc.player.prevX, mc.player.getX());
        double playerY = MathHelper.lerp(delta, mc.player.prevY, mc.player.getY());
        double playerZ = MathHelper.lerp(delta, mc.player.prevZ, mc.player.getZ());
        Vec3d eyePos = new Vec3d(playerX, playerY + mc.player.getStandingEyeHeight(), playerZ);

        double diffX = targetVec.x - eyePos.x;
        double diffY = targetVec.y - eyePos.y;
        double diffZ = targetVec.z - eyePos.z;
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float targetYaw = MathHelper.wrapDegrees((float) Math.toDegrees(MathHelper.atan2(diffZ, diffX)) - 90F);
        float targetPitch = MathHelper.wrapDegrees((float) -Math.toDegrees(MathHelper.atan2(diffY, diffXZ)));

        if (lockOn.isEnabled()) {
            mc.player.setYaw(targetYaw);
            mc.player.setPitch(targetPitch);
            return;
        }

        float yawDiff = MathHelper.wrapDegrees(targetYaw - mc.player.getYaw());
        float pitchDiff = MathHelper.wrapDegrees(targetPitch - mc.player.getPitch());

        double rotationDistance = Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff);

        if (rotationDistance < 0.03) return;

        double distanceFactor = Math.max(0.1, Math.min(1.0, rotationDistance / 15.0));
        float speedMultiplier = (float) (speed.getValue() * 0.035f * distanceFactor);

        if (Math.abs(yawDiff) > 0.05f) {
            mc.player.setYaw(mc.player.getYaw() + (yawDiff * speedMultiplier));
        }
        if (Math.abs(pitchDiff) > 0.05f) {
            mc.player.setPitch(mc.player.getPitch() + (pitchDiff * speedMultiplier));
        }
    }

    private double getRotationDiff(Entity entity) {
        Vec3d targetPos = entity.getPos().add(0, entity.getStandingEyeHeight(), 0);
        double diffX = targetPos.x - mc.player.getX();
        double diffZ = targetPos.z - mc.player.getZ();
        float yaw = (float) (MathHelper.atan2(diffZ, diffX) * 180 / Math.PI) - 90;
        return Math.abs(MathHelper.wrapDegrees(yaw - mc.player.getYaw()));
    }

    private boolean isInFOV(Entity entity) {
        if (fov.getValue() >= 360) return true;
        return getRotationDiff(entity) <= fov.getValue() / 2f;
    }

    private boolean hasLineOfSight(Entity entity) {
        if (!checkLOS.isEnabled()) return true;
        return mc.player.canSee(entity);
    }
}