package com.quantumclient.mixin;

import com.quantumclient.module.ModuleManager;
import com.quantumclient.module.modules.movement.NoFallModule;
import com.quantumclient.module.modules.world.ScaffoldModule;
import com.quantumclient.util.IPlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerMoveC2SPacket.class)
public abstract class PlayerMoveC2SPacketMixin implements IPlayerMoveC2SPacket {

    @Shadow @Final @Mutable protected boolean onGround;
    @Shadow @Final @Mutable protected double x;
    @Shadow @Final @Mutable protected double y;
    @Shadow @Final @Mutable protected double z;

    @Override
    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }
    @Override
    public void setX(double x) {
        this.x = x;
    }

    @Override
    public void setY(double y) {
        this.y = y;
    }

    @Override
    public void setZ(double z) {
        this.z = z;
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void onInit(CallbackInfo ci) {
        NoFallModule noFall = ModuleManager.getModule(NoFallModule.class);

        if (noFall != null && noFall.isEnabled()) {
            net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();

            if (mc.player != null && mc.player.fallDistance > 2.0f) {
                this.onGround = true;
            }
        }
    }
    //@ModifyVariable(method = "<init>", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    //private static float modifyYaw(float yaw) {
    //    if (ScaffoldModule.isRotating) {
    //        return ScaffoldModule.fakeYaw;
    //    }
    //    return yaw;
    //}

    // @ModifyVariable(method = "<init>", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    //private static float modifyPitch(float pitch) {
    //    if (ScaffoldModule.isRotating) {
    //        return ScaffoldModule.fakePitch;
    //    }
    //    return pitch;
    //}
}