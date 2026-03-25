package com.quantumclient.mixin;

import com.quantumclient.module.ModuleManager;
import com.quantumclient.module.modules.movement.HighJumpModule;
import com.quantumclient.module.modules.movement.NoSlowDownModule;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "getJumpVelocity()F", at = @At("RETURN"), cancellable = true)
    private void onGetJumpVelocity(CallbackInfoReturnable<Float> cir) {
        if (!((Object) this instanceof net.minecraft.client.network.ClientPlayerEntity)) return;

        HighJumpModule highJump = ModuleManager.getModule(HighJumpModule.class);
        if (highJump != null && highJump.isEnabled()) {
            float original = cir.getReturnValue();
            cir.setReturnValue(original + highJump.getExtraVelocity());
        }
    }
    @Inject(method = "isUsingItem", at = @At("HEAD"), cancellable = true)
    private void onIsUsingItem(CallbackInfoReturnable<Boolean> cir) {
        NoSlowDownModule mod = ModuleManager.getModule(NoSlowDownModule.class);

        if ((Object) this == net.minecraft.client.MinecraftClient.getInstance().player) {
            if (mod != null && mod.isEnabled() && mod.items.isEnabled()) {
                cir.setReturnValue(false);
            }
        }
    }
}