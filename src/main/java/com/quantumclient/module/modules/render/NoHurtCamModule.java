package com.quantumclient.module.modules.render;

import com.quantumclient.module.Module;
import org.lwjgl.glfw.GLFW;

public class NoHurtCamModule extends Module {
    public NoHurtCamModule() {
        super("NoHurtCam", "Disables the camera shaking when you take damage.", Category.RENDER, 0);
    }
}