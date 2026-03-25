package com.quantumclient.module.modules.render;

import com.quantumclient.module.Module;
import com.quantumclient.event.listeners.RenderListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import org.joml.Matrix4f;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.RenderLayer;
import java.awt.Color;

public class AllESPModule extends Module implements RenderListener {

    private boolean throughWalls = true;
    private float lineWidth = 2.0f;

    private boolean playerEsp = true;
    private boolean monsterEsp = false;
    private boolean animalEsp = false;
    private boolean itemEsp = false;
    private boolean pearlEsp = false;
    private boolean xpOrbsEsp = false;
    private boolean xpBottleEsp = false;

    private int playerColor = 0xFF0000;
    private int monsterColor = 0xFF6600;
    private int animalColor = 0x00FF00;
    private int itemColor = 0x00FFFF;
    private int xpOrbColor = 0xFFFF00;
    private int xpBottleColor = 0x55FF55;
    private int pearlColor = 0xAA55FF;

    public AllESPModule() {
        super("ESP", "See all entities through walls.", Category.RENDER, 0);
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        Vec3d cameraPos = context.camera().getPos();
        float tickDelta = context.tickCounter().getTickDelta(true);

        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();

        VertexConsumer buffer = consumers.getBuffer(throughWalls ? getLinesNoDepth() : RenderLayer.getLines());

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player || !shouldRender(entity)) continue;

            matrices.push();

            double x = MathHelper.lerp(tickDelta, entity.prevX, entity.getX());
            double y = MathHelper.lerp(tickDelta, entity.prevY, entity.getY());
            double z = MathHelper.lerp(tickDelta, entity.prevZ, entity.getZ());

            matrices.translate(x - cameraPos.x, y - cameraPos.y, z - cameraPos.z);

            org.joml.Matrix4f matrix = matrices.peek().getPositionMatrix();

            Box eb = entity.getBoundingBox();
            float w = (float)eb.getLengthX() / 2f + 0.05f;
            float h = (float)eb.getLengthY() + 0.05f;
            float d = (float)eb.getLengthZ() / 2f + 0.05f;

            java.awt.Color c = getEntityColor(entity);
            float r = c.getRed() / 255f;
            float g = c.getGreen() / 255f;
            float b = c.getBlue() / 255f;
            float a = 1.0f;

            drawBoxLines(matrix, buffer, -w, 0, -d, w, h, d, r, g, b, a);

            matrices.pop();
        }

        consumers.draw();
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

    private void drawBoxLines(Matrix4f matrix, VertexConsumer buffer, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
        float width = this.lineWidth;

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

    private boolean shouldRender(Entity entity) {
        if (entity instanceof PlayerEntity) return playerEsp;
        if (entity instanceof Monster) return monsterEsp;
        if (entity instanceof AnimalEntity) return animalEsp;
        if (entity instanceof ItemEntity) return itemEsp;
        if (entity instanceof ExperienceOrbEntity) return xpOrbsEsp;
        if (entity instanceof ExperienceBottleEntity) return xpBottleEsp;
        if (entity instanceof EnderPearlEntity) return pearlEsp;
        return false;
    }

    private Color getEntityColor(Entity entity) {
        if (entity instanceof PlayerEntity) return new Color(playerColor);
        if (entity instanceof Monster) return new Color(monsterColor);
        if (entity instanceof AnimalEntity) return new Color(animalColor);
        if (entity instanceof ItemEntity) return new Color(itemColor);
        if (entity instanceof ExperienceOrbEntity) return new Color(xpOrbColor);
        if (entity instanceof ExperienceBottleEntity) return new Color(xpBottleColor);
        if (entity instanceof EnderPearlEntity) return new Color(pearlColor);
        return Color.WHITE;
    }

    public boolean isPlayerEsp() { return playerEsp; }
    public boolean isMonsterEsp() { return monsterEsp; }
    public boolean isAnimalEsp() { return animalEsp; }
    public boolean isItemEsp() { return itemEsp; }
    public boolean isPearlEsp() { return pearlEsp; }
    public boolean isXpOrbsEsp() {return  xpOrbsEsp; }
    public boolean isXpBottleEsp() { return xpBottleEsp; }
    public boolean isThroughWalls() { return throughWalls; }
    public void setThroughWalls(boolean v) { throughWalls = v; }
    public float getLineWidth() { return lineWidth; }
    public void setLineWidth(float v) { lineWidth = v; }
    public void setPlayerEsp(boolean playerEsp) { this.playerEsp = playerEsp; }
    public void setMonsterEsp(boolean monsterEsp) { this.monsterEsp = monsterEsp; }
    public void setAnimalEsp(boolean animalEsp) { this.animalEsp = animalEsp; }
    public void setItemEsp(boolean itemEsp) { this.itemEsp = itemEsp; }
    public void setPearlEsp(boolean pearlEsp) { this.pearlEsp = pearlEsp; }
    public void setXpOrbsEsp(boolean xpOrbsEsp) {this.xpOrbsEsp = xpOrbsEsp; }
    public void setXpBottleEsp(boolean xpBottleEsp) { this.xpBottleEsp = xpBottleEsp; }

    public int getPlayerColor() { return playerColor; }
    public void setPlayerColor(int c) { playerColor = c; }
    public int getMonsterColor() { return monsterColor; }
    public void setMonsterColor(int c) { monsterColor = c; }
    public int getAnimalColor() { return animalColor; }
    public void setAnimalColor(int c) { animalColor = c; }
    public int getItemColor() { return itemColor; }
    public void setItemColor(int c) { itemColor = c; }
    public int getXpOrbColor() { return xpOrbColor; }
    public void setXpOrbColor(int c) { xpOrbColor = c; }
    public int getXpBottleColor() { return xpBottleColor; }
    public void setXpBottleColor(int c) { xpBottleColor = c; }
    public int getPearlColor() { return pearlColor; }
    public void setPearlColor(int c) { pearlColor = c; }
}