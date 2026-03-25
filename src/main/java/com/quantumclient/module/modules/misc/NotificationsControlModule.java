package com.quantumclient.module.modules.misc;

import com.quantumclient.module.Module;

public class NotificationsControlModule extends Module {
    private static NotificationsControlModule instance;

    public NotificationsControlModule() {
        super("Module Notifications", "Shows the notifications of enabling/disabling modules.", Module.Category.MISC, 0);
        this.setEnabled(true);
        instance = this;

    }
    public static boolean isModuleNotificationsEnabled() {
        return instance != null && instance.isEnabled();
    }
}
