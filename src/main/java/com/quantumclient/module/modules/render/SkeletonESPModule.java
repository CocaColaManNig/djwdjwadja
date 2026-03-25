package com.quantumclient.module.modules.render;

import com.quantumclient.event.EventManager;
import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import com.quantumclient.event.listeners.RenderListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import org.joml.Matrix4f;
import java.awt.Color;

public class SkeletonESPModule extends Module implements RenderListener {

    private final BooleanSetting throughWalls = new BooleanSetting("Through Walls", true);
    private final NumberSetting thickness = new NumberSetting("Thickness", 1.0, 5.0, 2.0, 0.1);
    private int skeletonColor = 0x00FF00;
    public static Entity targetFromModules = null;

    public SkeletonESPModule() {
        super("SkeletonESP", "Skeleton ESP, shows all the player parts in boxes.", Category.RENDER, 0);
        setRisk(Risk.LAGGY);
        addSettings(throughWalls, thickness);
        EventManager.getInstance().registerRenderListener(this);
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (!isEnabled() && targetFromModules == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        Vec3d cameraPos = context.camera().getPos();
        float tickDelta = context.tickCounter().getTickDelta(true);

        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = consumers.getBuffer(throughWalls.isEnabled() ? getLinesNoDepth() : RenderLayer.getLines());

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (com.quantumclient.module.modules.render.FreecamModule.isFakePlayer(player)) continue;
            boolean isTarget = (player == targetFromModules);
            if (!isEnabled() && !isTarget) continue;

            if (player == mc.player && mc.options.getPerspective().isFirstPerson()) continue;
            if (!player.isAlive()) continue;

            float r, g, b, a = 1.0f;
            if (isTarget) {
                r = 1.0f; g = 0.0f; b = 0.0f;
            } else {
                Color col = new Color(skeletonColor);
                r = col.getRed() / 255f;
                g = col.getGreen() / 255f;
                b = col.getBlue() / 255f;
            }

            matrices.push();

            double x = MathHelper.lerp(tickDelta, player.prevX, player.getX()) - cameraPos.x;
            double y = MathHelper.lerp(tickDelta, player.prevY, player.getY()) - cameraPos.y;
            double z = MathHelper.lerp(tickDelta, player.prevZ, player.getZ()) - cameraPos.z;
            matrices.translate(x, y, z);

            float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, player.prevBodyYaw, player.bodyYaw);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-bodyYaw));


            float handSwing = player.getHandSwingProgress(tickDelta);
            float attackAnim = MathHelper.sin(MathHelper.sqrt(handSwing) * (float)Math.PI);

            boolean isSneaking = player.isSneaking();
            boolean isSwimming = player.isInSwimmingPose();

            float limbDistance = player.limbAnimator.getPos(tickDelta);
            float limbAngle = player.limbAnimator.getSpeed(tickDelta);
            float swing = MathHelper.cos(limbDistance * 0.6662f) * 1.4f * limbAngle;

            float headYaw = MathHelper.lerpAngleDegrees(tickDelta, player.prevHeadYaw, player.headYaw);
            float headPitch = MathHelper.lerp(tickDelta, player.prevPitch, player.getPitch());

            matrices.push();
            if (isSwimming) matrices.translate(0, 0.35f, 0.9f);
            else matrices.translate(0, isSneaking ? 1.25f : 1.5f, isSneaking ? 0.3f : 0.0f);

            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-(headYaw - bodyYaw)));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(headPitch));
            drawPart(matrices, buffer, -0.23f, -0.1f, -0.23f, 0.23f, 0.35f, 0.23f, r, g, b, a);
            matrices.pop();

            matrices.push();
            if (isSneaking) matrices.translate(0, 0.6f, 0.3f);
            else if (isSwimming) matrices.translate(0, 0.35f, 0.35f);
            else matrices.translate(0, 0.7f, 0);

            if (isSneaking) matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(25.0f));
            if (isSwimming) matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0f));
            drawPart(matrices, buffer, -0.25f, 0.0f, -0.15f, 0.25f, 0.75f, 0.15f, r, g, b, a);

            matrices.push();
            matrices.translate(0.35, 0.65, 0);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) Math.toDegrees(swing)));
            if (player.preferredHand == Hand.OFF_HAND && handSwing > 0) matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-attackAnim * 70.0f));
            drawPart(matrices, buffer, -0.15f, -0.7f, -0.15f, 0.15f, 0.05f, 0.15f, r, g, b, a);
            matrices.pop();

            matrices.push();
            matrices.translate(-0.35, 0.65, 0);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) Math.toDegrees(-swing)));
            if (player.preferredHand == Hand.MAIN_HAND && handSwing > 0) matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-attackAnim * 70.0f));
            drawPart(matrices, buffer, -0.15f, -0.7f, -0.15f, 0.15f, 0.05f, 0.15f, r, g, b, a);
            matrices.pop();
            matrices.pop();

            matrices.push();
            if (isSneaking) matrices.translate(0, 0.6f, 0.05f);
            else if (isSwimming) matrices.translate(0, 0.35f, 0.35f);
            else matrices.translate(0, 0.7f, 0);

            if (isSwimming) matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0f));

            matrices.push();
            matrices.translate(0.12, 0, 0);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) Math.toDegrees(-swing)));
            drawPart(matrices, buffer, -0.13f, -0.7f, -0.13f, 0.13f, 0.0f, 0.13f, r, g, b, a);
            matrices.pop();

            matrices.push();
            matrices.translate(-0.12, 0, 0);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) Math.toDegrees(swing)));
            drawPart(matrices, buffer, -0.13f, -0.7f, -0.13f, 0.13f, 0.0f, 0.13f, r, g, b, a);
            matrices.pop();

            matrices.pop();
            matrices.pop();
        }
    }

    private void drawPart(MatrixStack matrices, VertexConsumer buffer, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float width = (float) thickness.getValue();

        if (width <= 1.05f) {
            drawSingleBox(matrix, buffer, x1, y1, z1, x2, y2, z2, r, g, b, a);
        } else {
            float offset = 0.002f * width;
            drawSingleBox(matrix, buffer, x1, y1, z1, x2, y2, z2, r, g, b, a);
            drawSingleBox(matrix, buffer, x1 - offset, y1 - offset, z1 - offset, x2 + offset, y2 + offset, z2 + offset, r, g, b, a);
            drawSingleBox(matrix, buffer, x1 + offset, y1 + offset, z1 + offset, x2 - offset, y2 - offset, z2 - offset, r, g, b, a);
        }
    }

    private void drawSingleBox(Matrix4f matrix, VertexConsumer buffer, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
        addVertex(matrix, buffer, x1, y1, z1, r, g, b, a); addVertex(matrix, buffer, x2, y1, z1, r, g, b, a);
        addVertex(matrix, buffer, x2, y1, z1, r, g, b, a); addVertex(matrix, buffer, x2, y1, z2, r, g, b, a);
        addVertex(matrix, buffer, x2, y1, z2, r, g, b, a); addVertex(matrix, buffer, x1, y1, z2, r, g, b, a);
        addVertex(matrix, buffer, x1, y1, z2, r, g, b, a); addVertex(matrix, buffer, x1, y1, z1, r, g, b, a);

        addVertex(matrix, buffer, x1, y2, z1, r, g, b, a); addVertex(matrix, buffer, x2, y2, z1, r, g, b, a);
        addVertex(matrix, buffer, x2, y2, z1, r, g, b, a); addVertex(matrix, buffer, x2, y2, z2, r, g, b, a);
        addVertex(matrix, buffer, x2, y2, z2, r, g, b, a); addVertex(matrix, buffer, x1, y2, z2, r, g, b, a);
        addVertex(matrix, buffer, x1, y2, z2, r, g, b, a); addVertex(matrix, buffer, x1, y2, z1, r, g, b, a);

        addVertex(matrix, buffer, x1, y1, z1, r, g, b, a); addVertex(matrix, buffer, x1, y2, z1, r, g, b, a);
        addVertex(matrix, buffer, x2, y1, z1, r, g, b, a); addVertex(matrix, buffer, x2, y2, z1, r, g, b, a);
        addVertex(matrix, buffer, x2, y1, z2, r, g, b, a); addVertex(matrix, buffer, x2, y2, z2, r, g, b, a);
        addVertex(matrix, buffer, x1, y1, z2, r, g, b, a); addVertex(matrix, buffer, x1, y2, z2, r, g, b, a);
    }

    private void addVertex(Matrix4f matrix, VertexConsumer buffer, float x, float y, float z, float r, float g, float b, float a) {
        buffer.vertex(matrix, x, y, z).color(r, g, b, a).normal(0f, 1f, 0f);
    }

    private RenderLayer getLinesNoDepth() {
        return RenderLayer.of("lines_no_depth",
                VertexFormats.POSITION_COLOR,
                VertexFormat.DrawMode.LINES,
                1536,
                RenderLayer.MultiPhaseParameters.builder()
                        .program(RenderLayer.LINES_PROGRAM)
                        .transparency(RenderLayer.TRANSLUCENT_TRANSPARENCY)
                        .layering(RenderLayer.VIEW_OFFSET_Z_LAYERING)
                        .depthTest(RenderLayer.ALWAYS_DEPTH_TEST)
                        .cull(RenderLayer.DISABLE_CULLING)
                        .build(false));
    }
    public int getSkeletonColor() {
        return skeletonColor;
    }

    public void setSkeletonColor(int color) {
        this.skeletonColor = color;
    }

    public NumberSetting getThickness() {
        return thickness;
    }

    public BooleanSetting getThroughWalls() {
        return throughWalls;
    }
}