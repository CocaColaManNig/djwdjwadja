package com.quantumclient.module.modules.world;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;

public class FastPlaceModule extends Module {

    public final NumberSetting delay = new NumberSetting("Delay", 0, 4, 0, 1);

    public FastPlaceModule() {
        super("FastPlace", "Removes the delay between placing blocks.", Category.WORLD, 0);
        addSettings(delay);
    }

    @Override
    public void onTick() {

    }
}