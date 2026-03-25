package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.event.listeners.RenderListener;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import org.joml.Matrix4f;

public class BedrockEscapeModule extends Module implements RenderListener {

    private final NumberSetting reach = new NumberSetting("Distance to Bedrock", 48, 8, 96, 1);
    private final BooleanSetting throughWalls = new BooleanSetting("Show Target Through Walls", true);

    private int targetColor = 0xBD8DFA;

    private Vec3d teleportTarget;
    private Box targetBox;
    private boolean canTeleport;

    MinecraftClient mc = MinecraftClient.getInstance();

    public BedrockEscapeModule() {
        super("BedrockEscape", "Teleport through bedrock layers, when you're stuck.", Category.MOVEMENT, 0);
        addSetting(reach);
        addSetting(throughWalls);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        updateTarget();

        if (canTeleport && mc.options.attackKey.isPressed() && mc.options.sneakKey.isPressed()) {
            executeTeleport();
        }
    }

    private void updateTarget() {
        canTeleport = false;
        Vec3d start = mc.player.getEyePos();
        Vec3d direction = mc.player.getRotationVec(1.0f);

        for (double i = 0; i < reach.getValue(); i += 0.5) {
            BlockPos pos = BlockPos.ofFloored(start.add(direction.multiply(i)));

            if (mc.world.getBlockState(pos).isOf(Blocks.BEDROCK)) {
                BlockPos targetPos = pos.down(2);
                if (mc.world.getBlockState(targetPos).isAir() && mc.world.getBlockState(targetPos.up()).isAir()) {
                    teleportTarget = targetPos.toCenterPos().add(0, -0.4, 0);
                    targetBox = new Box(targetPos);
                    canTeleport = true;
                    break;
                }
            }
        }
    }

    private void executeTeleport() {
        if (teleportTarget == null || mc.getNetworkHandler() == null) return;

        mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                teleportTarget.x,
                teleportTarget.y,
                teleportTarget.z,
                false,
                mc.player.horizontalCollision
        ));

        mc.player.setPosition(teleportTarget.x, teleportTarget.y, teleportTarget.z);
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (!isEnabled() || !canTeleport || targetBox == null) return;

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        if (context.camera() == null) return;
        Vec3d cameraPos = context.camera().getPos();

        matrices.push();

        matrices.translate(targetBox.minX - cameraPos.x, targetBox.minY - cameraPos.y, targetBox.minZ - cameraPos.z);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();

        VertexConsumer buffer = consumers.getBuffer(throughWalls.isEnabled() ? getLinesNoDepth() : RenderLayer.getLines());

        float r = ((targetColor >> 16) & 0xFF) / 255f;
        float g = ((targetColor >> 8) & 0xFF) / 255f;
        float b = (targetColor & 0xFF) / 255f;

        drawSingleBox(matrix, buffer, 0, 0, 0, 1, 1, 1, r, g, b, 1.0f);

        consumers.draw();
        matrices.pop();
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
        return RenderLayer.of("bedrock_escape_lines_no_depth",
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

    public int getTargetColor() { return targetColor; }
    public void setTargetColor(int color) { this.targetColor = color; }
}