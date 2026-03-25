package com.quantumclient.module.modules.misc;

import com.quantumclient.imgui.ImGuiWrapperScreen;
import com.quantumclient.module.Module;
import com.quantumclient.module.modules.render.FreecamModule;
import com.quantumclient.settings.NumberSetting;
import imgui.ImGui;
import imgui.ImVec2;
import imgui.flag.ImGuiStyleVar;
import imgui.flag.ImGuiWindowFlags;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RadarModule extends Module {

    public final NumberSetting scale = new NumberSetting("Scale", 0.1, 2.0, 0.5, 0.05);
    public final NumberSetting radarSize = new NumberSetting("Size", 100, 300, 150, 10);

    private final Map<UUID, Vec3d> ghostPlayers = new HashMap<>();

    public RadarModule() {
        super("Radar", "2D Radar with Ghost Players support.", Category.MISC, 0);
        addSettings(scale, radarSize);
    }

    public void renderImGui() {
        if (!this.isEnabled()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        boolean isMenuOpen = mc.currentScreen instanceof ImGuiWrapperScreen;

        int windowFlags = ImGuiWindowFlags.NoCollapse | ImGuiWindowFlags.NoTitleBar |
                ImGuiWindowFlags.NoScrollbar | ImGuiWindowFlags.NoResize |
                ImGuiWindowFlags.NoBackground;

        if (!isMenuOpen) {
            windowFlags |= ImGuiWindowFlags.NoMove | ImGuiWindowFlags.NoInputs;
        }

        float size = (float) radarSize.getValue();
        float radius = size / 2f;
        ImGui.setNextWindowSize(size, size);

        ImGui.pushStyleVar(ImGuiStyleVar.WindowRounding, 0f);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, 0, 0);

        if (ImGui.begin("Radar", windowFlags)) {
            float winX = ImGui.getWindowPosX();
            float winY = ImGui.getWindowPosY();
            ImVec2 center = new ImVec2(winX + radius, winY + radius);

            if (isMenuOpen) {
                ImGui.getWindowDrawList().addCircleFilled(center.x, center.y, radius, ImGui.getColorU32(0.07f, 0.07f, 0.07f, 0.7f));
            }

            ImGui.getWindowDrawList().addCircle(center.x, center.y, radius, ImGui.getColorU32(0.8f, 0.6f, 1.0f, 1.0f), 64, 2.0f);

            int crossColor = ImGui.getColorU32(1f, 1f, 1f, 0.15f);
            ImGui.getWindowDrawList().addLine(center.x - radius, center.y, center.x + radius, center.y, crossColor);
            ImGui.getWindowDrawList().addLine(center.x, center.y - radius, center.x, center.y + radius, crossColor);

            float angle = (float) Math.toRadians(-mc.player.getYaw());
            float sin = MathHelper.sin(angle);
            float cos = MathHelper.cos(angle);

            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player == mc.player || FreecamModule.isFakePlayer(player)) continue;
                if (player.isInvisible()) continue;

                ghostPlayers.put(player.getUuid(), player.getPos());
            }

            ghostPlayers.entrySet().removeIf(entry -> {
                UUID uuid = entry.getKey();
                Vec3d pos = entry.getValue();

                PlayerEntity actualPlayer = mc.world.getPlayerByUuid(uuid);
                boolean isOnline = actualPlayer != null;

                double diffX = pos.x - mc.player.getX();
                double diffZ = pos.z - mc.player.getZ();

                double rotatedX = diffX * cos - diffZ * sin;
                double rotatedZ = diffX * sin + diffZ * cos;

                double finalX = rotatedX * scale.getValue();
                double finalZ = rotatedZ * scale.getValue();

                double distToPlayer = Math.sqrt(diffX * diffX + diffZ * diffZ);

                if (distToPlayer > 200) return true;

                double drawDist = Math.sqrt(finalX * finalX + finalZ * finalZ);
                float maxDist = radius - 4f;
                if (drawDist > maxDist) {
                    double ratio = maxDist / drawDist;
                    finalX *= ratio;
                    finalZ *= ratio;
                }

                int dotColor = isOnline ?
                        ImGui.getColorU32(1.0f, 0.3f, 0.3f, 1.0f) :
                        ImGui.getColorU32(0.5f, 0.5f, 0.5f, 0.6f);

                ImGui.getWindowDrawList().addCircleFilled(
                        (float)(center.x + finalX),
                        (float)(center.y - finalZ),
                        isOnline ? 3.0f : 2.5f,
                        dotColor
                );

                return false;
            });

            ImGui.getWindowDrawList().addCircleFilled(center.x, center.y, 3.5f, ImGui.getColorU32(1f, 1f, 1f, 1f));
        }
        ImGui.end();
        ImGui.popStyleVar(2);
    }

    @Override
    public void onDisable() {
        ghostPlayers.clear();
    }
}