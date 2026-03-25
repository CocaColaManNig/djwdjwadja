package com.quantumclient.module.modules.misc;

import com.quantumclient.imgui.ImGuiWrapperScreen;
import com.quantumclient.module.Module;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiStyleVar;
import imgui.flag.ImGuiWindowFlags;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;

public class ServerInfoModule extends Module {

    public ServerInfoModule() {
        super("Server Info", "Wyświetla informacje o serwerze.", Category.MISC, 0);
    }

    public void renderImGui() {
        if (!this.isEnabled()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        boolean isMenuOpen = mc.currentScreen instanceof ImGuiWrapperScreen;

        ImGui.pushStyleColor(ImGuiCol.TitleBgActive, 0.80f, 0.60f, 1.00f, 1.00f);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowRounding, 8.0f);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, 10, 10);

        int windowFlags = ImGuiWindowFlags.NoCollapse | ImGuiWindowFlags.AlwaysAutoResize;

        if (!isMenuOpen) {
            windowFlags |= ImGuiWindowFlags.NoTitleBar | ImGuiWindowFlags.NoBackground | ImGuiWindowFlags.NoMove | ImGuiWindowFlags.NoInputs;
        }

        if (ImGui.begin("Server Info", windowFlags)) {
            ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, "SERVER INFO");
            ImGui.separator();

            String ip = mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address : "Singleplayer";
            renderLine("IP:", ip, 0.7f, 0.7f, 0.7f);

            int players = (mc.getNetworkHandler() != null) ? mc.getNetworkHandler().getPlayerList().size() : 0;
            renderLine("Players:", String.valueOf(players), 1.0f, 1.0f, 1.0f);

            if (mc.getNetworkHandler() != null && mc.player != null) {
                PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                int ping = (entry != null) ? entry.getLatency() : 0;
                renderLine("Ping:", ping + "ms", 0.0f, 1.0f, 0.5f);
            }

            float tpsValue = com.quantumclient.util.TickRateManager.getTPS();

            float tpsR = tpsValue < 17.0f ? 1.0f : 0.0f;
            float tpsG = tpsValue > 12.0f ? 1.0f : 0.0f;

            renderLine("TPS:", String.format("%.1f", tpsValue), tpsR, tpsG, 0.0f);
        }
        ImGui.end();
        ImGui.popStyleColor(1);
        ImGui.popStyleVar(2);
    }

    private void renderLine(String label, String value, float r, float g, float b) {
        ImGui.text(label);
        ImGui.sameLine();
        ImGui.textColored(r, g, b, 1.00f, value);
    }
}