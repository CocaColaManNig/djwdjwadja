package com.quantumclient.module.modules.world;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

public class XRayModule extends Module {

    private final BooleanSetting exposedOnly = new BooleanSetting("Exposed Only", false);

    private final List<Block> selectedBlocks = new ArrayList<>();

    public XRayModule() {
        super("X-Ray", "See ores through walls.", Category.WORLD, 0);
        addSetting(exposedOnly);

        selectedBlocks.add(Blocks.DIAMOND_ORE);
        selectedBlocks.add(Blocks.DEEPSLATE_DIAMOND_ORE);
        selectedBlocks.add(Blocks.ANCIENT_DEBRIS);
        selectedBlocks.add(Blocks.CHEST);
    }

    public List<Block> getSelectedBlocks() {
        return selectedBlocks;
    }

    public boolean isBlockVisible(Block block) {
        return selectedBlocks.contains(block);
    }

    public boolean isExposedOnly() {
        return exposedOnly.isEnabled();
    }

    @Override
    public void onEnable() {
        if (MinecraftClient.getInstance().worldRenderer != null)
            MinecraftClient.getInstance().worldRenderer.reload();
    }

    @Override
    public void onDisable() {
        if (MinecraftClient.getInstance().worldRenderer != null)
            MinecraftClient.getInstance().worldRenderer.reload();
    }
}