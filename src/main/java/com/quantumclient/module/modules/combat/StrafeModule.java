package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import com.quantumclient.settings.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.Comparator;

public class StrafeModule extends Module {

    public final NumberSetting range = new NumberSetting("Range", 1.0, 6.0, 3.5, 0.1);
    public final NumberSetting speed = new NumberSetting("Speed", 0.1, 1.0, 0.24, 0.01);
    public final BooleanSetting onSpace = new BooleanSetting("Only on Space", true);
    public final BooleanSetting smartDirection = new BooleanSetting("Smart Direction", true);
    public final BooleanSetting showCircle = new BooleanSetting("Show Circle", true);

    private int direction = 1;
    private PlayerEntity target = null;

    public StrafeModule() {
        super("Strafe", "Automaticly strafes a player.", Category.COMBAT, 0);
        addSettings(range, speed, onSpace, smartDirection, showCircle);
        setRisk(Risk.RISKY);
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    public void onRender(MatrixStack matrices, Vec3d cameraPos) {
        if (!isEnabled() || !showCircle.isEnabled() || target == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();

        float r = 0.80f;
        float g = 0.40f;
        float b = 1.00f;
        float radius = (float) range.getValue();

        double renderX = target.getX() - cameraPos.x;
        double renderY = target.getY() - cameraPos.y + 0.02;
        double renderZ = target.getZ() - cameraPos.z;

        matrices.push();
        matrices.translate(renderX, renderY, renderZ);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        VertexConsumer fillBuffer = consumers.getBuffer(RenderLayer.getGui());
        drawCircle(matrix, fillBuffer, radius, r, g, b, 0.15f, true);

        VertexConsumer lineBuffer = consumers.getBuffer(RenderLayer.getLines());
        drawCircle(matrix, lineBuffer, radius, r, g, b, 0.8f, false);

        matrices.pop();
        consumers.draw();
    }

    public void onUpdate() {
        if (mc.player == null || mc.world == null) return;

        if (onSpace.isEnabled() && !mc.options.jumpKey.isPressed()) {
            target = null;
            return;
        }

        target = mc.world.getPlayers().stream()
                .filter(p -> !com.quantumclient.module.modules.render.FreecamModule.isFakePlayer(p))
                .filter(p -> p != mc.player && p.isAlive())
                .filter(p -> mc.player.distanceTo(p) <= range.getValue() + 2.0)
                .min(Comparator.comparingDouble(p -> mc.player.distanceTo(p)))
                .orElse(null);

        if (target != null) {
            doStrafe(target);
        }
    }

    private void doStrafe(PlayerEntity target) {
        double currentDist = mc.player.distanceTo(target);

        double diffX = target.getX() - mc.player.getX();
        double diffZ = target.getZ() - mc.player.getZ();
        float yaw = (float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90F;

        if (mc.player.horizontalCollision && smartDirection.isEnabled()) {
            direction *= -1;
        }

        double rangeSetting = range.getValue();
        float adjustYaw = 90.0f;
        if (currentDist > rangeSetting) {
            adjustYaw -= (float) Math.min(30, (currentDist - rangeSetting) * 15);
        } else if (currentDist < rangeSetting) {
            adjustYaw += (float) Math.min(30, (rangeSetting - currentDist) * 15);
        }

        float finalYaw = yaw + (adjustYaw * direction);

        double moveX = -Math.sin(Math.toRadians(finalYaw)) * speed.getValue();
        double moveZ = Math.cos(Math.toRadians(finalYaw)) * speed.getValue();

        mc.player.setVelocity(moveX, mc.player.getVelocity().y, moveZ);
    }
    private void drawCircle(Matrix4f matrix, VertexConsumer buffer, float radius, float r, float g, float b, float a, boolean fill) {
        for (int i = 0; i < 360; i += 10) {
            float a1 = (float) Math.toRadians(i);
            float a2 = (float) Math.toRadians(i + 10);

            if (fill) {
                buffer.vertex(matrix, 0, 0, 0).color(r, g, b, a);
                buffer.vertex(matrix, (float)Math.sin(a1)*radius, 0, (float)Math.cos(a1)*radius).color(r, g, b, a);
                buffer.vertex(matrix, (float)Math.sin(a2)*radius, 0, (float)Math.cos(a2)*radius).color(r, g, b, a);
            } else {
                buffer.vertex(matrix, (float)Math.sin(a1)*radius, 0, (float)Math.cos(a1)*radius).color(r, g, b, a).normal(0, 1, 0);
                buffer.vertex(matrix, (float)Math.sin(a2)*radius, 0, (float)Math.cos(a2)*radius).color(r, g, b, a).normal(0, 1, 0);
            }
        }
    }
}