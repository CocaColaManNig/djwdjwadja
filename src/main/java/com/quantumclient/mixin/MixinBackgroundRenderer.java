package com.quantumclient.mixin;

import com.quantumclient.module.ModuleManager;
import com.quantumclient.module.modules.world.AmbienceModule;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public class MixinBackgroundRenderer {

    @Inject(method = "getFogColor", at = @At("HEAD"), cancellable = true)
    private static void onGetFogColor(Camera camera, float tickDelta, ClientWorld world, int clampedViewDistance, float skyDarkness, CallbackInfoReturnable<Vector4f> info) {
        AmbienceModule mod = ModuleManager.getModule(AmbienceModule.class);

        if (mod != null && mod.isEnabled()) {
            int color = mod.getSkyColor();

            float r = ((color >> 16) & 0xFF) / 255.0f;
            float g = ((color >> 8) & 0xFF) / 255.0f;
            float b = (color & 0xFF) / 255.0f;

            info.setReturnValue(new Vector4f(r, g, b, 1.0f));
        }
    }
}