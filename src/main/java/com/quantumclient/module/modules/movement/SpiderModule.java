package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class SpiderModule extends Module {

    private final NumberSetting speed = new NumberSetting("Speed", 0.1, 0.5, 0.2, 0.05);

    public SpiderModule() {
        super("Spider", "Allows you to climb walls like a spider.", Category.MOVEMENT, 0);
        addSetting(speed);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        if (mc.player.horizontalCollision) {

            Vec3d velocity = mc.player.getVelocity();

            if (velocity.y < speed.getValue()) {
                mc.player.setVelocity(velocity.x, speed.getValue(), velocity.z);

                mc.player.fallDistance = 0;
            }
        }
    }
}