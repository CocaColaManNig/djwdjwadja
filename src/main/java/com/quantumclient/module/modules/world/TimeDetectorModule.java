package com.quantumclient.module.modules.world;

import com.quantumclient.imgui.ImGuiWrapperScreen;
import com.quantumclient.module.Module;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiStyleVar;
import imgui.flag.ImGuiWindowFlags;
import net.minecraft.client.MinecraftClient;

public class TimeDetectorModule extends Module {

    public TimeDetectorModule() {
        super("TimeDetector", "Displays world time in a movable window.", Category.WORLD, 0);
    }

    public void renderImGui() {
        if (!this.isEnabled()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;

        boolean isMenuOpen = mc.currentScreen instanceof ImGuiWrapperScreen;

        long worldTime = mc.world.getTimeOfDay() % 24000;
        int hours = (int) ((worldTime / 1000 + 6) % 24);
        int minutes = (int) ((worldTime % 1000) * 60 / 1000);

        String phase = "Day";
        float[] phaseColor = {1.00f, 0.80f, 0.20f, 1.00f};

        if (worldTime >= 13000 && worldTime < 23000) {
            phase = "Night";
            phaseColor = new float[]{0.40f, 0.40f, 0.90f, 1.00f};
        } else if (worldTime >= 12000 && worldTime < 13000) {
            phase = "Sunset";
            phaseColor = new float[]{1.00f, 0.40f, 0.20f, 1.00f};
        } else if (worldTime >= 23000 || worldTime < 1000) {
            phase = "Sunrise";
            phaseColor = new float[]{1.00f, 0.70f, 0.30f, 1.00f};
        }

        ImGui.pushStyleVar(ImGuiStyleVar.WindowRounding, 8.0f);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, 10, 10);

        int windowFlags = ImGuiWindowFlags.NoCollapse | ImGuiWindowFlags.AlwaysAutoResize;
        if (!isMenuOpen) {
            windowFlags |= ImGuiWindowFlags.NoTitleBar | ImGuiWindowFlags.NoBackground | ImGuiWindowFlags.NoMove | ImGuiWindowFlags.NoInputs;
        }

        if (ImGui.begin("Time Detector", windowFlags)) {

            ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, "TIME DETECTOR");
            ImGui.separator();
            ImGui.spacing();

            ImGui.text("Time:");
            ImGui.sameLine();
            ImGui.textColored(1.0f, 1.0f, 1.0f, 1.0f, String.format("%02d:%02d", hours, minutes));

            ImGui.text("Phase:");
            ImGui.sameLine();
            ImGui.textColored(phaseColor[0], phaseColor[1], phaseColor[2], phaseColor[3], phase);

            ImGui.spacing();

            float dayProgress = (float) worldTime / 24000.0f;
            ImGui.pushStyleColor(ImGuiCol.PlotHistogram, 0.80f, 0.60f, 1.00f, 1.00f); // Fiolet Quantum
            ImGui.pushStyleColor(ImGuiCol.FrameBg, 0.15f, 0.15f, 0.20f, 0.60f);       // Tło paska
            ImGui.progressBar(dayProgress, -1, 6, "");
            ImGui.popStyleColor(2);

            long timeUntilNext = (worldTime < 13000) ? (13000 - worldTime) : (24000 - worldTime);
            if (worldTime >= 23000) timeUntilNext = (24000 - worldTime) + 13000; // poprawka dla późnej nocy

            int nextSecs = (int) (timeUntilNext / 20);
            ImGui.pushStyleColor(ImGuiCol.Text, 0.6f, 0.6f, 0.6f, 1.0f);
            ImGui.text(String.format("Next phase in %ds", nextSecs));
            ImGui.popStyleColor();

            ImGui.end();
        }
        ImGui.popStyleVar(2);
    }
}