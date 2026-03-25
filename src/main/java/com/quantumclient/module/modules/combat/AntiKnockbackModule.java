package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;

public class AntiKnockbackModule extends Module {

    public final NumberSetting horizontal = new NumberSetting("Horizontal", 0.0, 1.0, 1.0, 0.5);
    public final NumberSetting vertical = new NumberSetting("Vertical", 0.0, 1.0, 0.0, 0.5);

    public AntiKnockbackModule() {
        super("AntiKnockback", "Reduces or removes knockback.", Category.COMBAT, 0);
        addSetting(horizontal);
        addSetting(vertical);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        if (mc.player.hurtTime > 0) {
            mc.player.setVelocity(
                    mc.player.getVelocity().x * (1.0f - horizontal.getValueF()),
                    mc.player.getVelocity().y * (1.0f - vertical.getValueF()),
                    mc.player.getVelocity().z * (1.0f - horizontal.getValueF())
            );
        }
    }
}