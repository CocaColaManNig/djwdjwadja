package com.quantumclient.module.modules.misc;

import com.quantumclient.module.Module;

public class WatermarkModule extends Module {
    public WatermarkModule() {
        super("Watermark", "Shows the watermark of client.", Category.MISC, 0);
        this.setEnabled(true);
    }
}