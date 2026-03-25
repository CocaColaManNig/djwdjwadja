package com.quantumclient.mixin;

import com.quantumclient.module.ModuleManager;
import com.quantumclient.module.modules.movement.NoSlowDownModule;
import net.minecraft.block.BlockState;
import net.minecraft.block.SlimeBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlimeBlock.class)
public abstract class SlimeBlockMixin {

    @Inject(method = "onSteppedOn", at = @At("HEAD"), cancellable = true)
    private void onStepped(World world, BlockPos pos, BlockState state, Entity entity, CallbackInfo ci) {
        NoSlowDownModule mod = ModuleManager.getModule(NoSlowDownModule.class);

        if (mod != null && mod.isEnabled() && mod.slime.isEnabled() && entity instanceof PlayerEntity) {
            ci.cancel();
        }
    }
}