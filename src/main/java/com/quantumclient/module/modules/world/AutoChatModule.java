package com.quantumclient.module.modules.world;

import com.quantumclient.module.Module;
import com.quantumclient.event.listeners.TickListener;
import com.quantumclient.settings.*;
import net.minecraft.client.MinecraftClient;
import java.util.Random;

public class AutoChatModule extends Module implements TickListener {

    private final ModeSetting mode = new ModeSetting("Action", "Spam", "Spam", "TrashTalk", "JoinGreet", "GG");
    private final StringSetting customMessage = new StringSetting("Message", "QuantumClient on top!");

    private final BooleanSetting antiSpam = new BooleanSetting("AntiSpam Bypass [Not Working]", false);
    private final NumberSetting delay = new NumberSetting("Delay (s)", 0.1, 10.0, 3.0, 0.5);

    private int ticksPassed = 0;
    private final Random random = new Random();

    private final String[] trashTalkMessages = {
            "L",
            "Sit dog",
            "Imagine being this bad",
            "I own you",
            "Go back to the lobby",
            "Nice reach, oh wait, you just missed",
            "Is your monitor even on?",
            "My grandma clicks faster than you",
            "Bark more dog",
            "Try getting better",
            "Why u so bad",
            "You suck asf"
    };

    public AutoChatModule() {
        super("AutoChat", "Automated chat actions.", Category.WORLD, 0);
        addSetting(mode);
        addSetting(customMessage);
        addSetting(antiSpam);
        addSetting(delay);
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onTick() {
        if (mc.player == null) return;

        String currentMode = mode.getMode();

        switch (currentMode) {
            case "Spam":
                handleChat(customMessage.getText());
                break;
            case "TrashTalk":
                handleTrashTalk();
                break;
            case "GG":
                break;
            case "JoinGreet":
                break;
        }
    }

    private void handleTrashTalk() {
        ticksPassed++;
        if (ticksPassed >= delay.getValue() * 20) {
            String randomMsg = trashTalkMessages[random.nextInt(trashTalkMessages.length)];
            sendFinalMessage(randomMsg);
            ticksPassed = 0;
        }
    }

    private void handleChat(String baseMsg) {
        ticksPassed++;
        if (ticksPassed >= delay.getValue() * 20) {
            sendFinalMessage(baseMsg);
            ticksPassed = 0;
        }
    }

    private void sendFinalMessage(String msg) {
        String finalMsg = msg;

        if (antiSpam.isEnabled()) {
            finalMsg += " [" + random.nextInt(9999) + "]";
        }

        if (mc.player.networkHandler != null) {
            mc.player.networkHandler.sendChatMessage(finalMsg);
        }
    }
}