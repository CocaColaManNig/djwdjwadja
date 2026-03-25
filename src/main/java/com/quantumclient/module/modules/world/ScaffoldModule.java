package com.quantumclient.module.modules.world;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import com.quantumclient.util.RotationUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class ScaffoldModule extends Module {
    public static boolean isRotating = false;
    public static float fakeYaw, fakePitch;
    public static BlockData currentData = null; // Przechowujemy dane dla Mixinu

    private final NumberSetting delay = new NumberSetting("Delay Ticks", 0, 5, 1, 1);
    private final BooleanSetting tower = new BooleanSetting("Tower", true);
    public static int placeDelay = 0;
    public static int rotationTicks = 0;
    public int placeTimer = 0;
    private int sneakTimer = 0;
    private boolean shouldSneak = false;

    public ScaffoldModule() {
        super("Scaffold", "Packet-Synced Scaffold", Category.WORLD, 0);
        addSettings(delay, tower);
    }

    MinecraftClient mc = MinecraftClient.getInstance();

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        BlockPos targetPos = mc.player.getBlockPos().down();

        if (!mc.world.getBlockState(targetPos).isReplaceable()) {
            isRotating = false;
            currentData = null;
            shouldSneak = false;
            return;
        }

        currentData = getBlockData(targetPos);
        if (currentData == null) return;

        // 🔥 ROTATIONS
        float[] rots = RotationUtils.getPlaceRotations(currentData.pos, currentData.side);
        fakeYaw = rots[0];
        fakePitch = rots[1];
        isRotating = true;

        // 🔥 EDGE DETECTION (KLUCZ DO GRIM)
        boolean isAirBelow = mc.world.getBlockState(mc.player.getBlockPos().down()).isAir();

        if (isAirBelow) {
            sneakTimer++;
            if (sneakTimer > 2) {
                shouldSneak = true;
            }
        } else {
            sneakTimer = 0;
            shouldSneak = false;
        }

        // 🔥 SNEAK APPLY
        mc.options.sneakKey.setPressed(shouldSneak);

        // 🔥 TIMER (LOSOWY)
        placeTimer++;
    }

    private BlockData getBlockData(BlockPos pos) {
        for (Direction side : Direction.values()) {
            BlockPos neighbor = pos.offset(side);
            if (!mc.world.getBlockState(neighbor).isAir()) {
                return new BlockData(neighbor, side.getOpposite());
            }
        }
        return null;
    }

    public static int findBlockSlot() {
        net.minecraft.client.MinecraftClient minecraft = net.minecraft.client.MinecraftClient.getInstance();
        if (minecraft.player == null) return -1;

        for (int i = 0; i < 9; i++) {
            if (minecraft.player.getInventory().getStack(i).getItem() instanceof net.minecraft.item.BlockItem) {
                return i;
            }
        }
        return -1;
    }

    public record BlockData(BlockPos pos, Direction side) {}

    @Override
    public void onDisable() { isRotating = false; currentData = null; rotationTicks = 0;
        placeDelay = 0; }
}