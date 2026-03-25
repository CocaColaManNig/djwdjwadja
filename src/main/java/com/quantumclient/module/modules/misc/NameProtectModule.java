package com.quantumclient.module.modules.misc;

import com.quantumclient.module.Module;
import com.quantumclient.settings.StringSetting;

public class NameProtectModule extends Module {

    public final StringSetting fakeName = new StringSetting("NameProtect", "QuantumUser");

    public NameProtectModule() {
        super("NameProtect", "Hides your real name on chat and tablist.", Category.MISC, 0);
        addSettings(fakeName);
    }
}