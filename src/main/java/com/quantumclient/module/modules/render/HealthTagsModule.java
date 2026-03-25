package com.quantumclient.module.modules.render;

import com.quantumclient.module.Module;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class HealthTagsModule extends Module {

    public HealthTagsModule() {
        super("HealthTags", "Shows the health of the player.", Category.RENDER, 0);
    }

    public Text addHealth(LivingEntity entity, Text originalTag) {
        if (entity == null || originalTag == null) return originalTag;

        float health = entity.getHealth();
        float maxHealth = entity.getMaxHealth();
        int hearts = (int) Math.ceil(health / 2);

        Formatting color = getHealthColor(health, maxHealth);

        String hpDisplay = String.format(" [%d ❤]", hearts);

        return Text.literal(originalTag.getString() + hpDisplay).formatted(color);
    }

    private Formatting getHealthColor(float health, float maxHealth) {
        float percentage = health / maxHealth;
        if (percentage <= 0.25f) return Formatting.DARK_RED;
        if (percentage <= 0.5f) return Formatting.GOLD;
        if (percentage <= 0.75f) return Formatting.YELLOW;
        return Formatting.GREEN;
    }
}