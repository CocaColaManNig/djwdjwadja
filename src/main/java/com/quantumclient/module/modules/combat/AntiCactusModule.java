package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import net.minecraft.block.Blocks;
import net.minecraft.util.shape.VoxelShapes;

public class AntiCactusModule extends Module {

    public static AntiCactusModule INSTANCE;

    public AntiCactusModule() {
        super("AntiCactus", "Prevents taking damage from cactuses.", Category.COMBAT, 0);
        INSTANCE = this;
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
    }
}