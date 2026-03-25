package com.quantumclient.mixin;

import com.quantumclient.core.Client;
import com.quantumclient.module.ModuleManager;
import com.quantumclient.module.modules.combat.StrafeModule;
import com.quantumclient.module.modules.movement.ClickTPModule;
import com.quantumclient.module.modules.render.BreadcrumbsModule;
import com.quantumclient.module.modules.render.FreecamModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.render.WorldRenderer.class)
public class WorldRendererMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void onRenderHead(CallbackInfo ci) {
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void onRender(CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        Camera camera = mc.gameRenderer.getCamera();
        Vec3d cameraPos = camera.getPos();

        MatrixStack matrices = new MatrixStack();

        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0F));

        FreecamModule freecam = ModuleManager.getModule(FreecamModule.class);
        if (freecam != null && freecam.isEnabled()) {
            freecam.onRender(matrices);
        }

        ClickTPModule clickTP = ModuleManager.getModule(ClickTPModule.class);
        if (clickTP != null && clickTP.isEnabled()) {
            clickTP.onRender(matrices, cameraPos);
        }
        BreadcrumbsModule breadcrumbsModule = ModuleManager.getModule(BreadcrumbsModule.class);
        if(breadcrumbsModule != null && breadcrumbsModule.isEnabled()) {
            breadcrumbsModule.onRender(matrices, cameraPos);
        }
        StrafeModule strafe = ModuleManager.getModule(StrafeModule.class);
        if(strafe != null && strafe.isEnabled()) {
            strafe.onRender(matrices, cameraPos);
        }
    }
}