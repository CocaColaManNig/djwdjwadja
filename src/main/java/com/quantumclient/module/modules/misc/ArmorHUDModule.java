package com.quantumclient.module.modules.misc;

import com.quantumclient.imgui.ImGuiWrapperScreen;
import com.quantumclient.module.Module;
import imgui.ImGui;
import imgui.flag.ImGuiStyleVar;
import imgui.flag.ImGuiWindowFlags;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import java.util.ArrayList;
import java.util.List;

public class ArmorHUDModule extends Module {

    private final List<IconPos> iconsToDraw = new ArrayList<>();
    private float winX, winY, scrollY;

    public ArmorHUDModule() {
        super("ArmorHUD", "Shows your armor and its durability on screen.", Category.MISC, 0);
    }

    public void renderImGui() {
        if (!this.isEnabled()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        boolean isMenuOpen = mc.currentScreen instanceof ImGuiWrapperScreen;
        iconsToDraw.clear();

        int windowFlags = ImGuiWindowFlags.NoCollapse | ImGuiWindowFlags.NoTitleBar |
                ImGuiWindowFlags.AlwaysAutoResize;

        if (!isMenuOpen) {
            windowFlags |= ImGuiWindowFlags.NoBackground | ImGuiWindowFlags.NoMove | ImGuiWindowFlags.NoInputs;
        }

        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, 8, 8);
        if (ImGui.begin("ArmorHUD", windowFlags)) {
            winX = ImGui.getWindowPosX();
            winY = ImGui.getWindowPosY();
            scrollY = ImGui.getScrollY();

            if (isMenuOpen) {
                ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, "ARMOR");
                ImGui.separator();
            }

            DefaultedList<ItemStack> armor = mc.player.getInventory().armor;
            for (int i = 3; i >= 0; i--) {
                renderItemRow(armor.get(i));
            }

            ItemStack offhand = mc.player.getOffHandStack();
            if (!offhand.isEmpty()) {
                ImGui.spacing();
                renderItemRow(offhand);
            }
        }
        ImGui.end();
        ImGui.popStyleVar();
    }

    private void renderItemRow(ItemStack stack) {
        if (stack.isEmpty()) return;

        float curX = ImGui.getCursorPosX();
        float curY = ImGui.getCursorPosY();

        float drawX = winX + curX;
        float drawY = winY + curY - scrollY;
        iconsToDraw.add(new IconPos(stack.copy(), drawX, drawY));

        ImGui.dummy(22, 22);
        ImGui.sameLine();

        ImGui.setCursorPosX(ImGui.getCursorPosX() + 5);
        ImGui.setCursorPosY(ImGui.getCursorPosY() + 4);

        float oldScale = ImGui.getFont().getScale();
        ImGui.getFont().setScale(1.2f);

        ImGui.pushID(stack.getItem().getTranslationKey() + curY);

        if (stack.isDamageable()) {
            int pc = (int) (((stack.getMaxDamage() - stack.getDamage()) * 100.0f) / stack.getMaxDamage());
            if (pc < 25) ImGui.textColored(1.0f, 0.3f, 0.3f, 1.0f, pc + "%");
            else if (pc < 50) ImGui.textColored(1.0f, 1.0f, 0.3f, 1.0f, pc + "%");
            else ImGui.text(pc + "%");
        } else {
            ImGui.text("100%");
        }

        ImGui.popID();
        ImGui.getFont().setScale(oldScale);
        ImGui.setCursorPosY(curY + 26);
    }

    public void onRender2D(DrawContext context, float tickDelta) {
        if (!this.isEnabled() || iconsToDraw.isEmpty()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        float guiScale = (float) mc.getWindow().getScaleFactor();

        for (IconPos icon : iconsToDraw) {
            int realX = (int) (icon.x / guiScale);
            int realY = (int) (icon.y / guiScale);

            context.drawItem(icon.stack, realX, realY);
            context.drawStackOverlay(mc.textRenderer, icon.stack, realX, realY);
        }
    }

    private static class IconPos {
        ItemStack stack;
        float x, y;
        IconPos(ItemStack s, float x, float y) { this.stack = s; this.x = x; this.y = y; }
    }
}