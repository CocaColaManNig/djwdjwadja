package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.attribute.EntityAttributes;

public class StepModule extends Module {

    public final NumberSetting height = new NumberSetting("Height", 0.5, 2.5, 1.0, 0.5);

    public StepModule() {
        super("Step", "Allows you to automaticly walk on heighted blocks.", Category.MOVEMENT, 0);
        addSettings(height);
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onTick() {
        if (mc.player == null) return;

        var stepAttribute = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
        if (stepAttribute != null) {
            stepAttribute.setBaseValue(height.getValue());
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player == null) return;

        var stepAttribute = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
        if (stepAttribute != null) {
            stepAttribute.setBaseValue(0.6);
        }
    }
}