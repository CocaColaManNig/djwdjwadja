package com.quantumclient.imgui;

import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiStyleVar;
import imgui.flag.ImGuiWindowFlags;
import net.minecraft.client.MinecraftClient;
import com.quantumclient.module.modules.render.AllESPModule;

public class ESPSettingsScreen {

    private static ESPSettingsScreen instance;
    private boolean isOpen = false;
    private AllESPModule module;
    private ImGuiIntegration imgui;

    private ESPSettingsScreen() {}

    public static ESPSettingsScreen getInstance() {
        if (instance == null) {
            instance = new ESPSettingsScreen();
        }
        return instance;
    }

    public void setImgui(ImGuiIntegration imgui) {
        this.imgui = imgui;
    }

    public void open(AllESPModule module) {
        this.module = module;
        this.isOpen = true;
    }

    public void close() {
        this.isOpen = false;
    }

    public boolean isOpen() {
        return isOpen;
    }

    public void render() {
        if (!isOpen || module == null || imgui == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();

        ImGui.pushStyleVar(ImGuiStyleVar.WindowRounding, 8.0f);
        ImGui.pushStyleVar(ImGuiStyleVar.FrameRounding, 6.0f);
        ImGui.pushStyleVar(ImGuiStyleVar.FramePadding, 6, 4);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, 12, 12);
        ImGui.pushStyleVar(ImGuiStyleVar.ItemSpacing, 8, 10);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowBorderSize, 0.0f);
        ImGui.pushStyleVar(ImGuiStyleVar.GrabRounding, 6.0f);
        ImGui.pushStyleVar(ImGuiStyleVar.GrabMinSize, 10.0f);

        ImGui.pushStyleColor(ImGuiCol.WindowBg, 0.08f, 0.08f, 0.12f, 0.95f);
        ImGui.pushStyleColor(ImGuiCol.Text, 0.90f, 0.90f, 1.00f, 1.00f);
        ImGui.pushStyleColor(ImGuiCol.TextDisabled, 0.60f, 0.60f, 0.70f, 1.00f);
        ImGui.pushStyleColor(ImGuiCol.CheckMark, 0.80f, 0.60f, 1.00f, 1.00f);
        ImGui.pushStyleColor(ImGuiCol.FrameBg, 0.12f, 0.12f, 0.16f, 0.70f);
        ImGui.pushStyleColor(ImGuiCol.FrameBgHovered, 0.18f, 0.16f, 0.22f, 0.80f);
        ImGui.pushStyleColor(ImGuiCol.FrameBgActive, 0.22f, 0.18f, 0.26f, 0.90f);
        ImGui.pushStyleColor(ImGuiCol.SliderGrab, 0.80f, 0.60f, 1.00f, 0.90f);
        ImGui.pushStyleColor(ImGuiCol.SliderGrabActive, 0.90f, 0.70f, 1.00f, 1.00f);
        ImGui.pushStyleColor(ImGuiCol.Separator, 0.25f, 0.20f, 0.30f, 1.00f);
        ImGui.pushStyleColor(ImGuiCol.Border, 0.25f, 0.20f, 0.30f, 1.00f);
        ImGui.pushStyleColor(ImGuiCol.TitleBg, 0.10f, 0.10f, 0.14f, 1.00f);
        ImGui.pushStyleColor(ImGuiCol.TitleBgActive, 0.15f, 0.12f, 0.20f, 1.00f);
        ImGui.pushStyleColor(ImGuiCol.Header, 0.20f, 0.15f, 0.25f, 0.90f);
        ImGui.pushStyleColor(ImGuiCol.HeaderHovered, 0.25f, 0.20f, 0.30f, 1.00f);
        ImGui.pushStyleColor(ImGuiCol.HeaderActive, 0.30f, 0.25f, 0.35f, 1.00f);
        ImGui.pushStyleColor(ImGuiCol.PopupBg, 0.12f, 0.12f, 0.16f, 0.95f);

        float windowWidth = 450;
        float windowHeight = 760;

        float windowX = (mc.getWindow().getScaledWidth() - windowWidth) / 2;
        float windowY = (mc.getWindow().getScaledHeight() - windowHeight) / 2;

        ImGui.setNextWindowPos(windowX, windowY, ImGuiCond.FirstUseEver);
        ImGui.setNextWindowSize(windowWidth, windowHeight, ImGuiCond.Always);

