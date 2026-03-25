package com.quantumclient.module.modules.combat;

import com.quantumclient.module.Module;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Box;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import java.util.Comparator;
import java.util.stream.StreamSupport;

public class CrystalAuraModule extends Module {

    protected MinecraftClient mc = MinecraftClient.getInstance();

    private final NumberSetting range = new NumberSetting("Range", 1.0, 6.0, 4.5, 0.1);
    private final NumberSetting breakDelay = new NumberSetting("Break Delay (ms)", 0, 5000, 1000, 10);
    private final NumberSetting placeDelay = new NumberSetting("Place Delay (ms)", 0, 5000, 1000, 10);

    private final BooleanSetting autoPlace = new BooleanSetting("Auto Place", true);
    private final BooleanSetting autoBreak = new BooleanSetting("Auto Break", true);
    private final BooleanSetting autoSwitch = new BooleanSetting("Auto Switch", true);

    private long lastBreakTime = 0;
    private long lastPlaceTime = 0;

    public CrystalAuraModule() {
        super("CrystalAura", "Advanced system of PVP, places, breakes, automaticly crystals for you.", Category.COMBAT, 0);
        addSettings(range, breakDelay, placeDelay, autoPlace, autoBreak, autoSwitch);
    }

    @Override
    public void onEnable() {
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (this.isEnabled()) this.onTick();
        });
        super.onEnable();
    }

    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        long currentTime = System.currentTimeMillis();

        if (autoBreak.isEnabled() || mc.options.attackKey.isPressed()) {
            EndCrystalEntity crystal = getNearestCrystal();
            if (crystal != null) {
                if (currentTime - lastBreakTime >= breakDelay.getValue()) {
                    mc.interactionManager.attackEntity(mc.player, crystal);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    lastBreakTime = currentTime;
                }
            }
        }

        if (autoPlace.isEnabled()) {
            if (currentTime - lastPlaceTime >= placeDelay.getValue()) {
                BlockPos placePos = findAllNearbyPlacePos();

                if (placePos != null) {
                    // Obsługa Auto Switch
                    if (!isHoldingCrystal() && autoSwitch.isEnabled()) {
                        int slot = findCrystalInHotbar();
                        if (slot != -1) {
                            mc.player.getInventory().selectedSlot = slot;
                            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
                        }
                    }

                    if (isHoldingCrystal()) {
                        performPlace(placePos);
                        lastPlaceTime = currentTime;
                    }
                }
            }
        }
    }

    private void performPlace(BlockPos pos) {
        Vec3d hitVec = new Vec3d(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
        BlockHitResult hitResult = new BlockHitResult(hitVec, Direction.UP, pos, false);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private BlockPos findAllNearbyPlacePos() {
        BlockPos playerPos = mc.player.getBlockPos();
        double r = range.getValue();
        int ir = (int) Math.ceil(r);

        for (BlockPos pos : BlockPos.iterate(playerPos.add(-ir, -ir, -ir), playerPos.add(ir, ir, ir))) {
            if (mc.player.squaredDistanceTo(pos.toCenterPos()) > r * r) continue;
            if (canPlaceCrystal(pos)) return pos.toImmutable();
        }
        return null;
    }

    private boolean canPlaceCrystal(BlockPos pos) {
        if (!mc.world.getBlockState(pos).isOf(Blocks.OBSIDIAN) && !mc.world.getBlockState(pos).isOf(Blocks.BEDROCK))
            return false;

        BlockPos up1 = pos.up();
        BlockPos up2 = pos.up(2);
        if (!mc.world.isAir(up1) || !mc.world.isAir(up2)) return false;

        Box crystalBox = new Box(up1.getX(), up1.getY(), up1.getZ(), up1.getX() + 1, up1.getY() + 2, up1.getZ() + 1);
        if (!mc.world.getEntitiesByClass(EndCrystalEntity.class, crystalBox, e -> true).isEmpty()) return false;

        return mc.world.getOtherEntities(null, crystalBox).isEmpty();
    }

    private EndCrystalEntity getNearestCrystal() {
        return StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e instanceof EndCrystalEntity)
                .map(e -> (EndCrystalEntity) e)
                .filter(e -> mc.player.distanceTo(e) <= (float) range.getValue())
                .min(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .orElse(null);
    }

    private int findCrystalInHotbar() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.END_CRYSTAL)) return i;
        }
        return -1;
    }

    private boolean isHoldingCrystal() {
        return mc.player.getMainHandStack().isOf(Items.END_CRYSTAL) || mc.player.getOffHandStack().isOf(Items.END_CRYSTAL);
    }
}