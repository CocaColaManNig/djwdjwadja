package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import java.util.ArrayList;
import java.util.List;

public class BlinkModule extends Module {

    private final NumberSetting limit = new NumberSetting("Packet Limit", 0.0, 500.0, 0.0, 1.0);
    private final List<Packet<?>> packetQueue = new ArrayList<>();

    private Entity fakePlayer;

    public BlinkModule() {
        super("Blink", "Stops all the packets of your movement, simulating a lag.", Category.MOVEMENT, 0);
        addSetting(limit);
    }

    private final MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onEnable() {
        if (mc.player == null) return;

        packetQueue.clear();
    }

    @Override
    public void onUpdate() {
        if (limit.getValue() > 0 && packetQueue.size() >= limit.getValue()) {
            this.toggle();
        }
    }

    @Override
    public void onDisable() {
        if (mc.player == null || mc.getNetworkHandler() == null) return;

        System.out.println("[Blink] Wysyłanie " + packetQueue.size() + " pakietów...");
        for (Packet<?> packet : packetQueue) {
            mc.getNetworkHandler().sendPacket(packet);
        }
        packetQueue.clear();
    }

    public boolean onSendPacket(Packet<?> packet) {
        if (isEnabled() && packet instanceof PlayerMoveC2SPacket) {
            packetQueue.add(packet);
            return true;
        }
        return false;
    }
}