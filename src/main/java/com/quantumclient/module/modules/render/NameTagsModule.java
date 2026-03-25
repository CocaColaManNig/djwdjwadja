package com.quantumclient.module.modules.render;

import com.quantumclient.core.Client;
import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;

public class NameTagsModule extends Module {

    public final NumberSetting scale = new NumberSetting("Scale", 0.1, 5.0, 1.0, 0.1);
    public final BooleanSetting unlimitedRange = new BooleanSetting("Unlimited Range", true);
    public final BooleanSetting seeThrough = new BooleanSetting("See-through", false);
    public final BooleanSetting forcePlayers = new BooleanSetting("Always show players", true);

    public NameTagsModule() {
        super("NameTags", "Makes NameTags bigger, so you can easily spot players.", Category.RENDER, 0);
        addSettings(scale, unlimitedRange, seeThrough, forcePlayers);
    }

    public static NameTagsModule get() {
        return Client.getInstance().getModuleManager().getModule(NameTagsModule.class);
    }
    private long lastLogTime = 0;

    @Override
    public void onTick() {
        if (!isEnabled()) return;

        net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        if (System.currentTimeMillis() - lastLogTime > 1000) {
            net.minecraft.entity.player.PlayerEntity closest = null;
            double minDist = Double.MAX_VALUE;

            for (net.minecraft.entity.player.PlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player) continue;
                double d = mc.player.distanceTo(p);
                if (d < minDist) {
                    minDist = d;
                    closest = p;
                }
            }

            lastLogTime = System.currentTimeMillis();
        }
    }
}