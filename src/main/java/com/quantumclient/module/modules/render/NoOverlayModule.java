package com.quantumclient.module.modules.render;

import com.quantumclient.module.Module;

public class NoOverlayModule extends Module {
    public NoOverlayModule() {
        super("NoOverlay", "Removes all the effects like pumpin effect or water effect.", Category.RENDER, 0);
    }

    // Ten moduł nie potrzebuje onTick ani onRenderWorld,
    // ponieważ Mixin sam sprawdza isEnabled().
}