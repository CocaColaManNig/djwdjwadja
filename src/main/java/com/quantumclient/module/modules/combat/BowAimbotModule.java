package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.ModeSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL11;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class BowAimbotModule extends Module {

    public final NumberSetting range = new NumberSetting("Range", 5.0, 100.0, 40.0, 1.0);
    public final NumberSetting prediction = new NumberSetting("Predict", 0.0, 2.0, 0.5, 0.05);
    public final ModeSetting priority = new ModeSetting("Priority", "Distance", "Distance", "Angle", "Health");
    public final BooleanSetting playersOnly = new BooleanSetting("Players Only", true);
    public final BooleanSetting gravityComp = new BooleanSetting("Predict Gravity", true);
    public final BooleanSetting autoRelease = new BooleanSetting("Auto Release", false);
    public final BooleanSetting trajectory = new BooleanSetting("Trajectory (FIXING)", true);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public BowAimbotModule() {
        super("BowAimbot", "Aims at players with bow.", Category.COMBAT, 0);
        addSettings(range, prediction, priority, playersOnly, gravityComp, autoRelease, trajectory);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        ItemStack stack = mc.player.getMainHandStack();
        boolean isBow = stack.getItem() instanceof BowItem;
        boolean isCrossbow = stack.getItem() instanceof CrossbowItem;

        if (!isBow && !isCrossbow) return;

        if (isBow && !mc.player.isUsingItem()) return;
        if (isCrossbow && !CrossbowItem.isCharged(stack)) return;

        Entity target = findTarget();
        if (target != null) {
            float maxVelocity = isCrossbow ? 3.15f : 3.0f;

            aim(target, maxVelocity);

            if (autoRelease.isEnabled() && isBow && mc.player.getItemUseTime() >= 20) {
                mc.interactionManager.stopUsingItem(mc.player);
            }
        }
    }

    private void aim(Entity target, float v) {
        double dist = mc.player.distanceTo(target);

        double t = dist / (v * 20.0);
        double posX = target.getX() + (target.getX() - target.prevX) * t * 20.0 * prediction.getValue();
        double posZ = target.getZ() + (target.getZ() - target.prevZ) * t * 20.0 * prediction.getValue();

        double posY = target.getY() + target.getStandingEyeHeight();

        if (gravityComp.isEnabled()) {
            double yCorrection = (dist * dist) * 0.0035;

            posY += yCorrection;
        }

        double diffX = posX - mc.player.getX();
        double diffY = posY - (mc.player.getY() + mc.player.getStandingEyeHeight());
        double diffZ = posZ - mc.player.getZ();
        double hDist = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float targetYaw = (float) Math.toDegrees(MathHelper.atan2(diffZ, diffX)) - 90;
        float targetPitch = (float) -Math.toDegrees(MathHelper.atan2(diffY, hDist));

        mc.player.setYaw(targetYaw);
        mc.player.setPitch(targetPitch);
    }

    public void onRender(MatrixStack matrices) {
        if (!trajectory.isEnabled() || mc.player == null) return;

        ItemStack stack = mc.player.getMainHandStack();
        if (!(stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem)) return;

        float v = 0;
        if (stack.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(stack)) {
            v = 3.15f;
        } else if (mc.player.isUsingItem()) {
            v = mc.player.getItemUseTime() / 20.0f;
            v = (v * v + v * 2.0f) / 3.0f;
            if (v > 1.0f) v = 1.0f;
            v *= 3.0f;
        }

        if (v < 0.1f) return;

        drawTrajectoryLine(matrices, v);
    }

    private void drawTrajectoryLine(MatrixStack matrices, float v) {
        System.out.println("drawing projectory line");
    }

    private Entity findTarget() {
        return StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e instanceof LivingEntity && e != mc.player && e.isAlive())
                .filter(e -> mc.player.distanceTo(e) <= range.getValue())
                .filter(e -> !playersOnly.isEnabled() || e instanceof PlayerEntity)
                .sorted(getComparator())
                .findFirst()
                .orElse(null);
    }

    private Comparator<Entity> getComparator() {
        return switch (priority.getMode()) {
            case "Health" -> Comparator.comparingDouble(e -> ((LivingEntity) e).getHealth());
            case "Angle" -> Comparator.comparingDouble(this::getRotationDiff);
            default -> Comparator.comparingDouble(e -> mc.player.distanceTo(e));
        };
    }

    private double getRotationDiff(Entity entity) {
        Vec3d center = entity.getBoundingBox().getCenter();
        double diffX = center.x - mc.player.getX();
        double diffZ = center.z - mc.player.getZ();
        float yaw = (float) (MathHelper.atan2(diffZ, diffX) * 180 / Math.PI) - 90;
        return Math.abs(MathHelper.wrapDegrees(yaw - mc.player.getYaw()));
    }
}