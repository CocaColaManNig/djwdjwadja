package com.quantumclient.mixin;

import com.quantumclient.core.Client;
import com.quantumclient.module.modules.misc.NameProtectModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Text.class)
public interface NameProtectMixin {

    @ModifyVariable(method = "literal(Ljava/lang/String;)Lnet/minecraft/text/MutableText;", at = @At("HEAD"), argsOnly = true)
    private static String onLiteral(String text) {
        if (text == null || text.isEmpty()) return text;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getSession() == null) return text;

        NameProtectModule module = Client.getInstance().getModuleManager().getModule(NameProtectModule.class);

        if (module != null && module.isEnabled()) {
            String realName = mc.getSession().getUsername();

            if (text.contains(realName)) {
                String fakeName = module.fakeName.getText();
                return text.replace(realName, "§d" + fakeName + "§r");
            }
        }

        return text;
    }
}