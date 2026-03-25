package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;

public class NoSlowDownModule extends Module {

    public final BooleanSetting items = new BooleanSetting("Items", true);
    public final BooleanSetting soulSand = new BooleanSetting("Soul Sand", true);
    public final BooleanSetting cobweb = new BooleanSetting("Cobweb", true);
    public final BooleanSetting slime = new BooleanSetting("Slime Block", true);

    public NoSlowDownModule() {
        super("NoSlowdown", "Ignores slowdowns like: eating, sandsoul, slimeblock, cobweb.", Category.MOVEMENT, 0);
        addSettings(items, soulSand, cobweb, slime);
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onTick() {
        if (mc.player == null) return;

        if (soulSand.isEnabled() && mc.world.getBlockState(mc.player.getBlockPos()).isOf(Blocks.SOUL_SAND)) {
            mc.player.setVelocity(mc.player.getVelocity().multiply(2.5, 1.0, 2.5));
        }

        if (cobweb.isEnabled() && mc.player.horizontalCollision) {
        }

        if (items.isEnabled() && mc.player.isUsingItem()) {
        }
    }
}