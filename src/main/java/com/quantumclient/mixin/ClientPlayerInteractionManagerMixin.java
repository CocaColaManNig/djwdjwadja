package com.quantumclient.mixin;

import com.quantumclient.core.Client;
import com.quantumclient.module.ModuleManager;
import com.quantumclient.module.modules.render.AttackTrailModule;
import com.quantumclient.module.modules.world.AutoToolModule;
import com.quantumclient.module.modules.world.FastBreakModule;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin {

    @Shadow private int blockBreakingCooldown;
    @Shadow private float currentBreakingProgress;

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        FastBreakModule fastBreak = ModuleManager.getModule(FastBreakModule.class);
        if (fastBreak != null && fastBreak.isEnabled()) {
            this.blockBreakingCooldown = 0;
        }
    }

    @Inject(method = "updateBlockBreakingProgress", at = @At("HEAD"))
    private void onUpdateBlockBreakingProgress(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        FastBreakModule fastBreak = ModuleManager.getModule(FastBreakModule.class);
        if (fastBreak != null && fastBreak.isEnabled()) {
            fastBreak.onBreakProgress(pos, direction, this.currentBreakingProgress);
        }
    }
    @Inject(method = "attackBlock", at = @At("HEAD"))
    private void onAttackBlock(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        AutoToolModule autoTool = Client.getInstance().getModuleManager().getModule(AutoToolModule.class);

        if (autoTool != null && autoTool.isEnabled()) {
            autoTool.onAttackBlock();
        }
    }
    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void onAttackEntity(PlayerEntity player, Entity target, CallbackInfo ci) {
        if (player.getWorld().isClient) {
            AttackTrailModule trail = ModuleManager.getModule(AttackTrailModule.class);

            if (trail != null && trail.isEnabled()) {
                trail.onAttack(target);
            }
        }
    }
}