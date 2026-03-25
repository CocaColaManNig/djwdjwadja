package com.quantumclient.mixin;

import com.quantumclient.core.Client;
import com.quantumclient.event.listeners.PacketListener;
import com.quantumclient.module.Module;
import com.quantumclient.module.ModuleManager;
import com.quantumclient.module.modules.combat.AntiAimModule;
import com.quantumclient.module.modules.misc.AntiPacketKickModule;
import com.quantumclient.module.modules.movement.BlinkModule;
import com.quantumclient.module.modules.movement.FlightModule;
import com.quantumclient.module.modules.render.FreecamModule;
import com.quantumclient.module.modules.world.ScaffoldModule;
import com.quantumclient.util.IPlayerMoveC2SPacket;
import com.quantumclient.util.TickRateManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConnection.class)
public abstract class ClientConnectionMixin {

    @Inject(method = "send(Lnet/minecraft/network/packet/Packet;)V", at = @At("HEAD"), cancellable = true)
    private void onPacketSend(Packet<?> packet, CallbackInfo ci) {
        ModuleManager mm = Client.getInstance().getModuleManager();

        BlinkModule blink = mm.getModule(BlinkModule.class);
        if (blink != null && blink.isEnabled()) {
            if (blink.onSendPacket(packet)) {
                ci.cancel();
                return;
            }
        }

        for (Module m : mm.getEnabledModules()) {
            if (m instanceof PacketListener) {
                ((PacketListener) m).onPacketSend(packet);
            }
        }
        FreecamModule freecam = ModuleManager.getModule(FreecamModule.class);
        if (freecam != null && freecam.isEnabled() && packet instanceof PlayerMoveC2SPacket) {
            ci.cancel();
        }
        AntiPacketKickModule module = Client.getInstance().getModuleManager().getModule(AntiPacketKickModule.class);

        if (module != null && module.isEnabled()) {
            if (module.shouldCancelPacket()) {
                ci.cancel();
            }
        }
        if (packet instanceof PlayerMoveC2SPacket && ScaffoldModule.isRotating && ScaffoldModule.currentData != null) {

            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null) return;

            ScaffoldModule scaffold = ModuleManager.getModule(ScaffoldModule.class);
            if (scaffold == null || !scaffold.isEnabled()) return;

            // 🔥 TPS SYNC
            float tps = TickRateManager.getTPS();
            int delay = (int)(2 + (20.0f - tps) / 2.0f);

            // 🔥 LOSOWY TIMER (Rise style)
            if (scaffold.placeTimer < delay + (int)(Math.random() * 2)) return;
            scaffold.placeTimer = 0;

            // 🔥 FALL CHECK
            if (mc.player.fallDistance > 0.3f) return;

            ScaffoldModule.BlockData data = ScaffoldModule.currentData;
            int slot = ScaffoldModule.findBlockSlot();
            if (slot == -1) return;

            var connection = ((ClientConnection)(Object)this);

            // 🔥 SLOT SWITCH (ODDZIELONY TICK)
            if (mc.player.getInventory().selectedSlot != slot) {
                connection.send(new UpdateSelectedSlotC2SPacket(slot));
                return;
            }

            // 🔥 HIT VEC (LOSOWY)
            Vec3d hitVec = Vec3d.ofCenter(data.pos())
                    .add(Vec3d.of(data.side().getVector()).multiply(0.5))
                    .add(new Vec3d(
                            (Math.random() - 0.5) * 0.15,
                            (Math.random() - 0.5) * 0.15,
                            (Math.random() - 0.5) * 0.15
                    ));

            BlockHitResult hit = new BlockHitResult(hitVec, data.side(), data.pos(), false);

            // 🔥 LEGIT ORDER
            connection.send(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hit, 0));
            connection.send(new HandSwingC2SPacket(Hand.MAIN_HAND));
        }

    }
    @Inject(method = "handlePacket", at = @At("HEAD"))
    private static void onHandlePacket(Packet<?> packet, net.minecraft.network.listener.PacketListener listener, CallbackInfo ci) {
        if (packet instanceof WorldTimeUpdateS2CPacket timePacket) {
            TickRateManager.onPacket(timePacket);
        }
    }
    @Inject(method = "send", at = @At("HEAD"))
    private void onSendPacket(Packet<?> packet, CallbackInfo ci) {
        if (packet instanceof PlayerMoveC2SPacket movePacket) {
            FlightModule flight = ModuleManager.getModule(FlightModule.class);
            if (flight != null && flight.isEnabled()) {
                IPlayerMoveC2SPacket accessor = (IPlayerMoveC2SPacket) movePacket;
                MinecraftClient mc = MinecraftClient.getInstance();

                accessor.setOnGround(true);

                if (movePacket.changesPosition()) {
                    double y = movePacket.getY(mc.player.getY());
                    accessor.setY(Math.floor(y * 64.0) / 64.0);
                }
            }
        }
    }
}