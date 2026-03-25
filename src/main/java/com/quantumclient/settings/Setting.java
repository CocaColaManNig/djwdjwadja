package com.quantumclient.settings;

public abstract class Setting {
    public String name;

    public Setting(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}