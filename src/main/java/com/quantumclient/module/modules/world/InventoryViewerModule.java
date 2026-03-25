package com.quantumclient.module.modules.world;

import com.quantumclient.imgui.ImGuiWrapperScreen;
import com.quantumclient.module.Module;
import imgui.ImGui;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiStyleVar;
import imgui.flag.ImGuiWindowFlags;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryViewerModule extends Module {

    private PlayerEntity targetPlayer = null;
    public float fov = 35f;

    public InventoryViewerModule() {
        super("ItemViewer", "Displays equipped items of the player in your FOV.", Category.WORLD, 0);
    }

    @Override
    public void onUpdate() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        targetPlayer = null;
        double closestDiff = fov;

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || player.isInvisible()) continue;

            double diff = getAngleDiff(player);
            if (diff < closestDiff) {
                closestDiff = diff;
                targetPlayer = player;
            }
        }
    }

    public void renderImGui() {
        if (!this.isEnabled() || targetPlayer == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        boolean isMenuOpen = mc.currentScreen instanceof ImGuiWrapperScreen;

        ImGui.pushStyleColor(ImGuiCol.TitleBgActive, 0.80f, 0.60f, 1.00f, 1.00f);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowRounding, 8.0f);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, 10, 10);

        // Flagi identyczne jak w Server Info
        int windowFlags = ImGuiWindowFlags.NoCollapse | ImGuiWindowFlags.AlwaysAutoResize;

        if (!isMenuOpen) {
            // Ukrywamy tło i pasek gdy menu zamkniete
            windowFlags |= ImGuiWindowFlags.NoTitleBar | ImGuiWindowFlags.NoBackground | ImGuiWindowFlags.NoMove | ImGuiWindowFlags.NoInputs;
        }

        if (ImGui.begin("Inventory Viewer", windowFlags)) {
            ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, "ITEM VIEWER");
            ImGui.separator();

            ImGui.text("Target:");
            ImGui.sameLine();
            ImGui.textColored(1.0f, 1.0f, 1.0f, 1.00f, targetPlayer.getName().getString());

            ImGui.spacing();
            ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, "IMPORTANT ITEMS:");
            ImGui.separator();
            renderImportantItems(targetPlayer);

            ImGui.spacing();
            ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, "EQUIPMENT:");
            ImGui.separator();
            renderItemLine("Main:", targetPlayer.getMainHandStack());
            renderItemLine("Off: ", targetPlayer.getOffHandStack());

            ImGui.spacing();
            ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, "ARMOR:");
            List<ItemStack> armor = new ArrayList<>();
            targetPlayer.getArmorItems().forEach(armor::add);
            for (int i = armor.size() - 1; i >= 0; i--) {
                renderItemLine(getArmorPieceName(i), armor.get(i));
            }

            ImGui.end();
        }
        ImGui.popStyleColor(1);
        ImGui.popStyleVar(2);
    }

    private void renderItemLine(String label, ItemStack stack) {
        if (stack.isEmpty()) return;

        ImGui.text(label);
        ImGui.sameLine();

        String displayName = stack.getName().getString();

        if (stack.hasEnchantments()) {
            ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, displayName);

            stack.getEnchantments().getEnchantments().forEach(enchantment -> {
                String enchantName = enchantment.value().description().getString();
                int level = stack.getEnchantments().getLevel(enchantment);

                ImGui.setCursorPosX(ImGui.getCursorPosX() + 20);
                ImGui.textColored(0.5f, 0.5f, 0.5f, 1.00f, "- " + enchantName + " " + level);
            });
        } else {
            ImGui.textColored(1.0f, 1.0f, 1.0f, 1.0f, displayName);
        }
    }
    private final Map<String, Map<Item, Integer>> playerCache = new HashMap<>();

    private void renderImportantItems(PlayerEntity player) {
        String uuid = player.getUuidAsString();
        playerCache.putIfAbsent(uuid, new HashMap<>());
        Map<Item, Integer> cachedItems = playerCache.get(uuid);

        Item[] toTrack = {
                Items.ENCHANTED_GOLDEN_APPLE, Items.GOLDEN_APPLE,
                Items.ENDER_PEARL, Items.TOTEM_OF_UNDYING,
                Items.END_CRYSTAL, Items.OBSIDIAN
        };

        for (ItemStack stack : player.getHandItems()) {
            if (!stack.isEmpty()) {
                for (Item item : toTrack) {
                    if (stack.getItem() == item) {
                        cachedItems.put(item, stack.getCount());
                    }
                }
            }
        }

        boolean foundAny = false;
        for (Item item : toTrack) {
            if (cachedItems.containsKey(item)) {
                int count = cachedItems.get(item);
                if (count > 0) {
                    ImGui.text(item.getName().getString() + ":");
                    ImGui.sameLine();
                    ImGui.textColored(1.0f, 1.0f, 1.0f, 1.0f, String.valueOf(count));
                    foundAny = true;
                }
            }
        }

        if (!foundAny) {
            ImGui.textColored(0.4f, 0.4f, 0.4f, 1.0f, "No data collected yet...");
        }
    }

    private String getArmorPieceName(int index) {
        return switch (index) {
            case 3 -> "Helm:";
            case 2 -> "Chest:";
            case 1 -> "Legs:";
            case 0 -> "Boots:";
            default -> "Item:";
        };
    }

    private double getAngleDiff(PlayerEntity entity) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Vec3d targetVec = entity.getPos().add(0, entity.getEyeHeight(entity.getPose()), 0).subtract(mc.player.getEyePos());        double yaw = Math.toDegrees(Math.atan2(targetVec.z, targetVec.x)) - 90;
        double pitch = -Math.toDegrees(Math.atan2(targetVec.y, Math.hypot(targetVec.x, targetVec.z)));

        double diffYaw = MathHelper.wrapDegrees(yaw - mc.player.getYaw());
        double diffPitch = MathHelper.wrapDegrees(pitch - mc.player.getPitch());

        return Math.sqrt(diffYaw * diffYaw + diffPitch * diffPitch);
    }
}