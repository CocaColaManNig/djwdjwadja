package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.ModeSetting;
import com.quantumclient.settings.NumberSetting;

public class AntiAimModule extends Module {

    public final ModeSetting mode = new ModeSetting("Mode", "Spin", "Spin", "Jitter", "Down");
    public final NumberSetting speed = new NumberSetting("Spin Speed", 1, 50, 20, 1);

    private float lastYaw = 0;

    public AntiAimModule() {
        super("AntiAim", "Makes your head go crazy for other players.", Category.COMBAT, 0);
        addSettings(mode, speed);
    }

    public float getNewYaw(float currentYaw) {
        if (!isEnabled()) return currentYaw;

        switch (mode.getMode()) {
            case "Spin":
                lastYaw += speed.getValue();
                if (lastYaw > 360) lastYaw = 0;
                return lastYaw;

            case "Jitter":
                return currentYaw + (System.currentTimeMillis() % 2 == 0 ? 30 : -30);

            case "Down":
                return currentYaw;
        }
        return currentYaw;
    }

    public float getNewPitch(float currentPitch) {
        if (!isEnabled()) return currentPitch;

        if (mode.getMode().equals("Down")) return 90.0f;
        return currentPitch;
    }
}