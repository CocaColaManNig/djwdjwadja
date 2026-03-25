package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import org.lwjgl.glfw.GLFW;

public class SnowShoeModule extends Module {
    public SnowShoeModule() {
        super("SnowShoe", "Walk on powder snow without sinking.", Category.MOVEMENT, 0);
    }
}