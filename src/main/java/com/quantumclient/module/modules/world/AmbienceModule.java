package com.quantumclient.module.modules.world;

import com.quantumclient.module.Module;

public class AmbienceModule extends Module {

    private int skyColor = 0x8033CC;

    public AmbienceModule() {
        super("Ambience", "Customizes world colors.", Category.WORLD, 0);
    }

    public int getSkyColor() {
        return skyColor;
    }

    public void setSkyColor(int color) {
        this.skyColor = color;
    }

    public float getRed() { return ((skyColor >> 16) & 0xFF) / 255f; }
    public float getGreen() { return ((skyColor >> 8) & 0xFF) / 255f; }
    public float getBlue() { return (skyColor & 0xFF) / 255f; }
}