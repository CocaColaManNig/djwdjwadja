package com.quantumclient.mixin;

import com.quantumclient.core.Client;
import com.quantumclient.module.modules.render.HealthTagsModule;
import com.quantumclient.module.modules.render.NameTagsModule;
import com.quantumclient.util.EntityCapture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {

    @ModifyVariable(method = "renderLabelIfPresent", at = @At("HEAD"), argsOnly = true)
    private Text modifyLabelText(Text text, S state) {
        if (!(state instanceof PlayerEntityRenderState)) return text;

        HealthTagsModule healthMod = Client.getInstance().getModuleManager().getModule(HealthTagsModule.class);
        if (healthMod != null && healthMod.isEnabled()) {
            Entity captured = EntityCapture.get();
            if (captured instanceof LivingEntity living) {
                return healthMod.addHealth(living, text);
            }
        }
        return text;
    }

    @Inject(method = "renderLabelIfPresent", at = @At("HEAD"))
    private void applyScale(S state, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (!(state instanceof PlayerEntityRenderState playerState)) return;

        if (NameTagsModule.get().isEnabled()) {
            playerState.sneaking = false;
        }

        NameTagsModule mod = NameTagsModule.get();
        if (mod != null && mod.isEnabled()) {

            MinecraftClient mc = MinecraftClient.getInstance();
            Entity target = EntityCapture.get();

            if (mc.player == null || target == null) return;

            double distance = mc.player.distanceTo(target);

            float scaleValue = mod.scale.getValueF();

            float finalScale = scaleValue * (float)(distance / 15.0f + 0.8f);

            if (finalScale < 0.8f) finalScale = 0.8f;
            if (finalScale > 8.0f) finalScale = 8.0f;

            float height = state.height + 0.5f;

            matrices.push();

            matrices.translate(0, height, 0);

            matrices.scale(finalScale, finalScale, finalScale);

            matrices.translate(0, -height, 0);
        }
    }
    @Inject(method = "hasLabel", at = @At("HEAD"), cancellable = true)
    private void quantum$alwaysHasLabel(T entity, double squaredDistanceToCamera, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof PlayerEntity && NameTagsModule.get().isEnabled()) {
            cir.setReturnValue(true); // Zmuszamy grę, by uznała, że nametag ma być rysowany
        }
    }
    @Inject(method = "updateRenderState", at = @At("RETURN"))
    private void quantum$onUpdateRenderState(T entity, S state, float tickDelta, CallbackInfo ci) {
        if (entity instanceof PlayerEntity && NameTagsModule.get().isEnabled()) {
            state.sneaking = false;

            if (state.displayName == null) {
                state.displayName = entity.getDisplayName();

                state.nameLabelPos = entity.getAttachments().getPointNullable(
                        net.minecraft.entity.EntityAttachmentType.NAME_TAG, 0, entity.getLerpedYaw(tickDelta)
                );
            }
        }
    }

    @Inject(method = "renderLabelIfPresent", at = @At("RETURN"))
    private void restoreMatrix(S state, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (state instanceof PlayerEntityRenderState && NameTagsModule.get().isEnabled()) {
            matrices.pop();
        }
    }
}