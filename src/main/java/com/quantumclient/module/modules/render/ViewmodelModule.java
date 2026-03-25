package com.quantumclient.module.modules.render;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import com.quantumclient.settings.BooleanSetting;

public class ViewmodelModule extends Module {

    public final NumberSetting posX = new NumberSetting("X", -100.0, 100.0, 0.0, 1.0);
    public final NumberSetting posY = new NumberSetting("Y", -100.0, 100.0, 0.0, 1.0);
    public final NumberSetting posZ = new NumberSetting("Z", -100.0, 100.0, 0.0, 1.0);

    public final NumberSetting rotX = new NumberSetting("Rotation X", -180.0, 180.0, 0.0, 1.0);
    public final NumberSetting rotY = new NumberSetting("Rotation Y", -180.0, 180.0, 0.0, 1.0);
    public final NumberSetting rotZ = new NumberSetting("Rotation Z", -180.0, 180.0, 0.0, 1.0);

    public final NumberSetting scale = new NumberSetting("Scale", 0.1, 2.0, 1.0, 0.05);
    public final BooleanSetting noSwing = new BooleanSetting("No Swing", false);

    public ViewmodelModule() {
        super("Viewmodel", "Personalization of your hands model.", Category.RENDER, 0);
        addSettings(posX, posY, posZ, rotX, rotY, rotZ, scale, noSwing);
    }
}