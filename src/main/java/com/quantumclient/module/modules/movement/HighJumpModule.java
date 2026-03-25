package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;

public class HighJumpModule extends Module {

    public final NumberSetting height = new NumberSetting("Height", 1.0, 20.0, 5.0, 1.0);

    public HighJumpModule() {
        super("HighJump", "Makes you jump higher.", Category.MOVEMENT, 0);
        addSettings(height);
    }

    public float getExtraVelocity() {
        return (float) (height.getValue() * 0.1f);
    }
}