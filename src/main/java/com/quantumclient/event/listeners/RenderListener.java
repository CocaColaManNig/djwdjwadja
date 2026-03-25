package com.quantumclient.event.listeners;

import net.minecraft.client.gui.DrawContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;

public interface RenderListener {
    default void onRenderHUD(DrawContext drawContext) {}
    default void onRenderWorld(WorldRenderContext context) {}

}