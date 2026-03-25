package com.quantumclient.mixin;

import com.quantumclient.core.Client;
import com.quantumclient.module.ModuleManager;
import com.quantumclient.module.modules.combat.AntiAimModule;
import com.quantumclient.module.modules.combat.ArrowDmgModule;
import com.quantumclient.module.modules.movement.NoSlowDownModule;
import com.quantumclient.module.modules.world.ScaffoldModule;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {

    @Shadow private float prevNauseaIntensity;
    @Shadow private float nauseaIntensity;

    private float originalYaw;
    private float originalPitch;
    private final Random random = new Random();

    @Inject(method = "clearActiveItem", at = @At("HEAD"))
    private void onClearActiveItem(CallbackInfo info) {
        ArrowDmgModule arrowDmg = ModuleManager.getModule(ArrowDmgModule.class);
        if (arrowDmg != null && arrowDmg.isEnabled()) {
            arrowDmg.onShoot();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        var antiWobble = ModuleManager.getModule(com.quantumclient.module.modules.render.AntiWobbleModule.class);
        if (antiWobble != null && antiWobble.isEnabled()) {
            this.nauseaIntensity = 0.0f;
            this.prevNauseaIntensity = 0.0f;
            ((ClientPlayerEntity)(Object)this).resetPortalCooldown();
        }
    }

    @Inject(method = "tickMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"), cancellable = true)
    private void onTickMovement(CallbackInfo ci) {
        NoSlowDownModule mod = ModuleManager.getModule(NoSlowDownModule.class);
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;

        if (mod != null && mod.isEnabled() && mod.items.isEnabled() && player.isUsingItem()) {
            player.input.movementForward /= 0.2f;
            player.input.movementSideways /= 0.2f;
        }
    }

    @Inject(method = "sendMovementPackets", at = @At("HEAD"))
    private void onSendMovementPacketsHead(CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        AntiAimModule antiAim = Client.getInstance().getModuleManager().getModule(AntiAimModule.class);

        // Zapisujemy oryginalną rotację, aby przywrócić ją po wysłaniu pakietu (Silent Rotation)
        this.originalYaw = player.getYaw();
        this.originalPitch = player.getPitch();

        // 1. Priorytet dla Scaffolda (musi nadpisywać wszystko inne)
        if (ScaffoldModule.isRotating) {
            // GRIM BYPASS: Dodajemy bardzo mały, losowy "jitter" do rotacji (0.001 - 0.01)
            // Dzięki temu każdy pakiet wysłany do Grim AC jest minimalnie inny, co symuluje drgania ręki
            float jitterYaw = (random.nextFloat() - 0.5f) * 1.5f;
            float jitterPitch = (random.nextFloat() - 0.5f) * 1.5f;

            player.setYaw(ScaffoldModule.fakeYaw + jitterYaw);
            player.setPitch(ScaffoldModule.fakePitch + jitterPitch);
        }
        // 2. Jeśli Scaffold nie działa, sprawdzamy AntiAim
        else if (antiAim != null && antiAim.isEnabled()) {
            player.setYaw(antiAim.getNewYaw(this.originalYaw));
            player.setPitch(antiAim.getNewPitch(this.originalPitch));
        }
    }

    @Inject(method = "sendMovementPackets", at = @At("RETURN"))
    private void onSendMovementPacketsReturn(CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;

        // Przywracamy wizualną rotację gracza, aby klient "nie patrzył" tam, gdzie wysyła pakiety
        player.setYaw(this.originalYaw);
        player.setPitch(this.originalPitch);
    }
}