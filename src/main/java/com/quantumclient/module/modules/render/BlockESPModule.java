package com.quantumclient.module.modules.render;

import com.quantumclient.module.Module;
import com.quantumclient.event.listeners.RenderListener;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import org.joml.Matrix4f;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class BlockESPModule extends Module implements RenderListener {

    private final List<Block> selectedBlocks = new ArrayList<>();
    private final List<BlockPos> cachedPositions = new CopyOnWriteArrayList<>();
    private int blockColor = 0x00FFFF;
    private float lineWidth = 1.0f;
    private boolean showPlaced = true;
    private int scanRange = 2;
    private long lastScanTime = 0;

    public BlockESPModule() {
        super("BlockESP", "Shows specified blocks through walls.", Category.RENDER, 0);
        selectedBlocks.add(Blocks.DIAMOND_ORE);
        selectedBlocks.add(Blocks.DEEPSLATE_DIAMOND_ORE);
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (!isEnabled() || selectedBlocks.isEmpty()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        MatrixStack matrices = context.matrixStack();

        if (matrices == null) return;

        if (System.currentTimeMillis() - lastScanTime > 1000) {
            updateCache(mc);
            lastScanTime = System.currentTimeMillis();
        }

        Vec3d cameraPos = context.camera().getPos();
        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = consumers.getBuffer(getLinesNoDepth());

        for (BlockPos pos : cachedPositions) {
            matrices.push();
            matrices.translate(pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z);

            float r = ((blockColor >> 16) & 0xFF) / 255f;
            float g = ((blockColor >> 8) & 0xFF) / 255f;
            float b = (blockColor & 0xFF) / 255f;

            drawBox(matrices.peek().getPositionMatrix(), buffer, r, g, b, 1f);
            matrices.pop();
        }
    }

    private void updateCache(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) return;

        List<BlockPos> found = new ArrayList<>();
        int pX = mc.player.getBlockX() >> 4;
        int pZ = mc.player.getBlockZ() >> 4;
        int r = scanRange;

        int minY = mc.world.getBottomY();
        int maxY = minY + mc.world.getHeight();

        for (int x = pX - r; x <= pX + r; x++) {
            for (int z = pZ - r; z <= pZ + r; z++) {
                WorldChunk chunk = mc.world.getChunk(x, z);
                if (chunk == null) continue;

                for (int y = minY; y < maxY; y++) {
                    for (int cx = 0; cx < 16; cx++) {
                        for (int cz = 0; cz < 16; cz++) {
                            BlockPos worldPos = new BlockPos(chunk.getPos().getStartX() + cx, y, chunk.getPos().getStartZ() + cz);
                            BlockState state = chunk.getBlockState(worldPos);
                            Block block = state.getBlock();

                            if (selectedBlocks.contains(block)) {
                                if (!showPlaced) {
                                    if (isExposed(mc, worldPos)) {
                                        continue;
                                    }
                                }

                                found.add(worldPos);
                            }
                        }
                    }
                }
            }
        }
        cachedPositions.clear();
        cachedPositions.addAll(found);
    }
    private boolean isExposed(MinecraftClient mc, BlockPos pos) {
        for (net.minecraft.util.math.Direction direction : net.minecraft.util.math.Direction.values()) {
            if (mc.world.getBlockState(pos.offset(direction)).isAir()) {
                return true;
            }
        }
        return false;
    }

    public void setLastScanTime(long lastScanTime) {
        this.lastScanTime = lastScanTime;
    }

    private void drawBox(Matrix4f matrix, VertexConsumer buffer, float r, float g, float b, float a) {
        float s = 0.005f;
        float x1 = s, y1 = s, z1 = s;
        float x2 = 1f - s, y2 = 1f - s, z2 = 1f - s;

        if (lineWidth <= 1.05f) {
            drawSingleBox(matrix, buffer, x1, y1, z1, x2, y2, z2, r, g, b, a);
        } else {
            float offset = 0.002f * lineWidth;
            drawSingleBox(matrix, buffer, x1, y1, z1, x2, y2, z2, r, g, b, a);
            drawSingleBox(matrix, buffer, x1 - offset, y1 - offset, z1 - offset, x2 + offset, y2 + offset, z2 + offset, r, g, b, a);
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

    public List<Block> getSelectedBlocks() { return selectedBlocks; }
    public int getScanRange() { return scanRange; }
    public void setScanRange(int range) { this.scanRange = range; }
    public int getBlockColor() { return blockColor; }
    public void setBlockColor(int color) { this.blockColor = color; }
    public boolean isShowPlaced() { return showPlaced; }
    public void setShowPlaced(boolean showPlaced) { this.showPlaced = showPlaced; }
}