package com.quantumclient.module.modules.render;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;

public class AttackTrailModule extends Module {

    public final BooleanSetting useWitch = new BooleanSetting("Use Witch", true);
    public final BooleanSetting useEndRod = new BooleanSetting("Use EndRod", true);
    public final NumberSetting amount = new NumberSetting("Amount", 1.0, 10.0, 5.0, 1.0);

    public AttackTrailModule() {
        super("AttackTrail", "Makes attacking look smoother and adds nice looking particles.", Category.RENDER, 0);
        addSettings(useWitch, useEndRod, amount);
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    public void onAttack(Entity target) {
        if (!isEnabled() || mc.world == null || mc.player == null) return;

        Vec3d targetPos = target.getPos().add(0, target.getHeight() / 2, 0);
        Vec3d playerPos = mc.player.getPos().add(0, mc.player.getEyeHeight(mc.player.getPose()), 0);

        int particleAmount = (int) amount.getValue();
        for (int i = 0; i < particleAmount; i++) {
            double pct = (double) i / particleAmount;

            double x = playerPos.x + (targetPos.x - playerPos.x) * pct;
            double y = playerPos.y + (targetPos.y - playerPos.y) * pct;
            double z = playerPos.z + (targetPos.z - playerPos.z) * pct;

            x += (Math.random() - 0.5) * 0.1;
            y += (Math.random() - 0.5) * 0.1;
            z += (Math.random() - 0.5) * 0.1;

            if (useWitch.isEnabled()) {
                mc.world.addParticle(ParticleTypes.WITCH, x, y, z, 0, 0, 0);
            }
            if (useEndRod.isEnabled()) {
                mc.world.addParticle(ParticleTypes.END_ROD, x, y, z, 0, 0.01, 0);
            }
        }
    }
}