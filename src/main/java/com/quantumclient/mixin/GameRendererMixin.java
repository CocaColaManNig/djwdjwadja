package com.quantumclient.mixin;

import com.quantumclient.core.Client;
import com.quantumclient.module.ModuleManager;
import com.quantumclient.module.modules.render.FreecamModule;
import com.quantumclient.module.modules.render.NoHurtCamModule;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "renderWorld", at = @At("RETURN"))
    private void onRenderWorld(RenderTickCounter tickCounter, CallbackInfo ci) {
        FreecamModule freecam = ModuleManager.getModule(FreecamModule.class);
        if (freecam != null && freecam.isEnabled()) {
            freecam.onRender(new MatrixStack());
        }
    }
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void onTiltViewWhenHurt(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        NoHurtCamModule noHurtCam = Client.getInstance().getModuleManager().getModule(NoHurtCamModule.class);

        if (noHurtCam != null && noHurtCam.isEnabled()) {
            ci.cancel();
        }
    }

}