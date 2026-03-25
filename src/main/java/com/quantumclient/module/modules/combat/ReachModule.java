package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;

public class ReachModule extends Module {

    public final NumberSetting distance = new NumberSetting("Distance", 3.0, 6.0, 3.5, 0.1);

    private static ReachModule instance;

    public ReachModule() {
        super("Reach", "Extends your reach distance.", Category.COMBAT, 0);
        addSetting(distance);
        setRisk(Risk.RISKY);
        instance = this;
    }

    public static ReachModule getInstance() {
        return instance;
    }

    public float getReach() {
        return isEnabled() ? (float) distance.getValue() : 3.0f;
    }

}