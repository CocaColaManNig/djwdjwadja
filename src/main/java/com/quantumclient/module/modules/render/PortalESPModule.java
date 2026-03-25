package com.quantumclient.module.modules.render;

import com.quantumclient.module.Module;
import com.quantumclient.event.listeners.RenderListener;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PortalESPModule extends Module implements RenderListener {

    private final List<BoxContainer> portalGroups = new ArrayList<>();
    private int timer = 0;
    private final int range = 64;

    private Color netherColor = new Color(0.80f, 0.60f, 1.00f);
    private Color endColor = new Color(0.20f, 0.80f, 0.60f);

    public PortalESPModule() {
        super("PortalESP", "Groups portal blocks into one box.", Category.RENDER, 0);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        timer++;
        if (timer >= 20) {
            timer = 0;
            findPortals(mc);
        }
    }

    private void findPortals(MinecraftClient mc) {
        List<BoxContainer> newGroups = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        BlockPos playerPos = mc.player.getBlockPos();

        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    BlockPos pos = playerPos.add(x, y, z);

                    if (visited.contains(pos)) continue;

                    var state = mc.world.getBlockState(pos);
                    if (state.isOf(Blocks.NETHER_PORTAL) || state.isOf(Blocks.END_PORTAL)) {
                        Color col = state.isOf(Blocks.NETHER_PORTAL) ? netherColor : endColor;

                        List<BlockPos> connected = new ArrayList<>();
                        floodFill(mc, pos, state.getBlock(), visited, connected);

                        if (!connected.isEmpty()) {
                            newGroups.add(new BoxContainer(createBoundingBox(connected), col));
                        }
                    }
                }
            }
        }

        synchronized (portalGroups) {
            portalGroups.clear();
            portalGroups.addAll(newGroups);
        }
    }

    private void floodFill(MinecraftClient mc, BlockPos start, Object blockType, Set<BlockPos> visited, List<BlockPos> result) {
        List<BlockPos> queue = new ArrayList<>();
        queue.add(start);
        visited.add(start);

        int i = 0;
        while (i < queue.size()) {
            BlockPos pos = queue.get(i++);
            result.add(pos);

            for (BlockPos neighbor : new BlockPos[]{pos.up(), pos.down(), pos.north(), pos.south(), pos.east(), pos.west()}) {
                if (!visited.contains(neighbor) && mc.world.getBlockState(neighbor).isOf((net.minecraft.block.Block) blockType)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
    }

    private Box createBoundingBox(List<BlockPos> blocks) {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos p : blocks) {
            minX = Math.min(minX, p.getX()); minY = Math.min(minY, p.getY()); minZ = Math.min(minZ, p.getZ());
            maxX = Math.max(maxX, p.getX()); maxY = Math.max(maxY, p.getY()); maxZ = Math.max(maxZ, p.getZ());
        }
        return new Box(minX, minY, minZ, maxX + 1, maxY + 1, maxZ + 1);
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (!isEnabled()) return;
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        Vec3d cameraPos = context.camera().getPos();
        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = consumers.getBuffer(getLinesNoDepth());

        synchronized (portalGroups) {
            for (BoxContainer box : portalGroups) {
                matrices.push();
                Box b = box.box;
                float r = box.color.getRed()/255f;
                float g = box.color.getGreen()/255f;
                float bCol = box.color.getBlue()/255f;

                drawBoxLines(matrices, buffer, b, cameraPos, r, g, bCol, 1.0f);
                matrices.pop();
            }
        }
        consumers.draw();
    }

    private void drawBoxLines(MatrixStack matrices, VertexConsumer buffer, Box b, Vec3d cam, float r, float g, float bl, float a) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        float x1 = (float)(b.minX - cam.x), y1 = (float)(b.minY - cam.y), z1 = (float)(b.minZ - cam.z);
        float x2 = (float)(b.maxX - cam.x), y2 = (float)(b.maxY - cam.y), z2 = (float)(b.maxZ - cam.z);

        buffer.vertex(m, x1, y1, z1).color(r, g, bl, a).normal(0,1,0); buffer.vertex(m, x2, y1, z1).color(r, g, bl, a).normal(0,1,0);
        buffer.vertex(m, x2, y1, z1).color(r, g, bl, a).normal(0,1,0); buffer.vertex(m, x2, y1, z2).color(r, g, bl, a).normal(0,1,0);
        buffer.vertex(m, x2, y1, z2).color(r, g, bl, a).normal(0,1,0); buffer.vertex(m, x1, y1, z2).color(r, g, bl, a).normal(0,1,0);
        buffer.vertex(m, x1, y1, z2).color(r, g, bl, a).normal(0,1,0); buffer.vertex(m, x1, y1, z1).color(r, g, bl, a).normal(0,1,0);

        buffer.vertex(m, x1, y2, z1).color(r, g, bl, a).normal(0,1,0); buffer.vertex(m, x2, y2, z1).color(r, g, bl, a).normal(0,1,0);
        buffer.vertex(m, x2, y2, z1).color(r, g, bl, a).normal(0,1,0); buffer.vertex(m, x2, y2, z2).color(r, g, bl, a).normal(0,1,0);
        buffer.vertex(m, x2, y2, z2).color(r, g, bl, a).normal(0,1,0); buffer.vertex(m, x1, y2, z2).color(r, g, bl, a).normal(0,1,0);
        buffer.vertex(m, x1, y2, z2).color(r, g, bl, a).normal(0,1,0); buffer.vertex(m, x1, y2, z1).color(r, g, bl, a).normal(0,1,0);

        buffer.vertex(m, x1, y1, z1).color(r, g, bl, a).normal(0,1,0); buffer.vertex(m, x1, y2, z1).color(r, g, bl, a).normal(0,1,0);
        buffer.vertex(m, x2, y1, z1).color(r, g, bl, a).normal(0,1,0); buffer.vertex(m, x2, y2, z1).color(r, g, bl, a).normal(0,1,0);
        buffer.vertex(m, x2, y1, z2).color(r, g, bl, a).normal(0,1,0); buffer.vertex(m, x2, y2, z2).color(r, g, bl, a).normal(0,1,0);
        buffer.vertex(m, x1, y1, z2).color(r, g, bl, a).normal(0,1,0); buffer.vertex(m, x1, y2, z2).color(r, g, bl, a).normal(0,1,0);
    }

    private record BoxContainer(Box box, Color color) {}

    private RenderLayer getLinesNoDepth() {
        return RenderLayer.of("lines_no_depth", VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.LINES, 1536,
                RenderLayer.MultiPhaseParameters.builder().program(RenderLayer.LINES_PROGRAM)
                        .transparency(RenderLayer.TRANSLUCENT_TRANSPARENCY).layering(RenderLayer.VIEW_OFFSET_Z_LAYERING)
                        .depthTest(RenderLayer.ALWAYS_DEPTH_TEST).cull(RenderLayer.DISABLE_CULLING).build(false));
    }
    public int getNetherPortalColor() {
        return netherColor.getRGB();
    }

    public int getEndPortalColor() {
        return endColor.getRGB();
    }
    public void setNetherColor(int rgb) {
        this.netherColor = new Color(rgb);
    }
    public void setEndColor(int rgb) {
        this.endColor = new Color(rgb);
    }
}