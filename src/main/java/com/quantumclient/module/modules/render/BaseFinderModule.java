package com.quantumclient.module.modules.render;

import com.quantumclient.module.Module;
import com.quantumclient.event.listeners.RenderListener;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import org.joml.Matrix4f;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class BaseFinderModule extends Module implements RenderListener {

    private final List<BlockPos> baseLocations = new CopyOnWriteArrayList<>();

    private final List<Block> targetBlocks = Arrays.asList(
            Blocks.DISPENSER, Blocks.NOTE_BLOCK, Blocks.STICKY_PISTON, Blocks.PISTON,
            Blocks.CHEST, Blocks.FURNACE, Blocks.ENCHANTING_TABLE, Blocks.BREWING_STAND,
            Blocks.CAULDRON, Blocks.ENDER_CHEST, Blocks.BEACON, Blocks.HOPPER, Blocks.DROPPER,
            Blocks.TRAPPED_CHEST, Blocks.WHITE_SHULKER_BOX, Blocks.ORANGE_SHULKER_BOX,
            Blocks.MAGENTA_SHULKER_BOX, Blocks.LIGHT_BLUE_SHULKER_BOX, Blocks.YELLOW_SHULKER_BOX,
            Blocks.LIME_SHULKER_BOX, Blocks.PINK_SHULKER_BOX, Blocks.GRAY_SHULKER_BOX,
            Blocks.LIGHT_GRAY_SHULKER_BOX, Blocks.CYAN_SHULKER_BOX, Blocks.PURPLE_SHULKER_BOX,
            Blocks.BLUE_SHULKER_BOX, Blocks.BROWN_SHULKER_BOX, Blocks.GREEN_SHULKER_BOX,
            Blocks.RED_SHULKER_BOX, Blocks.BLACK_SHULKER_BOX, Blocks.BARREL, Blocks.SMOKER,
            Blocks.BLAST_FURNACE, Blocks.LECTERN, Blocks.STONECUTTER, Blocks.CRAFTER,
            Blocks.ANVIL, Blocks.CHIPPED_ANVIL, Blocks.DAMAGED_ANVIL
    );

    private int scanRange = 5;
    private long lastScanTime = 0;

    public BaseFinderModule() {
        super("BaseFinder", "Finds every block, that can be a base block.", Category.RENDER, 0);
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        if (System.currentTimeMillis() - lastScanTime > 5000) {
            updateCache(mc);
            lastScanTime = System.currentTimeMillis();
        }

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        Vec3d cameraPos = context.camera().getPos();
        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = consumers.getBuffer(getLinesNoDepth());

        for (BlockPos pos : baseLocations) {
            matrices.push();
            matrices.translate(pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z);

            drawBox(matrices.peek().getPositionMatrix(), buffer, 1.0f, 0.5f, 0.0f, 1.0f);

            matrices.pop();
        }
        consumers.draw();
    }

    private void updateCache(MinecraftClient mc) {
        List<BlockPos> found = new ArrayList<>();
        int pX = mc.player.getBlockX() >> 4;
        int pZ = mc.player.getBlockZ() >> 4;
        int minY = mc.world.getBottomY();
        int maxY = minY + mc.world.getHeight();

        for (int x = pX - scanRange; x <= pX + scanRange; x++) {
            for (int z = pZ - scanRange; z <= pZ + scanRange; z++) {
                var chunk = mc.world.getChunk(x, z);
                if (chunk == null) continue;

                for (int y = minY; y < maxY; y++) {
                    for (int cx = 0; cx < 16; cx++) {
                        for (int cz = 0; cz < 16; cz++) {
                            BlockPos worldPos = new BlockPos(chunk.getPos().getStartX() + cx, y, chunk.getPos().getStartZ() + cz);
                            Block block = chunk.getBlockState(worldPos).getBlock();

                            if (targetBlocks.contains(block)) {
                                if (hasPlayerContext(mc, worldPos)) {
                                    found.add(worldPos);
                                }
                            }
                        }
                    }
                }
            }
        }

        List<BlockPos> finalBases = new ArrayList<>();
        for (BlockPos pos : found) {
            int countNearby = 0;
            for (BlockPos other : found) {
                if (pos.isWithinDistance(other, 12)) countNearby++;
            }
            if (countNearby >= 2) {
                finalBases.add(pos);
            }
        }

        baseLocations.clear();
        baseLocations.addAll(finalBases);
    }

    private boolean hasPlayerContext(MinecraftClient mc, BlockPos pos) {
        boolean nearDungeonBlock = false;
        boolean nearPlayerBlock = false;

        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;

                    Block neighbor = mc.world.getBlockState(pos.add(x, y, z)).getBlock();

                    if (neighbor == Blocks.COBBLESTONE || neighbor == Blocks.MOSSY_COBBLESTONE) {
                        nearDungeonBlock = true;
                    }

                    if (neighbor == Blocks.SPRUCE_PLANKS || neighbor == Blocks.BIRCH_PLANKS ||
                            neighbor == Blocks.JUNGLE_PLANKS || neighbor == Blocks.ACACIA_PLANKS ||
                            neighbor == Blocks.DARK_OAK_PLANKS || neighbor == Blocks.GLASS ||
                            neighbor == Blocks.TORCH || neighbor == Blocks.WALL_TORCH ||
                            neighbor == Blocks.WHITE_WOOL || neighbor == Blocks.CRAFTING_TABLE ||
                            neighbor == Blocks.IRON_BLOCK || neighbor == Blocks.OBSIDIAN) {
                        nearPlayerBlock = true;
                    }
                }
            }
        }

        return nearPlayerBlock && !nearDungeonBlock;
    }

    private void drawBox(Matrix4f matrix, VertexConsumer buffer, float r, float g, float b, float a) {
        float x1 = 0, y1 = 0, z1 = 0;
        float x2 = 1, y2 = 1, z2 = 1;

        addVertex(matrix, buffer, x1, y1, z1, r, g, b, a);
        addVertex(matrix, buffer, x2, y1, z1, r, g, b, a);
        addVertex(matrix, buffer, x2, y1, z1, r, g, b, a);
        addVertex(matrix, buffer, x2, y1, z2, r, g, b, a);
        addVertex(matrix, buffer, x2, y1, z2, r, g, b, a);
        addVertex(matrix, buffer, x1, y1, z2, r, g, b, a);
        addVertex(matrix, buffer, x1, y1, z2, r, g, b, a);
        addVertex(matrix, buffer, x1, y1, z1, r, g, b, a);

        addVertex(matrix, buffer, x1, y2, z1, r, g, b, a);
        addVertex(matrix, buffer, x2, y2, z1, r, g, b, a);
        addVertex(matrix, buffer, x2, y2, z1, r, g, b, a);
        addVertex(matrix, buffer, x2, y2, z2, r, g, b, a);
        addVertex(matrix, buffer, x2, y2, z2, r, g, b, a);
        addVertex(matrix, buffer, x1, y2, z2, r, g, b, a);
        addVertex(matrix, buffer, x1, y2, z2, r, g, b, a);
        addVertex(matrix, buffer, x1, y2, z1, r, g, b, a);

        addVertex(matrix, buffer, x1, y1, z1, r, g, b, a);
        addVertex(matrix, buffer, x1, y2, z1, r, g, b, a);
        addVertex(matrix, buffer, x2, y1, z1, r, g, b, a);
        addVertex(matrix, buffer, x2, y2, z1, r, g, b, a);
        addVertex(matrix, buffer, x2, y1, z2, r, g, b, a);
        addVertex(matrix, buffer, x2, y2, z2, r, g, b, a);
        addVertex(matrix, buffer, x1, y1, z2, r, g, b, a);
        addVertex(matrix, buffer, x1, y2, z2, r, g, b, a);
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

    // --- Gettery i Settery ---
    public int getScanRange() { return scanRange; }
    public void setScanRange(int range) { this.scanRange = range; }
    public void setLastScanTime(long time) { this.lastScanTime = time; }
}