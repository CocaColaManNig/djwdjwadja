package com.quantumclient.mixin;

import com.quantumclient.core.Client;
import com.quantumclient.imgui.ImGuiIntegration;
import com.quantumclient.module.modules.world.AutoReconnectModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;

@Mixin(DisconnectedScreen.class)
public abstract class DisconnectedScreenMixin extends Screen {

    @Unique
    private int timeDown = -1;

    protected DisconnectedScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        com.quantumclient.util.TickRateManager.reset();
        AutoReconnectModule mod = Client.getInstance().getModuleManager().getModule(AutoReconnectModule.class);
        if (mod != null && mod.isEnabled()) {
            this.timeDown = (int) (mod.getWaitTime() * 20);

            if (this.client != null && this.client.getCurrentServerEntry() != null) {
                AutoReconnectModule.lastServer = this.client.getCurrentServerEntry();
            }

            ImGuiIntegration.addNotification(
                    "AutoReconnect",
                    "Rejoining to server...",
                    com.quantumclient.notification.Notification.Type.INFO
            );
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (this.timeDown > 0) {
            this.timeDown--;

            if (this.timeDown == 0 && this.client != null) {
                this.timeDown = -1;

                net.minecraft.client.network.ServerInfo serverToJoin = AutoReconnectModule.lastServer;
                if (serverToJoin != null) {
                    ImGuiIntegration.addNotification(
                            "AutoReconnect",
                            "Rejoined successfully!",
                            com.quantumclient.notification.Notification.Type.SUCCESS
                    );

                    ConnectScreen.connect(this, this.client, ServerAddress.parse(serverToJoin.address), serverToJoin, false, null);
                }
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        AutoReconnectModule mod = Client.getInstance().getModuleManager().getModule(AutoReconnectModule.class);
        if (mod != null && mod.isEnabled() && this.timeDown >= 0) {
            String text = "§d[Quantum] §fRejoining in §e" + (this.timeDown / 20) + "s...";
            context.drawCenteredTextWithShadow(this.textRenderer, text, this.width / 2, this.height - 60, 0xFFFFFF);
        }
    }
}