package com.quantumclient.module.modules.world;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;

public class AutoReconnectModule extends Module {

    public static net.minecraft.client.network.ServerInfo lastServer;
    private final NumberSetting waitTime = new NumberSetting("Wait time", 1.0, 60.0, 5.0, 0.5);

    public AutoReconnectModule() {
        super("AutoReconnect", "Automaticly rejoins to the server after getting kicked out.", Category.WORLD, 0);
        addSetting(waitTime);
    }

    public double getWaitTime() {
        return waitTime.getValue();
    }
}