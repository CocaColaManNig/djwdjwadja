package com.quantumclient.module.modules.render;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;

public class CameraDistanceModule extends Module {

    public final NumberSetting distance = new NumberSetting("Distance", 0.0, 100.0, 12.0, 0.5);

    public CameraDistanceModule() {
        super("CameraDistance", "Changes the distance of third person.", Category.RENDER, 0);
        addSettings(distance);
    }
}