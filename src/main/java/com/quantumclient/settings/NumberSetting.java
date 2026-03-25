package com.quantumclient.settings;

public class NumberSetting extends Setting {
    private double value;
    private double min, max, increment;

    public NumberSetting(String name, double min, double max, double defaultValue, double increment) {
        super(name);
        this.min = min;
        this.max = max;
        this.value = defaultValue;
        this.increment = increment;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public float getValueF() {
        return (float) value;
    }
    public double getMin() { return this.min; }
    public double getMax() { return this.max; }
}