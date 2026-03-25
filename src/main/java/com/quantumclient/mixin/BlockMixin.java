package com.quantumclient.mixin;

import com.quantumclient.core.Client;
import com.quantumclient.module.modules.world.XRayModule;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public class BlockMixin {

    @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true)
    private static void onShouldDrawSide(BlockState state, BlockState neighborState, Direction side, CallbackInfoReturnable<Boolean> cir) {

        XRayModule xRay = Client.getInstance().getModuleManager().getModule(XRayModule.class);

        if (xRay != null && xRay.isEnabled()) {
            if (xRay.isBlockVisible(state.getBlock())) {
                if (xRay.isExposedOnly()) {
                    cir.setReturnValue(neighborState.isAir());
                } else {
                    cir.setReturnValue(true);
                }
            } else {
                cir.setReturnValue(false);
            }
        }
    }
}