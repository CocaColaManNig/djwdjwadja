package com.quantumclient.settings;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting {
    private final List<String> modes;
    private int index;

    public ModeSetting(String name, String defaultMode, String... modes) {
        super(name);
        this.modes = java.util.Arrays.asList(modes);
        this.index = this.modes.indexOf(defaultMode);
    }

    public String getMode() {
        return modes.get(index);
    }

    public List<String> getModes() {
        return modes;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public void setMode(String mode) {
        int i = modes.indexOf(mode);
        if (i != -1) {
            this.index = i;
        }
    }

    public void cycle() {
        if (index < modes.size() - 1) {
            index++;
        } else {
            index = 0;
        }
    }
}