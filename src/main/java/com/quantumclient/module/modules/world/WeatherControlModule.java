package com.quantumclient.module.modules.world;

import com.quantumclient.module.Module;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class WeatherControlModule extends Module {

    public WeatherControlModule() {
        super("WeatherControl", "Disables rain and thunder locally.", Category.WORLD, 0);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;

        if (this.isEnabled()) {
            mc.world.setRainGradient(0.0f);
            mc.world.setThunderGradient(0.0f);
        }
    }
}