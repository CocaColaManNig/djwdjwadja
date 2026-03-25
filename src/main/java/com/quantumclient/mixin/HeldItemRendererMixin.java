package com.quantumclient.mixin;

import com.quantumclient.core.Client;
import com.quantumclient.module.modules.render.ViewmodelModule;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    @Inject(method = "renderFirstPersonItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;push()V", shift = At.Shift.AFTER))
    private void quantum$applyViewmodel(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack stack, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        ViewmodelModule module = Client.getInstance().getModuleManager().getModule(ViewmodelModule.class);

        if (module != null && module.isEnabled()) {
            float handSign = (hand == Hand.MAIN_HAND) ? 1.0f : -1.0f;

            // Pozycja (dzielimy przez 100, żeby suwaki były intuicyjne)
            matrices.translate((module.posX.getValue() / 100.0f) * handSign, module.posY.getValue() / 100.0f, module.posZ.getValue() / 100.0f);

            // Rotacja
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float)module.rotX.getValue()));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)module.rotY.getValue()));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)module.rotZ.getValue()));

            // Skala
            float s = (float)module.scale.getValue();
            matrices.scale(s, s, s);
        }
    }

    // Blokada animacji zamiany przedmiotów (Item Swap) - to jest OP dla wyglądu!
    @Inject(method = "updateHeldItems", at = @At("TAIL"))
    private void quantum$lockEquipProgress(CallbackInfo ci) {
        ViewmodelModule module = Client.getInstance().getModuleManager().getModule(ViewmodelModule.class);
        if (module != null && module.isEnabled()) {
            // Te pola trzeba dodać jako @Shadow jeśli chcesz ich używać,
            // ale na razie sprawdźmy czy główny mixin działa.
        }
    }
}