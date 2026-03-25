package com.quantumclient.mixin;

import com.quantumclient.module.ModuleManager;
import com.quantumclient.module.modules.combat.ReachModule;
import com.quantumclient.module.modules.movement.NoSlowDownModule;
import com.quantumclient.module.modules.render.FreecamModule;
import com.quantumclient.module.modules.render.NameTagsModule;
import com.quantumclient.module.modules.world.ScaffoldModule;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "shouldRender(D)Z", at = @At("HEAD"), cancellable = true)
    private void quantum$shouldRender(double distance, CallbackInfoReturnable<Boolean> cir) {
        if (NameTagsModule.get().isEnabled() && (Object) this instanceof PlayerEntity) {
            // Zwracamy true, żeby model gracza nie znikał powyżej 64 bloków
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getTargetingMargin", at = @At("HEAD"), cancellable = true)
    private void onGetTargetingMargin(CallbackInfoReturnable<Float> info) {
        ReachModule reach = ReachModule.getInstance();
        if (reach != null && reach.isEnabled()) {
            float extraReach = (float) reach.distance.getValue() - 3.0f;
            if (extraReach > 0) {
                info.setReturnValue(extraReach);
            }
        }
    }
    @Inject(method = "slowMovement", at = @At("HEAD"), cancellable = true)
    private void onSlowMovement(BlockState state, Vec3d multiplier, CallbackInfo ci) {
        NoSlowDownModule mod = ModuleManager.getModule(NoSlowDownModule.class);
        if (mod != null && mod.isEnabled()) {
            if ((state.isOf(Blocks.COBWEB) && mod.cobweb.isEnabled()) ||
                    (state.isOf(Blocks.SLIME_BLOCK) && mod.slime.isEnabled())) {
                ci.cancel();
            }
        }
    }
    @Inject(method = "move", at = @At("HEAD"))
    private void onMove(MovementType type, Vec3d movement, CallbackInfo ci) {
        if (!((Object) this instanceof net.minecraft.client.network.ClientPlayerEntity)) {
            return;
        }
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        MinecraftClient mc = MinecraftClient.getInstance();
        ScaffoldModule scaffold = ModuleManager.getModule(ScaffoldModule.class);

        if (scaffold != null && scaffold.isEnabled() && player.isOnGround()) {
            double x = movement.x;
            double z = movement.z;

            while (x != 0.0 && !mc.world.getCollisions(player, player.getBoundingBox().offset(x, -1.0, 0.0)).iterator().hasNext()) {
                if (x < 0.05 && x > -0.05) x = 0.0;
                else if (x > 0.0) x -= 0.05;
                else x += 0.05;
            }

            while (z != 0.0 && !mc.world.getCollisions(player, player.getBoundingBox().offset(0.0, -1.0, z)).iterator().hasNext()) {
                if (z < 0.05 && z > -0.05) z = 0.0;
                else if (z > 0.0) z -= 0.05;
                else z += 0.05;
            }

            // Podmieniamy wektor ruchu na "bezpieczny"
            // movement = new Vec3d(x, movement.y, z);
        }
        var flight = com.quantumclient.core.Client.getInstance().getModuleManager().getModule(com.quantumclient.module.modules.movement.FlightModule.class);

        // Jeśli Flight jest włączony, udajemy że pod graczem jest blok
        if (flight != null && flight.isEnabled()) {
            if (player.getVelocity().y < 0 && !player.isSneaking()) {
                // To zatrzymuje postać w powietrzu bez wysyłania podejrzanych pakietów
                // Serwer myśli, że stoisz na krawędzi bloku
                player.setOnGround(true);
            }
        }
    }
}