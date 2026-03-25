package com.quantumclient.module.modules.render;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BreadcrumbsModule extends Module {

    public final NumberSetting maxSteps = new NumberSetting("Steps", 5, 100, 30, 1);
    public final NumberSetting circleRadius2 = new NumberSetting("Size", 0.1, 0.5, 0.2, 0.05);
    public final BooleanSetting showMine = new BooleanSetting("Show Mine", true);
    public final BooleanSetting showEnemies = new BooleanSetting("Show Enemies", true);

    private final Map<Integer, List<Vec3d>> trails = new HashMap<>();

    public BreadcrumbsModule() {
        super("Breadcrumbs", "Leaves a path of footsteps behind you/enemy.", Category.RENDER, 0);
        addSetting(maxSteps);
        addSetting(circleRadius2);
        addSetting(showMine);
        addSetting(showEnemies);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        for (PlayerEntity player : mc.world.getPlayers()) {
            boolean isMe = (player == mc.player);

            if (isMe && !showMine.isEnabled()) {
                trails.remove(player.getId());
                continue;
            }
            if (!isMe && !showEnemies.isEnabled()) {
                trails.remove(player.getId());
                continue;
            }

            int id = player.getId();
            Vec3d currentPos = player.getPos();
            List<Vec3d> trail = trails.computeIfAbsent(id, k -> new ArrayList<>());

            if (trail.isEmpty() || currentPos.distanceTo(trail.get(trail.size() - 1)) > 0.4) {
                trail.add(currentPos);
            }

            while (trail.size() > maxSteps.getValue()) {
                trail.remove(0);
            }
        }

        trails.keySet().removeIf(id -> mc.world.getEntityById(id) == null);
    }

    @Override
    public void onEnable() {
        trails.clear();
        super.onEnable();
    }

    public void onRender(MatrixStack matrices, Vec3d cameraPos) {
        if (!isEnabled() || trails.isEmpty()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();

        float r = 0.80f; // Quantum Purple
        float g = 0.40f;
        float b = 1.00f;
        float circleRadius = (float) circleRadius2.getValue();

        for (List<Vec3d> trail : trails.values()) {
            for (int step = 0; step < trail.size(); step++) {
                Vec3d pos = trail.get(step);
                float alpha = (float) (step + 1) / trail.size();

                matrices.push();
                matrices.translate(pos.x - cameraPos.x, pos.y - cameraPos.y + 0.01, pos.z - cameraPos.z);
                Matrix4f matrix = matrices.peek().getPositionMatrix();

                VertexConsumer fillBuffer = consumers.getBuffer(RenderLayer.getGui());
                drawCircle(matrix, fillBuffer, circleRadius, r, g, b, 0.2f * alpha, true);

                VertexConsumer lineBuffer = consumers.getBuffer(RenderLayer.getLines());
                drawCircle(matrix, lineBuffer, circleRadius, r, g, b, alpha, false);

                matrices.pop();
            }
        }
        consumers.draw();
    }

    private void drawCircle(Matrix4f matrix, VertexConsumer buffer, float radius, float r, float g, float b, float a, boolean fill) {
        for (int i = 0; i < 360; i += 30) {
            float a1 = (float) Math.toRadians(i);
            float a2 = (float) Math.toRadians(i + 30);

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