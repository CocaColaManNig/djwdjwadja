package com.quantumclient.core;

import com.quantumclient.event.EventManager;
import com.quantumclient.module.ModuleManager;

public class Client {
    private static Client instance;
    private ModuleManager moduleManager;
    private EventManager eventManager;

    public Client() {
        instance = this;
        this.moduleManager = new ModuleManager();
        this.eventManager = new EventManager();
    }

    public void init() {
        moduleManager.init();
        eventManager.init();
    }

    public static Client getInstance() { return instance; }
    public ModuleManager getModuleManager() { return moduleManager; }
    public EventManager getEventManager() { return eventManager; }
}
