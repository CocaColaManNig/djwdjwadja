package com.quantumclient.mixin;

import com.quantumclient.core.Client;
import com.quantumclient.module.modules.misc.NameProtectModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.message.MessageHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MessageHandler.class)
public class MessageHandlerMixin {

    @ModifyVariable(
            method = "onChatMessage",
            at = @At(value = "STORE", target = "Lnet/minecraft/text/Text;"),
            ordinal = 0
    )
    private Text onModifyChatText(Text text) {
        return getReplacedText(text);
    }

    @ModifyVariable(method = "onGameMessage", at = @At("HEAD"), argsOnly = true)
    private Text onModifyGameText(Text text) {
        return getReplacedText(text);
    }

    private Text getReplacedText(Text text) {
        if (text == null) return null;

        MinecraftClient mc = MinecraftClient.getInstance();
        NameProtectModule module = Client.getInstance().getModuleManager().getModule(NameProtectModule.class);

        if (module != null && module.isEnabled() && mc.getSession() != null) {
            String realName = mc.getSession().getUsername();
            String raw = text.getString();

            if (raw.contains(realName)) {
                String fakeName = "§d" + module.fakeName.getText() + "§r";
                return Text.literal(raw.replace(realName, fakeName));
            }
        }
        return text;
    }
}