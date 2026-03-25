package com.quantumclient.module;

import com.quantumclient.event.EventManager;
import com.quantumclient.event.listeners.TickListener;
import com.quantumclient.event.listeners.RenderListener;
import com.quantumclient.event.listeners.UpdateListener;
import com.quantumclient.settings.Setting;

import java.util.ArrayList;
import java.util.List;

public abstract class Module implements TickListener, RenderListener, UpdateListener {
    private String name;
    private String description;
    private Category category;
    private int keyBind;
    private boolean enabled;
    public enum Risk { RISKY, LAGGY, DISABLED }
    private Risk risk = null; // null = Normal

    public enum Category {
        COMBAT("Combat"),
        MOVEMENT("Movement"),
        RENDER("Render"),
        WORLD("World"),
        PLAYER("Player"),
        MISC("Misc");

        private String displayName;
        Category(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }
    public enum RiskLevel {
        NORMAL(1.00f, 1.00f, 1.00f, "Normal"),
        RISKY(1.00f, 0.40f, 0.40f, "Risky"),
        LAGGY(1.00f, 0.80f, 0.40f, "Laggy"),
        DISABLED(1.00f, 0.40f, 0.40f, "Disabled");

        public float r, g, b;
        public String title;

        RiskLevel(float r, float g, float b, String title) {
            this.r = r; this.g = g; this.b = b; this.title = title;
        }
    }

    public Module(String name, String description, Category category, int key) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.keyBind = key;
        this.enabled = false;
    }
    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;

        this.enabled = enabled;
        if (enabled) {
            onEnable();
            EventManager.getInstance().registerTickListener(this);
            EventManager.getInstance().registerRenderListener(this);
            EventManager.getInstance().registerUpdateListener(this);
        } else {
            onDisable();
            EventManager.getInstance().unregisterTickListener(this);
            EventManager.getInstance().unregisterRenderListener(this);
            EventManager.getInstance().unregisterUpdateListener(this);
        }
    }

    public void toggle() {
        this.enabled = !this.enabled;
        if (enabled) {
            onEnable();
            EventManager.getInstance().registerTickListener(this);
            EventManager.getInstance().registerRenderListener(this);
            EventManager.getInstance().registerUpdateListener(this);
        } else {
            onDisable();
            EventManager.getInstance().unregisterTickListener(this);
            EventManager.getInstance().unregisterRenderListener(this);
            EventManager.getInstance().unregisterUpdateListener(this);
        }
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onUpdate() {}

    @Override
    public void onTick() {}

    @Override
    public void onRenderHUD(net.minecraft.client.gui.DrawContext drawContext) {}

    private List<Setting> settings = new ArrayList<>();

    public void addSettings(Setting... settings) {
        for (Setting setting : settings) {
            this.settings.add(setting);
        }
    }
    public List<Setting> getSettings() {
        return settings;
    }
    public void addSetting(Setting s) { settings.add(s); }
    private int key = 0;

    @Override
    public void onRenderWorld(net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext context) {}

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public int getKeyBind() { return keyBind; }
    public void setKeyBind(int keyBind) { this.keyBind = keyBind; this.key = keyBind; }
    public boolean isEnabled() { return enabled; }
    public Risk getRisk() { return risk; }
    public void setRisk(Risk risk) { this.risk = risk; }

}