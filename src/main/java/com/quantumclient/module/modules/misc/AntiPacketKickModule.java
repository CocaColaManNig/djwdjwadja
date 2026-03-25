package com.quantumclient.module.modules.misc;

import com.quantumclient.imgui.ImGuiIntegration;
import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;

public class AntiPacketKickModule extends Module {

    public final NumberSetting maxPackets = new NumberSetting("Max Packets", 1, 100, 50, 1);
    public final BooleanSetting logKicks = new BooleanSetting("Log Canceled", true);

    private int packetCount = 0;
    private long lastResetTime = System.currentTimeMillis();

    public AntiPacketKickModule() {
        super("AntiPacketKick", "Prevents you from being kicked for sending too many packets.", Category.MISC, 0);
        addSettings(maxPackets, logKicks);
    }

    @Override
    public void onUpdate() {
        if (System.currentTimeMillis() - lastResetTime >= 1000) {
            packetCount = 0;
            lastResetTime = System.currentTimeMillis();
        }
    }

    public boolean shouldCancelPacket() {
        if (!this.isEnabled()) return false;

        packetCount++;
        if (packetCount > maxPackets.getValue()) {
            if (logKicks.isEnabled()) {
                ImGuiIntegration.addNotification(
                        "AntiPacketKick",
                        "Packet canceled to prevent kick!",
                        com.quantumclient.notification.Notification.Type.INFO
                );
            }
            return true;
        }
        return false;
    }
}