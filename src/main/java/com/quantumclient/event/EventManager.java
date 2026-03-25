package com.quantumclient.event;

import com.quantumclient.event.listeners.TickListener;
import com.quantumclient.event.listeners.RenderListener;
import com.quantumclient.event.listeners.UpdateListener;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import java.util.ArrayList;
import java.util.List;

public class EventManager {
    private static EventManager instance;

    private List<TickListener> tickListeners = new ArrayList<>();
    private List<RenderListener> renderListeners = new ArrayList<>();
    private final List<UpdateListener> updateListeners = new ArrayList<>();

    public EventManager() {
        instance = this;
    }


    public void init() {
        System.out.println("QuantumClient | EventManager initialization...");

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (TickListener listener : tickListeners) {
                listener.onTick();
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            for (RenderListener listener : renderListeners) {
                listener.onRenderHUD(drawContext);
            }
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            for (RenderListener listener : renderListeners) {
                listener.onRenderWorld(context);
            }
        });

        WorldRenderEvents.BEFORE_ENTITIES.register(context -> {
            for (RenderListener listener : renderListeners) {
                listener.onRenderWorld(context);
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null) {
                for (int i = 0; i < updateListeners.size(); i++) {
                    updateListeners.get(i).onUpdate();
                }
            }
        });

        System.out.println("QuantumClient | EventManager ready");
    }

    public void registerTickListener(TickListener listener) {
        if (!tickListeners.contains(listener)) {
            tickListeners.add(listener);
        }
    }

    public void registerRenderListener(RenderListener listener) {
        if (!renderListeners.contains(listener)) {
            renderListeners.add(listener);
        }
    }
    public void registerUpdateListener(UpdateListener listener) {
        if (!updateListeners.contains(listener)) {
            updateListeners.add(listener);
        }
    }

    public void unregisterUpdateListener(UpdateListener listener) {
        updateListeners.remove(listener);
    }


    public void unregisterTickListener(TickListener listener) {
        tickListeners.remove(listener);
    }

    public void unregisterRenderListener(RenderListener listener) {
        renderListeners.remove(listener);
    }

    public void onUpdate() {
        for (int i = 0; i < updateListeners.size(); i++) {
            updateListeners.get(i).onUpdate();
        }
    }


    public static EventManager getInstance() { return instance; }
}