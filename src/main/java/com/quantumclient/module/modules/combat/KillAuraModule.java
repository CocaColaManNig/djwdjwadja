package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import com.quantumclient.settings.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

import java.lang.management.MemoryNotificationInfo;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class KillAuraModule extends Module {

    public final NumberSetting minCps = new NumberSetting("Min CPS", 6, 20, 8, 1);
    public final NumberSetting maxCps = new NumberSetting("Max CPS", 6, 20, 12, 1);
    public final NumberSetting range = new NumberSetting("Range", 1.0, 6.0, 3.1, 0.1); // Zmniejszyłem domyślny max do 6.0 (bezpieczniej)
    public final NumberSetting fov = new NumberSetting("FOV", 30, 360, 360, 10);
    public final BooleanSetting cooldown = new BooleanSetting("Use Cooldown", true); // Legalny cooldown 1.9+
    public final BooleanSetting criticalOnly = new BooleanSetting("Critical Hits Only", false);
    public final BooleanSetting playersOnly = new BooleanSetting("Players Only", true);

    private final Random random = new Random();
    private long lastAttackTime = 0;
    private long nextDelay = 0;

    public KillAuraModule() {
        super("KillAura", "Advanced combat module.", Category.COMBAT, 0);
        addSettings(minCps, maxCps, range, fov, cooldown, criticalOnly, playersOnly);
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        if (cooldown.isEnabled() && mc.player.getAttackCooldownProgress(0.0f) < 1.0f) return;

        long currentTime = System.currentTimeMillis();
        if (currentTime - lastAttackTime < nextDelay) return;

        if (criticalOnly.isEnabled()) {
            boolean isFalling = mc.player.fallDistance > 0.05f || (!mc.player.isOnGround() && mc.player.getVelocity().y < 0);
            if (!isFalling) return;
        }

        List<Entity> targets = StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e instanceof LivingEntity && e != mc.player && ((LivingEntity) e).isAlive())
                .filter(e -> mc.player.distanceTo(e) <= range.getValue())
                .filter(e -> !playersOnly.isEnabled() || e instanceof PlayerEntity)
                .filter(this::isInFOV)
                .sorted(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .collect(Collectors.toList());

        if (!targets.isEmpty()) {
            Entity target = targets.get(0);

            if (mc.interactionManager != null) {
                mc.interactionManager.attackEntity(mc.player, target);
                mc.player.swingHand(Hand.MAIN_HAND);

                lastAttackTime = currentTime;

                double currentMin = minCps.getValue();
                double currentMax = maxCps.getValue();
                if (currentMin > currentMax) currentMin = currentMax;

                double randomCps = currentMin + (random.nextDouble() * (currentMax - currentMin));
                this.nextDelay = (long) (1000.0 / randomCps);

                this.nextDelay += random.nextInt(20) - 10;
            }
        }
    }

    private boolean isInFOV(Entity entity) {
        if (fov.getValue() >= 360) return true;
        double diffX = entity.getX() - mc.player.getX();
        double diffZ = entity.getZ() - mc.player.getZ();
        float yaw = (float) (MathHelper.atan2(diffZ, diffX) * 180 / Math.PI) - 90;
        float deltaYaw = MathHelper.wrapDegrees(yaw - mc.player.getYaw());
        return Math.abs(deltaYaw) <= fov.getValue() / 2f;
    }
}