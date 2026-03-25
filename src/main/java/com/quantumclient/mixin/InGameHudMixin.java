package com.quantumclient.mixin;

import com.quantumclient.core.Client;
import com.quantumclient.imgui.ImGuiIntegration;
import com.quantumclient.module.ModuleManager;
import com.quantumclient.module.modules.misc.ArmorHUDModule;
import com.quantumclient.module.modules.render.NoOverlayModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        ImGuiIntegration.getInstance().render();

        ArmorHUDModule armorHUD = Client.getInstance().getModuleManager().getModule(ArmorHUDModule.class);
        if (armorHUD != null && armorHUD.isEnabled()) {
            armorHUD.onRender2D(context, tickCounter.getTickDelta(false));
        }
    }
    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true)
    private void onRenderOverlay(DrawContext context, net.minecraft.util.Identifier texture, float opacity, CallbackInfo ci) {
        var module = com.quantumclient.module.ModuleManager.getModule(com.quantumclient.module.modules.render.NoOverlayModule.class);

        if (module != null && module.isEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderSpyglassOverlay", at = @At("HEAD"), cancellable = true)
    private void onRenderSpyglass(DrawContext context, float scale, CallbackInfo ci) {
        if (ModuleManager.getModule(NoOverlayModule.class).isEnabled()) {
            ci.cancel();
        }
    }
}