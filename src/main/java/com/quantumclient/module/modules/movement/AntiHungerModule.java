package com.quantumclient.module.modules.movement;

import com.quantumclient.core.Client;
import com.quantumclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class AntiHungerModule extends Module {

    public AntiHungerModule() {
        super("AntiHunger", "Makes hungerbar drops slower.", Category.MOVEMENT, 0);
    }

    @Override
    public void onEnable() {
        NoFallModule noFall = (NoFallModule) Client.getInstance().getModuleManager().getModule(NoFallModule.class);
        if (noFall != null && noFall.isEnabled()) {
            noFall.setEnabled(false);
        }
        super.onEnable();
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        if (mc.player.isOnGround() && mc.player.fallDistance <= 0.5 && !mc.interactionManager.isBreakingBlock()) {

            if (mc.player.networkHandler != null) {
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(false, mc.player.horizontalCollision));
            }
        }
    }
}