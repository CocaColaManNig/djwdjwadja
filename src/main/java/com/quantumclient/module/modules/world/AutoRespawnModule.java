package com.quantumclient.module.modules.world;

import com.quantumclient.module.Module;
import com.quantumclient.event.listeners.TickListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;

public class AutoRespawnModule extends Module implements TickListener {

    public AutoRespawnModule() {
        super("AutoRespawn", "Automatically respawns you after death.", Category.WORLD, 0);
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onTick() {
        if (mc.player == null) return;

        if (mc.player.isDead()) {
            mc.player.requestRespawn();
            mc.setScreen(null);
        }

        if (mc.currentScreen instanceof DeathScreen) {
            mc.player.requestRespawn();
            mc.setScreen(null);
        }
    }
}