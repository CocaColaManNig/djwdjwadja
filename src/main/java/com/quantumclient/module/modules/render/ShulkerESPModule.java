package com.quantumclient.module.modules.render;

import com.quantumclient.module.Module;
import com.quantumclient.event.listeners.RenderListener;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import org.joml.Matrix4f;

public class ShulkerESPModule extends Module implements RenderListener {

    private boolean throughWalls = true;
    private int shulkerColor = 0xFF55FF; // Quantum Purple/Pink

    public ShulkerESPModule() {
        super("ShulkerESP", "Highlight shulker boxes through walls.", Category.RENDER, 0);
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        Vec3d cameraPos = context.camera().getPos();
        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();

        VertexConsumer buffer = consumers.getBuffer(throughWalls ? getLinesNoDepth() : RenderLayer.getLines());

        int renderDistance = 5; // Nieco większy zasięg dla shulkerów
        int pX = mc.player.getBlockX() >> 4;
        int pZ = mc.player.getBlockZ() >> 4;

        for (int x = pX - renderDistance; x <= pX + renderDistance; x++) {
            for (int z = pZ - renderDistance; z <= pZ + renderDistance; z++) {
                net.minecraft.world.chunk.WorldChunk worldChunk = mc.world.getChunk(x, z);

                if (worldChunk != null) {
                    for (BlockEntity blockEntity : worldChunk.getBlockEntities().values()) {
                        if (blockEntity instanceof ShulkerBoxBlockEntity) {
                            BlockPos pos = blockEntity.getPos();
                            matrices.push();

                            matrices.translate(pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z);
                            Matrix4f matrix = matrices.peek().getPositionMatrix();

                            float r = ((shulkerColor >> 16) & 0xFF) / 255f;
                            float g = ((shulkerColor >> 8) & 0xFF) / 255f;
                            float b = (shulkerColor & 0xFF) / 255f;

                            drawShulkerBox(matrix, buffer, r, g, b, 1.0f);

                            matrices.pop();
                        }
                    }
                }
            }
        }
        consumers.draw();
    }

    private void drawShulkerBox(Matrix4f matrix, VertexConsumer buffer, float r, float g, float b, float a) {
        // Shulker jest odrobinę mniejszy niż pełny blok, gdy jest zamknięty (0.005 marginesu)
        float s = 0.005f;
        float x1 = s, y1 = s, z1 = s;
        float x2 = 1 - s, y2 = 1 - s, z2 = 1 - s;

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
        return RenderLayer.of("shulker_lines_no_depth",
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

    public int getShulkerColor() { return shulkerColor; }
    public void setShulkerColor(int color) { this.shulkerColor = color; }
}