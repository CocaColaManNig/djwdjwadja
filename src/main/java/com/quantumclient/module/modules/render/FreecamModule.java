package com.quantumclient.module.modules.render;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class FreecamModule extends Module {

    public final NumberSetting speed = new NumberSetting("Speed", 0.1, 5.0, 0.5, 0.1);

    private static OtherClientPlayerEntity fakePlayer;
    private Vec3d oldPos;
    private float oldYaw, oldPitch;

    public FreecamModule() {
        super("Freecam", "You can fly freely around without getting kicked.", Category.RENDER, 0);
        addSettings(speed);
    }
    public static boolean isFakePlayer(Entity entity) {
        if (fakePlayer == null || entity == null) return false;

        return entity.getId() == fakePlayer.getId();
    }

    @Override
    public void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        oldPos = mc.player.getPos();
        oldYaw = mc.player.getYaw();
        oldPitch = mc.player.getPitch();

        fakePlayer = new OtherClientPlayerEntity(mc.world, mc.player.getGameProfile());
        fakePlayer.copyFrom(mc.player);
        fakePlayer.copyPositionAndRotation(mc.player);
        fakePlayer.headYaw = mc.player.headYaw;

        // Ustawiamy ID na unikalne, ujemne, by nie kolidowało z serwerem
        fakePlayer.setId(-6969);

        mc.world.addEntity(fakePlayer);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        mc.player.noClip = true; // Podczas freecama noclip powinien być włączony!
        mc.player.getAbilities().flying = true;

        double s = speed.getValue();
        double vx = 0, vy = 0, vz = 0;

        float yaw = mc.player.getYaw();
        Vec3d forward = Vec3d.fromPolar(0, yaw).multiply(s);
        Vec3d side = Vec3d.fromPolar(0, yaw + 90).multiply(s);

        if (mc.options.forwardKey.isPressed()) { vx += forward.x; vz += forward.z; }
        if (mc.options.backKey.isPressed()) { vx -= forward.x; vz -= forward.z; }
        if (mc.options.leftKey.isPressed()) { vx -= side.x; vz -= side.z; }
        if (mc.options.rightKey.isPressed()) { vx += side.x; vz += side.z; }

        if (mc.options.jumpKey.isPressed()) vy += s;
        if (mc.options.sneakKey.isPressed()) vy -= s;

        mc.player.setVelocity(vx, vy, vz);
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        if (fakePlayer != null) {
            // Usuwamy encję ze świata i oznaczamy do usunięcia
            fakePlayer.setRemoved(Entity.RemovalReason.DISCARDED);
            mc.world.removeEntity(fakePlayer.getId(), Entity.RemovalReason.DISCARDED);
            fakePlayer = null;
        }

        mc.player.noClip = false;
        mc.player.getAbilities().flying = false;
        mc.player.setVelocity(Vec3d.ZERO);

        if (oldPos != null) {
            mc.player.refreshPositionAndAngles(oldPos.x, oldPos.y, oldPos.z, oldYaw, oldPitch);
        }
    }

    public void onRender(MatrixStack matrices) {
        if (fakePlayer == null || oldPos == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();

        matrices.push();

        double x = oldPos.x - cameraPos.x;
        double y = oldPos.y - cameraPos.y;
        double z = oldPos.z - cameraPos.z;

        matrices.translate(x, y + 0.1, z);

        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float r = 0.80f;
        float g = 0.60f;
        float b = 1.00f;

        VertexConsumer fillBuffer = consumers.getBuffer(RenderLayer.getGui());

        float radius = 0.6f;
        for (int i = 0; i < 360; i += 10) {
            float angle1 = (float) Math.toRadians(i);
            float angle2 = (float) Math.toRadians(i + 10);

            fillBuffer.vertex(matrix, 0, 0, 0).color(r, g, b, 0.3f);

            fillBuffer.vertex(matrix, (float)Math.sin(angle1)*radius, 0, (float)Math.cos(angle1)*radius).color(r, g, b, 0.3f);

            fillBuffer.vertex(matrix, (float)Math.sin(angle2)*radius, 0, (float)Math.cos(angle2)*radius).color(r, g, b, 0.3f);
        }

        VertexConsumer lineBuffer = consumers.getBuffer(RenderLayer.getLines());
        for (int i = 0; i < 360; i += 10) {
            float angle = (float) Math.toRadians(i);
            float nextAngle = (float) Math.toRadians(i + 10);

            lineBuffer.vertex(matrix, (float)Math.sin(angle)*radius, 0, (float)Math.cos(angle)*radius)
                    .color(r, g, b, 1.0f).normal(0, 1, 0);
            lineBuffer.vertex(matrix, (float)Math.sin(nextAngle)*radius, 0, (float)Math.cos(nextAngle)*radius)
                    .color(r, g, b, 1.0f).normal(0, 1, 0);
        }

        lineBuffer.vertex(matrix, 0, 0, 0).color(r, g, b, 0.5f).normal(0, 1, 0);
        lineBuffer.vertex(matrix, (float)-x, (float)-y, (float)-z).color(r, g, b, 0.5f).normal(0, 1, 0);

        consumers.draw();
        matrices.pop();
    }
}