package com.quantumclient.module.modules.world;

import com.quantumclient.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class FullbrightModule extends Module {

    private double oldGamma;

    public FullbrightModule() {
        super("Fullbright", "Allows you to see at night, or caves.", Category.WORLD, 0);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        MinecraftClient mc = MinecraftClient.getInstance();

        oldGamma = mc.options.getGamma().getValue();
        mc.options.getGamma().setValue(1.0);

        applyEffect();
    }

    @Override
    public void onUpdate() {
        if (this.isEnabled()) {
            applyEffect();
        }
    }

    private void applyEffect() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            if (!mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION) ||
                    mc.player.getStatusEffect(StatusEffects.NIGHT_VISION).getDuration() < 1000) {

                mc.player.addStatusEffect(
                        new StatusEffectInstance(StatusEffects.NIGHT_VISION, Integer.MAX_VALUE, 0, false, false, false)
                );
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        MinecraftClient mc = MinecraftClient.getInstance();

        mc.options.getGamma().setValue(oldGamma);

        if (mc.player != null) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }
}