        ImGui.begin("ESP Settings", ImGuiWindowFlags.NoCollapse |
                ImGuiWindowFlags.NoResize |
                ImGuiWindowFlags.NoScrollbar |
                ImGuiWindowFlags.NoTitleBar);

        ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, "ESP Settings");
        ImGui.separator();
        ImGui.spacing();

        ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, "Entity Types");
        ImGui.separator();

        boolean players = module.isPlayerEsp();
        if (imgui.renderCheckbox("Players", players, 40)) {
            module.setPlayerEsp(!players);
        }

        boolean monsters = module.isMonsterEsp();
        if (imgui.renderCheckbox("Monsters", monsters, 41)) {
            module.setMonsterEsp(!monsters);
        }

        boolean animals = module.isAnimalEsp();
        if (imgui.renderCheckbox("Animals", animals, 42)) {
            module.setAnimalEsp(!animals);
        }

        boolean items = module.isItemEsp();
        if (imgui.renderCheckbox("Items", items, 43)) {
            module.setItemEsp(!items);
        }

        boolean xpOrbs = module.isXpOrbsEsp();
        if (imgui.renderCheckbox("XP Orbs", xpOrbs, 44)) {
            module.setXpOrbsEsp(!xpOrbs);
        }

        boolean xpBottles = module.isXpBottleEsp();
        if (imgui.renderCheckbox("XP Bottles", xpBottles, 45)) {
            module.setXpBottleEsp(!xpBottles);
        }

        boolean pearls = module.isPearlEsp();
        if (imgui.renderCheckbox("Ender Pearls", pearls, 46)) {
            module.setPearlEsp(!pearls);
        }

        ImGui.spacing();
        ImGui.spacing();

        ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, "Colors");
        ImGui.separator();

        float[] playerColor = {((module.getPlayerColor() >> 16) & 0xFF) / 255.0f,
                ((module.getPlayerColor() >> 8) & 0xFF) / 255.0f,
                (module.getPlayerColor() & 0xFF) / 255.0f};
        if (ImGui.colorEdit3("Players", playerColor)) {
            int col = ((int)(playerColor[0] * 255) << 16) |
                    ((int)(playerColor[1] * 255) << 8) |
                    ((int)(playerColor[2] * 255));
            System.out.println("Setting player color to: " + Integer.toHexString(col));
            module.setPlayerColor(col);
        }

        float[] monsterColor = {((module.getMonsterColor() >> 16) & 0xFF) / 255.0f,
                ((module.getMonsterColor() >> 8) & 0xFF) / 255.0f,
                (module.getMonsterColor() & 0xFF) / 255.0f};
        if (ImGui.colorEdit3("Monsters", monsterColor)) {
            int col = ((int)(monsterColor[0] * 255) << 16) |
                    ((int)(monsterColor[1] * 255) << 8) |
                    ((int)(monsterColor[2] * 255));
            module.setMonsterColor(col);
        }

        float[] animalColor = {((module.getAnimalColor() >> 16) & 0xFF) / 255.0f,
                ((module.getAnimalColor() >> 8) & 0xFF) / 255.0f,
                (module.getAnimalColor() & 0xFF) / 255.0f};
        if (ImGui.colorEdit3("Animals", animalColor)) {
            int col = ((int)(animalColor[0] * 255) << 16) |
                    ((int)(animalColor[1] * 255) << 8) |
                    ((int)(animalColor[2] * 255));
            module.setAnimalColor(col);
        }

        float[] itemColor = {((module.getItemColor() >> 16) & 0xFF) / 255.0f,
                ((module.getItemColor() >> 8) & 0xFF) / 255.0f,
                (module.getItemColor() & 0xFF) / 255.0f};
        if (ImGui.colorEdit3("Items", itemColor)) {
            int col = ((int)(itemColor[0] * 255) << 16) |
                    ((int)(itemColor[1] * 255) << 8) |
                    ((int)(itemColor[2] * 255));
            module.setItemColor(col);
        }

        float[] xpOrbColor = {((module.getXpOrbColor() >> 16) & 0xFF) / 255.0f,
                ((module.getXpOrbColor() >> 8) & 0xFF) / 255.0f,
                (module.getXpOrbColor() & 0xFF) / 255.0f};
        if (ImGui.colorEdit3("XP Orbs", xpOrbColor)) {
            int col = ((int)(xpOrbColor[0] * 255) << 16) |
                    ((int)(xpOrbColor[1] * 255) << 8) |
                    ((int)(xpOrbColor[2] * 255));
            module.setXpOrbColor(col);
        }

        float[] xpBottleColor = {((module.getXpBottleColor() >> 16) & 0xFF) / 255.0f,
                ((module.getXpBottleColor() >> 8) & 0xFF) / 255.0f,
                (module.getXpBottleColor() & 0xFF) / 255.0f};
        if (ImGui.colorEdit3("XP Bottles", xpBottleColor)) {
            int col = ((int)(xpBottleColor[0] * 255) << 16) |
                    ((int)(xpBottleColor[1] * 255) << 8) |
                    ((int)(xpBottleColor[2] * 255));
            module.setXpBottleColor(col);
        }

        float[] pearlColor = {((module.getPearlColor() >> 16) & 0xFF) / 255.0f,
                ((module.getPearlColor() >> 8) & 0xFF) / 255.0f,
                (module.getPearlColor() & 0xFF) / 255.0f};
        if (ImGui.colorEdit3("Ender Pearls", pearlColor)) {
            int col = ((int)(pearlColor[0] * 255) << 16) |
                    ((int)(pearlColor[1] * 255) << 8) |
                    ((int)(pearlColor[2] * 255));
            module.setPearlColor(col);
        }

        ImGui.spacing();
        ImGui.spacing();

        ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, "Render Options");
        ImGui.separator();

        float[] lineWidth = {module.getLineWidth()};
        ImGui.textColored(0.70f, 0.70f, 0.80f, 1.00f, "Line Width");
        ImGui.setNextItemWidth(400);
        if (ImGui.sliderFloat("##lineWidth", lineWidth, 1.0f, 5.0f, "%.1f")) {
            module.setLineWidth(lineWidth[0]);
        }

        boolean throughWalls = module.isThroughWalls();
        if (imgui.renderCheckbox("Through Walls", throughWalls, 47)) {
            module.setThroughWalls(!throughWalls);
        }

        ImGui.end();

        ImGui.popStyleColor(17);
        ImGui.popStyleVar(8);
    }
}