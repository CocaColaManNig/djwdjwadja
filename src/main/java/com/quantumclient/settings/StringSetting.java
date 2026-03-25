package com.quantumclient.settings;

public class StringSetting extends Setting {
    private String text;

    public StringSetting(String name, String defaultText) {
        super(name);
        this.text = defaultText;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}