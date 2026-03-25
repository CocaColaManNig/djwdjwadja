package com.quantumclient.mixin;

import com.quantumclient.core.Client;
import com.quantumclient.module.modules.movement.SnowShoeModule;
import net.minecraft.block.PowderSnowBlock;
import net.minecraft.entity.Entity;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PowderSnowBlock.class)
public class PowderSnowBlockMixin {

    @Inject(method = "canWalkOnPowderSnow", at = @At("HEAD"), cancellable = true)
    private static void onCanWalkOnPowderSnow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity == MinecraftClient.getInstance().player) {
            SnowShoeModule snowShoe = Client.getInstance().getModuleManager().getModule(SnowShoeModule.class);

            if (snowShoe != null && snowShoe.isEnabled()) {
                cir.setReturnValue(true);
            }
        }
    }
}