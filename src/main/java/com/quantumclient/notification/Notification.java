package com.quantumclient.notification;

public class Notification {
    public enum Type {
        SUCCESS(0.00f, 1.00f, 0.40f),
        ERROR(1.00f, 0.20f, 0.20f),
        WARNING(1.00f, 1.00f, 0.00f),
        INFO(0.80f, 0.60f, 1.00f);

        public final float r, g, b;
        Type(float r, float g, float b) {
            this.r = r; this.g = g; this.b = b;
        }
    }

    public String title, message;
    public Type type;
    public long startTime;
    public long duration = 5000;
    public float animationX = -300;
    public float animationY = 0;

    public Notification(String title, String message, Type type) {
        this.title = title;
        this.message = message;
        this.type = type;
        this.startTime = System.currentTimeMillis();
    }
}