package com.quantumclient.module.modules.misc;

import com.quantumclient.core.Client;
import com.quantumclient.imgui.ImGuiWrapperScreen;
import com.quantumclient.module.Module;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiStyleVar;
import imgui.flag.ImGuiWindowFlags;
import net.minecraft.client.MinecraftClient;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EnabledModulesModule extends Module {

    public EnabledModulesModule() {
        super("Active Modules", "Shows the list of active modules with a rainbow effect.", Category.MISC, 0);
    }

    public void renderImGui() {
        if (!this.isEnabled()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        boolean isMenuOpen = mc.currentScreen instanceof ImGuiWrapperScreen;

        ImGui.pushStyleColor(ImGuiCol.TitleBgActive, 0.80f, 0.60f, 1.00f, 1.00f);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowRounding, 8.0f);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, 12, 12);

        int windowFlags = ImGuiWindowFlags.NoCollapse | ImGuiWindowFlags.AlwaysAutoResize;

        if (!isMenuOpen) {
            windowFlags |= ImGuiWindowFlags.NoTitleBar | ImGuiWindowFlags.NoMove | ImGuiWindowFlags.NoInputs;
            ImGui.pushStyleColor(ImGuiCol.WindowBg, 0.0f, 0.0f, 0.0f, 0.35f);
        }

        if (ImGui.begin("Active Modules", windowFlags)) {
            ImGui.textColored(0.85f, 0.85f, 0.85f, 1.00f, "ENABLED MODULES");
            ImGui.separator();
            ImGui.spacing();

            Map<Category, List<Module>> groupedModules = Client.getInstance().getModuleManager().getModules().stream()
                    .filter(Module::isEnabled)
                    .filter(m -> !m.getName().equals("Active Modules"))
                    .collect(Collectors.groupingBy(Module::getCategory));

            if (groupedModules.isEmpty()) {
                ImGui.textColored(0.5f, 0.5f, 0.5f, 1.0f, "Waiting for modules...");
            } else {
                long ms = System.currentTimeMillis();

                for (Category category : Category.values()) {
                    if (!groupedModules.containsKey(category)) continue;

                    ImGui.textColored(0.6f, 0.6f, 0.6f, 1.0f, category.name());

                    for (int i = 0; i < groupedModules.get(category).size(); i++) {
                        Module m = groupedModules.get(category).get(i);
                        ImGui.setCursorPosX(ImGui.getCursorPosX() + 12);

                        float speed = 3000.0f;
                        float indexOffset = i * 0.15f;
                        float hue = ((ms % (int)speed) / speed) + indexOffset;
                        if (hue > 1.0f) hue -= 1.0f;

                        int rainbowColor = java.awt.Color.HSBtoRGB(hue, 0.6f, 1.0f);
                        float r = ((rainbowColor >> 16) & 0xFF) / 255f;
                        float g = ((rainbowColor >> 8) & 0xFF) / 255f;
                        float b = (rainbowColor & 0xFF) / 255f;

                        ImGui.textColored(r, g, b, 1.0f, "> " + m.getName());
                    }
                    ImGui.spacing();
                }
            }
        }
        ImGui.end();

        if (!isMenuOpen) ImGui.popStyleColor();
        ImGui.popStyleVar(2);
        ImGui.popStyleColor(1);
    }
}