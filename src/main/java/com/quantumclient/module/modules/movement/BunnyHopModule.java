package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.settings.ModeSetting;
import net.minecraft.client.MinecraftClient;

public class BunnyHopModule extends Module {

    private final ModeSetting mode = new ModeSetting("Jump If", "Sprinting", "Sprinting", "Walking", "Always");

    public BunnyHopModule() {
        super("BunnyHop", "Automaticly jumps when walking.", Category.MOVEMENT, 0);
        addSettings(mode);
    }

    private final MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onUpdate() {
        if (mc.player == null) return;

        if (!mc.player.isOnGround() || mc.options.sneakKey.isPressed() || mc.player.isTouchingWater() || mc.player.isInLava()) {
            return;
        }

        boolean isMoving = mc.player.input.movementForward != 0 || mc.player.input.movementSideways != 0;

        switch (mode.getMode()) {
            case "Sprinting":
                if (mc.player.isSprinting() && isMoving) {
                    mc.player.jump();
                }
                break;
            case "Walking":
                if (isMoving) {
                    mc.player.jump();
                }
                break;
            case "Always":
                mc.player.jump();
                break;
        }
    }
}