package com.quantumclient.util;

import net.minecraft.entity.Entity;

public class EntityCapture {
    private static final ThreadLocal<Entity> capturedEntity = new ThreadLocal<>();

    public static void set(Entity entity) {
        capturedEntity.set(entity);
    }

    public static Entity get() {
        return capturedEntity.get();
    }

    public static void remove() {
        capturedEntity.remove();
    }
}