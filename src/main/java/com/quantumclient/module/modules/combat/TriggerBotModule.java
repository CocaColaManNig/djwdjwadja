package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import com.quantumclient.settings.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class TriggerBotModule extends Module {

    private final NumberSetting range = new NumberSetting("Range", 1.0, 6.0, 3.0, 0.1);
    private final NumberSetting delay = new NumberSetting("Cps", 1.0, 20.0, 10.0, 1.0);
    private final BooleanSetting playersOnly = new BooleanSetting("Players Only", true);

    private long lastAttackTime = 0;

    public TriggerBotModule() {
        super("TriggerBot", "Attacks entities you look at.", Category.COMBAT, 0);
        addSetting(range);
        addSetting(delay);
        addSetting(playersOnly);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;

        HitResult hit = mc.crosshairTarget;

        if (hit instanceof EntityHitResult entityHit) {
            Entity target = entityHit.getEntity();

            if (mc.player.distanceTo(target) > range.getValue()) return;

            if (playersOnly.isEnabled() && !(target instanceof PlayerEntity)) return;

            if (!target.isAlive()) return;

            long currentTime = System.currentTimeMillis();
            long attackDelay = (long) (1000 / delay.getValue());

            if (currentTime - lastAttackTime >= attackDelay) {
                mc.interactionManager.attackEntity(mc.player, target);
                mc.player.swingHand(Hand.MAIN_HAND);
                lastAttackTime = currentTime;
            }
        }
    }
}