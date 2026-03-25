package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public class ClickTPModule extends Module {

    private BlockHitResult lastTarget; // Tego brakowało
    private Vec3d targetPos = null;
    private boolean wasPressed = false;

    public ClickTPModule() {
        super("ClickTP", "Legit movement to position", Category.MOVEMENT, 0);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        double reach = 30.0;

        Vec3d eyePos = mc.player.getEyePos();
        Vec3d lookVec = mc.player.getRotationVec(1.0f);
        Vec3d endPos = eyePos.add(lookVec.multiply(reach));

        lastTarget = mc.world.raycast(new RaycastContext(
                eyePos, endPos,
                RaycastContext.ShapeType.OUTLINE,
                RaycastContext.FluidHandling.NONE,
                mc.player
        ));

        boolean pressed = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_2) == GLFW.GLFW_PRESS;

        // Tutaj też używamy lastTarget
        if (pressed && !wasPressed && lastTarget.getType() == HitResult.Type.BLOCK) {
            targetPos = Vec3d.ofCenter(lastTarget.getBlockPos());
        }
        wasPressed = pressed;

        if (targetPos != null) {
            moveToTarget(mc);
        }
    }

    private void moveToTarget(MinecraftClient mc) {
        Vec3d current = mc.player.getPos();
        double distance = current.distanceTo(targetPos);

        if (distance < 0.5) {
            targetPos = null;
            return;
        }

        // kierunek
        Vec3d direction = targetPos.subtract(current).normalize();

        // prędkość jak legit player (trochę boost, ale safe)
        double speed = 0.35;

        // ruch poziomy
        double motionX = direction.x * speed;
        double motionZ = direction.z * speed;

        // zachowanie grawitacji (ważne!)
        double motionY = mc.player.getVelocity().y;

        mc.player.setVelocity(motionX, motionY, motionZ);
    }

    public void onRender(MatrixStack matrices, Vec3d cameraPos) {
        if (lastTarget == null || lastTarget.getType() != HitResult.Type.BLOCK) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        Vec3d hitPos = lastTarget.getPos();

        matrices.push();
        matrices.translate(hitPos.x - cameraPos.x, hitPos.y - cameraPos.y + 0.02, hitPos.z - cameraPos.z);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();

        float r = 0.80f;
        float g = 0.60f;
        float b = 1.00f;
        float radius = 0.5f;

        VertexConsumer fillBuffer = consumers.getBuffer(RenderLayer.getGui());
        for (int i = 0; i < 360; i += 5) {
            float a1 = (float) Math.toRadians(i);
            float a2 = (float) Math.toRadians(i + 5);

            fillBuffer.vertex(matrix, 0, 0, 0).color(r, g, b, 0.3f);
            fillBuffer.vertex(matrix, (float)Math.sin(a1)*radius, 0, (float)Math.cos(a1)*radius).color(r, g, b, 0.3f);
            fillBuffer.vertex(matrix, (float)Math.sin(a2)*radius, 0, (float)Math.cos(a2)*radius).color(r, g, b, 0.3f);
        }

        VertexConsumer lineBuffer = consumers.getBuffer(RenderLayer.getLines());
        for (int i = 0; i < 360; i += 5) {
            float a1 = (float) Math.toRadians(i);
            float a2 = (float) Math.toRadians(i + 5);

            lineBuffer.vertex(matrix, (float)Math.sin(a1)*radius, 0, (float)Math.cos(a1)*radius)
                    .color(r, g, b, 1.0f).normal(0, 1, 0);
            lineBuffer.vertex(matrix, (float)Math.sin(a2)*radius, 0, (float)Math.cos(a2)*radius)
                    .color(r, g, b, 1.0f).normal(0, 1, 0);
        }

        consumers.draw();
        matrices.pop();
    }
}