package com.quantumclient.mixin;

import com.quantumclient.core.Client;
import com.quantumclient.module.modules.render.CameraDistanceModule;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import com.quantumclient.module.ModuleManager;
import com.quantumclient.module.modules.render.FreecamModule;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow
    protected abstract void setPos(double x, double y, double z);

    @ModifyVariable(method = "clipToSpace", at = @At("HEAD"), argsOnly = true)
    private float modifyCameraDistance(float distance) {
        CameraDistanceModule camMod = ModuleManager.getModule(CameraDistanceModule.class);

        if (camMod != null && camMod.isEnabled()) {
            return (float) camMod.distance.getValue();
        }

        return distance;
    }

    @Inject(method = "update", at = @At("RETURN"))
    private void onUpdate(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        FreecamModule freecam = ModuleManager.getModule(FreecamModule.class);
        if (freecam != null && freecam.isEnabled()) {

        }
    }
}