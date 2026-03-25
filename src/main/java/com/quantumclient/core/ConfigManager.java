package com.quantumclient.core;

import com.google.gson.*;
import com.quantumclient.module.Module;
import com.quantumclient.module.modules.movement.BedrockEscapeModule;
import com.quantumclient.module.modules.render.*;
import com.quantumclient.module.modules.world.AmbienceModule;
import com.quantumclient.settings.BooleanSetting;
import com.quantumclient.settings.NumberSetting;
import com.quantumclient.settings.Setting;
import com.quantumclient.settings.StringSetting;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import javax.sound.sampled.Port;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ConfigManager {
    private final File configDir = new File(MinecraftClient.getInstance().runDirectory, "quantum/configs");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ConfigManager() {
        if (!configDir.exists()) configDir.mkdirs();
    }

    public void saveConfig(String name) {
        JsonObject json = new JsonObject();

        for (Module m : Client.getInstance().getModuleManager().getModules()) {
            JsonObject moduleJson = new JsonObject();
            moduleJson.addProperty("enabled", m.isEnabled());
            moduleJson.addProperty("key", m.getKeyBind());

            JsonObject settingsJson = new JsonObject();

            if (m instanceof AllESPModule esp) {
                settingsJson.addProperty("players", esp.isPlayerEsp());
                settingsJson.addProperty("monsters", esp.isMonsterEsp());
                settingsJson.addProperty("animals", esp.isAnimalEsp());
                settingsJson.addProperty("items", esp.isItemEsp());
                settingsJson.addProperty("pearls", esp.isPearlEsp());
                settingsJson.addProperty("xpBottles", esp.isXpBottleEsp());

                settingsJson.addProperty("lineWidth", esp.getLineWidth());

                settingsJson.addProperty("playerColor", esp.getPlayerColor());
                settingsJson.addProperty("monsterColor", esp.getMonsterColor());
                settingsJson.addProperty("animalColor", esp.getAnimalColor());
                settingsJson.addProperty("itemColor", esp.getItemColor());
                settingsJson.addProperty("pearlColor", esp.getPearlColor());
                settingsJson.addProperty("xpBottleColor", esp.getXpBottleColor());
            }
            else if (m instanceof ChestESPModule chest) {
                settingsJson.addProperty("chestColor", chest.getChestColor());
                settingsJson.addProperty("enderColor", chest.getEnderChestColor());
            }
            else if (m instanceof PortalESPModule portal) {
                settingsJson.addProperty("netherPortalColor", portal.getNetherPortalColor());
                settingsJson.addProperty("endPortalColor", portal.getEndPortalColor());
            }
            else if (m instanceof BedrockEscapeModule bedrock) {
                settingsJson.addProperty("bedrockColor", bedrock.getTargetColor());
            }
            else if (m instanceof ShulkerESPModule shulker) {
                settingsJson.addProperty("shulkerColor", shulker.getShulkerColor());
            }
            else if (m instanceof AmbienceModule ambience) {
                settingsJson.addProperty("ambienceColor", ambience.getSkyColor());
            }
            else if (m instanceof SkeletonESPModule skeleton) {
                settingsJson.addProperty("skeletonColor", skeleton.getSkeletonColor());
            }
            else if (m instanceof BlockESPModule block) {
                settingsJson.addProperty("blockColor", block.getBlockColor());
                settingsJson.addProperty("scanRange", block.getScanRange());
                settingsJson.addProperty("showPlaced", block.isShowPlaced());

                StringBuilder blockList = new StringBuilder();
                for (Block b : block.getSelectedBlocks()) {
                    blockList.append(Registries.BLOCK.getId(b).toString()).append(",");
                }
                settingsJson.addProperty("selectedBlocks", blockList.toString());
            }
            else {
                for (Setting s : m.getSettings()) {
                    if (s instanceof BooleanSetting b) settingsJson.addProperty(s.name, b.isEnabled());
                    else if (s instanceof NumberSetting n) settingsJson.addProperty(s.name, n.getValue());
                    else if (s instanceof StringSetting e) settingsJson.addProperty(s.name, e.getText());

                }
            }

            moduleJson.add("settings", settingsJson);
            json.add(m.getName(), moduleJson);
        }

        File file = new File(configDir, name + ".json");
        try (Writer writer = new FileWriter(file)) {
            gson.toJson(json, writer);
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void loadConfig(String name) {
        File file = new File(configDir, name + ".json");
        if (!file.exists()) return;

        try (Reader reader = new FileReader(file)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();

            for (Module m : Client.getInstance().getModuleManager().getModules()) {
                if (!json.has(m.getName())) continue;

                JsonObject moduleJson = json.getAsJsonObject(m.getName());

                boolean shouldBeEnabled = moduleJson.get("enabled").getAsBoolean();
                if (m.isEnabled() != shouldBeEnabled) m.toggle();
                if (moduleJson.has("key")) m.setKeyBind(moduleJson.get("key").getAsInt());

                if (moduleJson.has("settings")) {
                    JsonObject sJson = moduleJson.getAsJsonObject("settings");

                    if (m instanceof AllESPModule esp) {
                        if (sJson.has("players")) esp.setPlayerEsp(sJson.get("players").getAsBoolean());
                        if (sJson.has("monsters")) esp.setMonsterEsp(sJson.get("monsters").getAsBoolean());
                        if (sJson.has("animals")) esp.setAnimalEsp(sJson.get("animals").getAsBoolean());
                        if (sJson.has("items")) esp.setItemEsp(sJson.get("items").getAsBoolean());
                        if (sJson.has("pearls")) esp.setPearlEsp(sJson.get("pearls").getAsBoolean());
                        if (sJson.has("xpBottles")) esp.setXpBottleEsp(sJson.get("xpBottles").getAsBoolean());

                        if (sJson.has("lineWidth")) esp.setLineWidth(sJson.get("lineWidth").getAsFloat());
                        if (sJson.has("playerColor")) esp.setPlayerColor(sJson.get("playerColor").getAsInt());
                        if (sJson.has("monsterColor")) esp.setMonsterColor(sJson.get("monsterColor").getAsInt());
                        if (sJson.has("animalColor")) esp.setAnimalColor(sJson.get("animalColor").getAsInt());
                        if (sJson.has("itemColor")) esp.setItemColor(sJson.get("itemColor").getAsInt());
                        if (sJson.has("pearlColor")) esp.setPearlColor(sJson.get("pearlColor").getAsInt());
                        if (sJson.has("xpBottleColor")) esp.setXpBottleColor(sJson.get("xpBottleColor").getAsInt());
                    }
                    else if (m instanceof BedrockEscapeModule bedrock) {
                        if (sJson.has("bedrockColor")) bedrock.setTargetColor(sJson.get("bedrockColor").getAsInt());
                    }
                    else if (m instanceof SkeletonESPModule skeleton) {
                        if (sJson.has("skeletonColor")) skeleton.setSkeletonColor(sJson.get("skeletonColor").getAsInt());
                    }
                    else if (m instanceof ShulkerESPModule shulker) {
                        if (sJson.has("shulkerColor")) shulker.setShulkerColor(sJson.get("shulkerColor").getAsInt());
                    }
                    else if (m instanceof AmbienceModule ambience) {
                        if (sJson.has("ambienceColor")) ambience.setSkyColor(sJson.get("ambienceColor").getAsInt());
                    }
                    else if (m instanceof ChestESPModule chest) {
                        if (sJson.has("chestColor")) chest.setChestColor(sJson.get("chestColor").getAsInt());
                        if (sJson.has("enderColor")) chest.setEnderChestColor(sJson.get("enderColor").getAsInt());
                    }
                    else if (m instanceof PortalESPModule portal) {
                        if (sJson.has("netherPortalColor")) portal.setNetherColor(sJson.get("netherPortalColor").getAsInt());
                        if (sJson.has("endPortalColor")) portal.setEndColor(sJson.get("endPortalColor").getAsInt());
                    }
                    else if (m instanceof BlockESPModule block) {
                        if (sJson.has("blockColor")) block.setBlockColor(sJson.get("blockColor").getAsInt());
                        if (sJson.has("scanRange")) block.setScanRange(sJson.get("scanRange").getAsInt());
                        if (sJson.has("showPlaced")) block.setShowPlaced(sJson.get("showPlaced").getAsBoolean());

                        if (sJson.has("selectedBlocks")) {
                            block.getSelectedBlocks().clear();
                            String[] blockIds = sJson.get("selectedBlocks").getAsString().split(",");
                            for (String id : blockIds) {
                                if (id.isEmpty()) continue;
                                block.getSelectedBlocks().add(Registries.BLOCK.get(Identifier.of(id)));
                            }
                        }
                    }
                    for (Setting s : m.getSettings()) {
                        if (sJson.has(s.name)) {
                            if (s instanceof BooleanSetting b) b.setEnabled(sJson.get(s.name).getAsBoolean());
                            else if (s instanceof NumberSetting n) n.setValue(sJson.get(s.name).getAsFloat());
                            else if (s instanceof StringSetting e) e.setText((sJson.get(s.name).getAsString()));
                        }
                    }
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void deleteConfig(String name) {
        File file = new File(configDir, name + ".json");
        if (file.exists()) file.delete();
    }

    public List<String> getAvailableConfigs() {
        List<String> configs = new ArrayList<>();
        File[] files = configDir.listFiles((dir, fileName) -> fileName.endsWith(".json"));
        if (files != null) {
            for (File f : files) configs.add(f.getName().replace(".json", ""));
        }
        return configs;
    }
}