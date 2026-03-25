package com.quantumclient.module.modules.movement;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.math.Vec3d;

public class ElytraFlyModule extends Module {

    public final NumberSetting speed = new NumberSetting("Speed", 0.5, 5.0, 1.5, 0.1);
    public final BooleanSetting stopInWater = new BooleanSetting("Stop in Water", true);
    public final BooleanSetting instantTakeoff = new BooleanSetting("Instant Takeoff", true);

    public ElytraFlyModule() {
        super("ElytraFly", "Allows you to fly freely with elytra.", Category.MOVEMENT, 0);
        addSettings(speed, stopInWater, instantTakeoff);
    }

    MinecraftClient mc  = MinecraftClient.getInstance();

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        // Sprawdzamy czy mamy elytrę na klacie
        if (mc.player.getEquippedStack(EquipmentSlot.CHEST).getItem() != Items.ELYTRA) return;

        // Instant Takeoff: jeśli skaczemy w powietrzu, od razu odpalamy lot
        if (instantTakeoff.isEnabled() && !mc.player.isGliding() && !mc.player.isOnGround()) {
            if (mc.options.jumpKey.isPressed()) {
                mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
            }
        }

        if (mc.player.isGliding()) {
            if (stopInWater.isEnabled() && mc.player.isTouchingWater()) return;

            // Zerujemy grawitację
            mc.player.getAbilities().flying = false;

            // Pobieramy kierunek patrzenia (wektor)
            Vec3d dir = mc.player.getRotationVector();
            double s = speed.getValue();

            // Kontrola pionowa (Shift/Spacja)
            double vSpeed = 0;
            if (mc.options.jumpKey.isPressed()) vSpeed = s / 2;
            else if (mc.options.sneakKey.isPressed()) vSpeed = -s / 2;

            // Ustawiamy prędkość (Latanie tam, gdzie patrzysz + modyfikator wysokości)
            mc.player.setVelocity(dir.x * s, vSpeed == 0 ? dir.y * s : vSpeed, dir.z * s);
        }
    }
}