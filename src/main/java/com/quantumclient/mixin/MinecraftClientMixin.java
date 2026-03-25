package com.quantumclient.mixin;

import com.quantumclient.module.ModuleManager;
import com.quantumclient.module.modules.world.FastPlaceModule;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

    @Shadow private int itemUseCooldown;

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        FastPlaceModule fastPlace = ModuleManager.getModule(FastPlaceModule.class);

        if (fastPlace != null && fastPlace.isEnabled()) {
            if (itemUseCooldown > (int) fastPlace.delay.getValue()) {
                itemUseCooldown = (int) fastPlace.delay.getValue();
            }
        }
    }
}