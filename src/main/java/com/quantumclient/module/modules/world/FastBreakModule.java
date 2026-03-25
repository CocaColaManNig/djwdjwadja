package com.quantumclient.module.modules.world;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
// Zaimportuj swój Mixin (jeśli nazwałeś go inaczej, popraw tutaj)
import com.quantumclient.mixin.ClientPlayerInteractionManagerMixin;

public class FastBreakModule extends Module {

    public final BooleanSetting legit = new BooleanSetting("Legit", false);
    public final NumberSetting chance = new NumberSetting("Chance", 0.0, 1.0, 1.0, 0.01);

    private final MinecraftClient mc = MinecraftClient.getInstance();

    public FastBreakModule() {
        super("FastBreak", "Breaks blocks faster.", Category.WORLD, 0);
        addSettings(legit, chance);
    }

    @Override
    public void onTick() {

    }

    public void onBreakProgress(BlockPos pos, Direction dir, float progress) {
        if (mc.player == null) return;

        if (legit.isEnabled()) return;

        if (Math.random() > chance.getValue()) return;

        if (progress >= 0.8f) {
            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(
                    PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, pos, dir
            ));
        }
    }
}