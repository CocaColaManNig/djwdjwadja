package com.quantumclient.imgui;

import com.quantumclient.core.ConfigManager;
import com.quantumclient.event.listeners.RenderListener;
import com.quantumclient.module.modules.misc.*;
import com.quantumclient.module.modules.movement.BedrockEscapeModule;
import com.quantumclient.module.modules.render.*;
import com.quantumclient.module.modules.world.AmbienceModule;
import com.quantumclient.module.modules.world.InventoryViewerModule;
import com.quantumclient.module.modules.world.TimeDetectorModule;
import com.quantumclient.module.modules.world.XRayModule;
import com.quantumclient.notification.Notification;
import com.quantumclient.settings.NumberSetting;
import imgui.ImDrawList;
import imgui.ImFont;
import imgui.ImFontConfig;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.flag.*;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import imgui.ImVec2;
import imgui.type.ImString;

import com.quantumclient.QuantumClientClient;
import com.quantumclient.core.Client;
import com.quantumclient.module.Module;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;

import net.minecraft.util.Arm;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.quantumclient.module.modules.movement.FlightModule;

import javax.sound.sampled.Port;

public class ImGuiIntegration {

    private static ImGuiIntegration instance;

    private final ImGuiImplGlfw imGuiGlfw = new ImGuiImplGlfw();
    private final ImGuiImplGl3 imGuiGl3 = new ImGuiImplGl3();

    private boolean showFPS = true;
    private boolean animations = true;
    private float guiScale = 1.0f;

    private boolean initialized = false;
    private boolean screenActive = false;
    private int currentTab = 0;

    private List<String> configs = new ArrayList<>();
    private int selectedConfigIndex = -1;
    private ImString configName = new ImString("", 64);
    private ConfigManager configManager = new ConfigManager();
    private final java.util.List<com.quantumclient.notification.Notification> notifications = new java.util.concurrent.CopyOnWriteArrayList<>();
    private ESPSettingsScreen espSettings = ESPSettingsScreen.getInstance();
    private boolean isRendering = false;

    private ImFont mainFont;
    private ImFont logoFont;

    private List<Particle> particles = new ArrayList<>();
    private long lastParticleTime = 0;
    private final java.util.Map<String, Long> hoverTimers = new java.util.HashMap<>();

    private float baseWindowWidth = 900;
    private float baseWindowHeight = 600;
    private float baseLeftPanelWidth = 220;

    private float windowWidth;
    private float windowHeight;
    private float leftPanelWidth;
    private float rightPanelWidth;

    private boolean dragging = false;
    private float dragStartX, dragStartY;
    private float windowPosX, windowPosY;

    private String[] tabNames = {"COMBAT", "VISUALS", "MOVEMENT", "WORLD", "MISC", "CONFIGS"};

    private float[] tabHoverAnim = new float[6];
    private float[] tabSelectAnim = new float[6];
    private float[] checkboxAnim = new float[1000];
    private float[] checkboxScaleAnim = new float[1000];
    private float[] checkboxHoverAnim = new float[1000];
    private float[] sliderHoverAnim = new float[10];
    private long lastFrameTime = System.currentTimeMillis();

    private Module bindingModule = null;
    private long bindingStartTime = 0;

    private ImGuiIntegration() {
        espSettings = ESPSettingsScreen.getInstance();
        espSettings.setImgui(this);
    }

    public static ImGuiIntegration getInstance() {
        if (instance == null) {
            instance = new ImGuiIntegration();
        }
        return instance;
    }

    public void setScreenActive(boolean active) {
        this.screenActive = active;
    }

    public boolean isScreenActive() {
        return screenActive;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public void initialize(long windowHandle) {
        if (initialized) return;

        try {
            ImGui.createContext();

            ImGuiIO io = ImGui.getIO();
            io.setConfigWindowsMoveFromTitleBarOnly(false);
            io.setIniFilename(null);

            ImFontConfig mainFontConfig = new ImFontConfig();
            mainFontConfig.setSizePixels(16 * guiScale);
            mainFontConfig.setRasterizerMultiply(1.0f);
            mainFontConfig.setPixelSnapH(true);
            mainFontConfig.setMergeMode(false);

            String mainFontPath = "C:\\Windows\\Fonts\\segoeuib.ttf";
            if (java.nio.file.Files.exists(java.nio.file.Paths.get(mainFontPath))) {
                mainFont = io.getFonts().addFontFromFileTTF(mainFontPath, 16 * guiScale, mainFontConfig);
                System.out.println("QuantumClient | Successfully loaded main font: " + mainFontPath);
            } else {
                String fallbackPath = "C:\\Windows\\Fonts\\segoeui.ttf";
                if (java.nio.file.Files.exists(java.nio.file.Paths.get(fallbackPath))) {
                    mainFont = io.getFonts().addFontFromFileTTF(fallbackPath, 16 * guiScale, mainFontConfig);
                    System.out.println("QuantumClient | Successfully loaded font FallBack: " + fallbackPath);
                } else {
                    mainFont = io.getFonts().addFontDefault();
                    System.out.println("QuantumClient | Failed loading main font, using default font.");
                }
            }
            this.configManager = new ConfigManager();
            this.configs = configManager.getAvailableConfigs();

            ImFontConfig logoFontConfig = new ImFontConfig();
            logoFontConfig.setSizePixels(28 * guiScale);
            logoFontConfig.setRasterizerMultiply(1.0f);
            logoFontConfig.setPixelSnapH(true);
            logoFontConfig.setMergeMode(false);

            String logoFontPath = "C:\\Windows\\Fonts\\segoeuib.ttf";
            if (java.nio.file.Files.exists(java.nio.file.Paths.get(logoFontPath))) {
                logoFont = io.getFonts().addFontFromFileTTF(logoFontPath, 28 * guiScale, logoFontConfig);
                System.out.println("QauntumClient | Successfully loaded font: Logo 28px");
            } else {
                String fallbackPath = "C:\\Windows\\Fonts\\segoeui.ttf";
                if (java.nio.file.Files.exists(java.nio.file.Paths.get(fallbackPath))) {
                    logoFont = io.getFonts().addFontFromFileTTF(fallbackPath, 28 * guiScale, logoFontConfig);
                    System.out.println("QuantumClient | Successfully loaded font: FallBack 28px");
                }
            }

            io.getFonts().build();

            imGuiGlfw.init(windowHandle, true);
            imGuiGl3.init("#version 150");

            initialized = true;

        } catch (Exception e) {
            System.err.println("QuantumClient | Error while rendering menu");
            e.printStackTrace();
        }
    }

    public void render() {
        if (!initialized) return;

        long currentTime = System.currentTimeMillis();
        float deltaTime = (currentTime - lastFrameTime) / 1000.0f;
        lastFrameTime = currentTime;
        isRendering = true;

        for (int i = 0; i < tabNames.length; i++) {
            tabHoverAnim[i] = Math.max(0, Math.min(1, tabHoverAnim[i] + (tabHoverAnim[i] < 0.5f ? deltaTime * 3 : -deltaTime * 3)));
        }

        for (int i = 0; i < checkboxAnim.length; i++) {
            if (checkboxAnim[i] > 0) {
                checkboxAnim[i] = Math.max(0, checkboxAnim[i] - deltaTime * 3);
            }
            if (checkboxScaleAnim[i] > 0) {
                checkboxScaleAnim[i] = Math.max(0, checkboxScaleAnim[i] - deltaTime * 5);
            }
        }
        ImGuiIO io = ImGui.getIO();
        imGuiGlfw.newFrame();
        ImGui.newFrame();

        TimeDetectorModule timeDetector = Client.getInstance().getModuleManager().getModule(TimeDetectorModule.class);
        if (timeDetector != null && timeDetector.isEnabled()) {
            timeDetector.renderImGui();
        }
        InventoryViewerModule invViewer = Client.getInstance().getModuleManager().getModule(InventoryViewerModule.class);
        if (invViewer != null && invViewer.isEnabled()) {
            invViewer.renderImGui();
        }
        ServerInfoModule serverInfo = Client.getInstance().getModuleManager().getModule(ServerInfoModule.class);
        if (serverInfo != null && serverInfo.isEnabled()) {
            serverInfo.renderImGui();
        }
        EnabledModulesModule emm = Client.getInstance().getModuleManager().getModule(EnabledModulesModule.class);
        if (emm != null && emm.isEnabled()) {
            emm.renderImGui();
        }
        RadarModule rm = Client.getInstance().getModuleManager().getModule(RadarModule.class);
        if (rm != null && rm.isEnabled()) {
            rm.renderImGui();
        }
        ArmorHUDModule ahm = Client.getInstance().getModuleManager().getModule(ArmorHUDModule.class);
        if (ahm != null && ahm.isEnabled()) {
            ahm.renderImGui();
        }

        if (screenActive) {
            renderQuantumMenu(deltaTime);

            if (espSettings.isOpen()) {
                espSettings.render();
            }
        }
        renderNotifications();
        renderWatermark();

        ImGui.render();
        imGuiGl3.renderDrawData(ImGui.getDrawData());
    }
    private boolean firstRun = true;
    private void renderQuantumMenu(float deltaTime) {
        MinecraftClient mc = MinecraftClient.getInstance();

        ImGui.pushStyleVar(ImGuiStyleVar.WindowRounding, 8.0f * guiScale);
        ImGui.pushStyleVar(ImGuiStyleVar.FrameRounding, 6.0f * guiScale);
        ImGui.pushStyleVar(ImGuiStyleVar.FramePadding, 6 * guiScale, 4 * guiScale);
        ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, 0, 0);
        ImGui.pushStyleVar(ImGuiStyleVar.ItemSpacing, 8 * guiScale, 8 * guiScale);
        ImGui.pushStyleVar(ImGuiStyleVar.ChildRounding, 6.0f * guiScale);
        ImGui.pushStyleVar(ImGuiStyleVar.ChildBorderSize, 1.0f);
        ImGui.pushStyleVar(ImGuiStyleVar.ScrollbarSize, 8.0f * guiScale);
        ImGui.pushStyleVar(ImGuiStyleVar.ScrollbarRounding, 6.0f * guiScale);
        ImGui.pushStyleVar(ImGuiStyleVar.GrabRounding, 6.0f * guiScale);
        ImGui.pushStyleVar(ImGuiStyleVar.GrabMinSize, 10.0f * guiScale);
        ImGui.pushStyleVar(ImGuiStyleVar.PopupRounding, 6.0f * guiScale);

        ImGui.pushStyleColor(ImGuiCol.WindowBg, 0.08f, 0.08f, 0.12f, 0.88f);
        ImGui.pushStyleColor(ImGuiCol.ChildBg, 0.10f, 0.10f, 0.14f, 0.85f);
        ImGui.pushStyleColor(ImGuiCol.Text, 0.90f, 0.90f, 1.00f, 1.00f);
        ImGui.pushStyleColor(ImGuiCol.TextDisabled, 0.50f, 0.50f, 0.60f, 1.00f);
        ImGui.pushStyleColor(ImGuiCol.Button, 0.15f, 0.12f, 0.20f, 0.70f);
        ImGui.pushStyleColor(ImGuiCol.ButtonHovered, 0.25f, 0.20f, 0.35f, 0.80f);
        ImGui.pushStyleColor(ImGuiCol.ButtonActive, 0.30f, 0.25f, 0.40f, 0.90f);

        ImGui.pushStyleColor(ImGuiCol.FrameBg, 0.12f, 0.12f, 0.16f, 0.70f);
        ImGui.pushStyleColor(ImGuiCol.FrameBgHovered, 0.18f, 0.16f, 0.22f, 0.80f);
        ImGui.pushStyleColor(ImGuiCol.FrameBgActive, 0.22f, 0.18f, 0.26f, 0.90f);
        ImGui.pushStyleColor(ImGuiCol.CheckMark, 0.80f, 0.60f, 1.00f, 1.00f);

        ImGui.pushStyleColor(ImGuiCol.SliderGrab, 0.80f, 0.60f, 1.00f, 0.90f);
        ImGui.pushStyleColor(ImGuiCol.SliderGrabActive, 0.90f, 0.70f, 1.00f, 1.00f);

        ImGui.pushStyleColor(ImGuiCol.Header, 0.20f, 0.15f, 0.25f, 0.90f);
        ImGui.pushStyleColor(ImGuiCol.HeaderHovered, 0.25f, 0.20f, 0.30f, 1.00f);
        ImGui.pushStyleColor(ImGuiCol.HeaderActive, 0.30f, 0.25f, 0.35f, 1.00f);
        ImGui.pushStyleColor(ImGuiCol.PopupBg, 0.12f, 0.12f, 0.16f, 0.95f);

        ImGui.pushStyleColor(ImGuiCol.Separator, 0.20f, 0.15f, 0.25f, 0.70f);
        ImGui.pushStyleColor(ImGuiCol.Border, 0.20f, 0.15f, 0.25f, 0.70f);

        windowWidth = baseWindowWidth * guiScale;
        windowHeight = baseWindowHeight * guiScale;
        leftPanelWidth = baseLeftPanelWidth * guiScale;
        rightPanelWidth = windowWidth - leftPanelWidth - (30 * guiScale);

        float screenWidth = ImGui.getIO().getDisplaySizeX();
        float screenHeight = ImGui.getIO().getDisplaySizeY();

        float centerX = (screenWidth - windowWidth) / 2f;
        float centerY = (screenHeight - windowHeight) / 2f;

        ImGui.setNextWindowPos(centerX, centerY, ImGuiCond.Appearing);
        ImGui.setNextWindowSize(windowWidth, windowHeight, ImGuiCond.Always);
        if (ImGui.begin("QuantumClient", ImGuiWindowFlags.NoCollapse | ImGuiWindowFlags.NoResize | ImGuiWindowFlags.NoTitleBar)) {

            if (animations) {
                renderParticles();
            }

            ImGui.getWindowDrawList().addRectFilled(
                    ImGui.getWindowPos().x, ImGui.getWindowPos().y,
                    ImGui.getWindowPos().x + leftPanelWidth, ImGui.getWindowPos().y + windowHeight,
                    ImGui.getColorU32(0.10f, 0.10f, 0.14f, 0.85f), 8.0f * guiScale,
                    ImDrawFlags.RoundCornersLeft
            );

            ImGui.setCursorPos(0, 0);
            ImGui.invisibleButton("drag_area", leftPanelWidth, 80 * guiScale);

            float logoWidth = 7 * 20 * 0.6f * guiScale;
            float logoX = (leftPanelWidth - logoWidth) / 2;
            logoX -= 15 * guiScale;

            if (logoFont != null) {
                ImGui.pushFont(logoFont);
                ImGui.setCursorPos(logoX, 15 * guiScale);
                ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, "QUANTUM");
                ImGui.popFont();
            } else {
                ImGui.setCursorPos(logoX, 15 * guiScale);
                ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, "QUANTUM");
            }

            float lineY = 60 * guiScale;
            ImGui.getWindowDrawList().addLine(
                    ImGui.getWindowPos().x + 15 * guiScale, ImGui.getWindowPos().y + lineY,
                    ImGui.getWindowPos().x + leftPanelWidth - 15 * guiScale, ImGui.getWindowPos().y + lineY,
                    ImGui.getColorU32(0.25f, 0.20f, 0.30f, 0.70f), 1.5f * guiScale
            );

            float tabStartY = 80 * guiScale;
            float tabHeight = 45 * guiScale;
            float tabSpacing = 5 * guiScale;

            for (int i = 0; i < tabNames.length; i++) {
                float tabY = tabStartY + i * (tabHeight + tabSpacing);
                boolean selected = (currentTab == i);

                if (selected) {
                    tabSelectAnim[i] = Math.min(1, tabSelectAnim[i] + deltaTime * 5);
                } else {
                    tabSelectAnim[i] = Math.max(0, tabSelectAnim[i] - deltaTime * 5);
                }

                float selectAlpha = 0.15f + 0.10f * tabSelectAnim[i];
                ImGui.getWindowDrawList().addRectFilled(
                        ImGui.getWindowPos().x, ImGui.getWindowPos().y + tabY,
                        ImGui.getWindowPos().x + leftPanelWidth, ImGui.getWindowPos().y + tabY + tabHeight,
                        ImGui.getColorU32(0.20f, 0.15f, 0.25f, selectAlpha * 0.8f)
                );

                if (selected || tabSelectAnim[i] > 0.01f) {
                    float indicatorHeight = tabHeight * (0.6f + 0.4f * tabSelectAnim[i]);
                    float indicatorY = tabY + (tabHeight - indicatorHeight) / 2;

                    ImGui.getWindowDrawList().addRectFilled(
                            ImGui.getWindowPos().x, ImGui.getWindowPos().y + indicatorY,
                            ImGui.getWindowPos().x + 3 * guiScale, ImGui.getWindowPos().y + indicatorY + indicatorHeight,
                            ImGui.getColorU32(0.80f, 0.60f, 1.00f, 0.90f)
                    );
                }

                ImGui.setCursorPos(0, tabY);
                ImGui.invisibleButton("tab_" + i, leftPanelWidth, tabHeight);

                boolean hovered = ImGui.isItemHovered();

                if (ImGui.isItemClicked()) {
                    currentTab = i;

                    for (int j = 0; j < checkboxAnim.length; j++) {
                        checkboxAnim[j] = 0;
                        checkboxScaleAnim[j] = 0;
                        checkboxHoverAnim[j] = 0;
                    }
                }

                if (hovered && !selected) {
                    float hoverAlpha = 0.10f + 0.10f * (float) Math.sin(System.currentTimeMillis() * 0.005f + i);
                    ImGui.getWindowDrawList().addRectFilled(
                            ImGui.getWindowPos().x, ImGui.getWindowPos().y + tabY,
                            ImGui.getWindowPos().x + leftPanelWidth, ImGui.getWindowPos().y + tabY + tabHeight,
                            ImGui.getColorU32(0.25f, 0.20f, 0.30f, hoverAlpha * 0.7f)
                    );
                }

                ImGui.setCursorPos(25 * guiScale, tabY + 14 * guiScale);
                ImGui.textColored(selected ? 1.00f : 0.70f,
                        selected ? 1.00f : 0.70f,
                        selected ? 1.00f : 0.70f, 1.00f, tabNames[i]);
            }

            ImGui.setCursorPos(leftPanelWidth + 20 * guiScale, 20 * guiScale);
            ImGui.beginGroup();

            String sectionTitle = tabNames[currentTab] + " MODULES";
            float charWidth = ImGui.getFontSize() * 0.55f;
            float titleWidth = sectionTitle.length() * charWidth;
            float titleX = leftPanelWidth + 20 * guiScale + (rightPanelWidth - titleWidth) / 2;
            ImGui.setCursorPosX(titleX);
            ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, sectionTitle);

            ImGui.setCursorPosX(leftPanelWidth + 20 * guiScale);
            ImGui.separator();
            ImGui.spacing();

            float contentHeight = windowHeight - 100 * guiScale;

            switch (currentTab) {
                case 0:
                    renderCombatTab(rightPanelWidth, contentHeight);
                    break;
                case 1:
                    renderVisualsTab(rightPanelWidth, contentHeight);
                    break;
                case 2:
                    renderMovementTab(rightPanelWidth, contentHeight);
                    break;
                case 3:
                    renderWorldTab(rightPanelWidth, contentHeight);
                    break;
                case 4:
                    renderMiscTab(rightPanelWidth, contentHeight);
                    break;
                case 5:
                    renderConfigsTab(rightPanelWidth, contentHeight);
                    break;
            }

            ImGui.endGroup();
            ImGui.end();
        }

        ImGui.popStyleColor(19);
        ImGui.popStyleVar(12);
    }
    public void renderNotifications() {
        if (notifications.isEmpty()) return;

        ImDrawList draw = ImGui.getForegroundDrawList();

        float xPadding = 15 * guiScale;
        float yPadding = 15 * guiScale;
        float spacing = 10 * guiScale;
        float width = 300 * guiScale;
        float height = 60 * guiScale;
        long currentTime = System.currentTimeMillis();
        int index = 0;

        for (com.quantumclient.notification.Notification n : notifications) {
            long elapsed = currentTime - n.startTime;

            if (elapsed > n.duration + 600) {
                notifications.remove(n);
                continue;
            }

            float targetX = (elapsed > n.duration) ? (-width - 20 * guiScale) : xPadding;
            n.animationX += (targetX - n.animationX) * 0.12f;
            float targetY = yPadding + (index * (height + spacing));
            if (n.animationY == 0) n.animationY = targetY;
            n.animationY += (targetY - n.animationY) * 0.12f;

            int bgColor = ImGui.getColorU32(0.08f, 0.08f, 0.11f, 0.95f);
            int typeColor = ImGui.getColorU32(n.type.r, n.type.g, n.type.b, 1.0f);

            draw.addRectFilled(n.animationX, n.animationY, n.animationX + width, n.animationY + height, bgColor, 6 * guiScale);
            draw.addRectFilled(n.animationX, n.animationY, n.animationX + 3 * guiScale, n.animationY + height, typeColor, 6 * guiScale);
            draw.addText(n.animationX + 12 * guiScale, n.animationY + 10 * guiScale, typeColor, n.title.toUpperCase());
            draw.addText(n.animationX + 12 * guiScale, n.animationY + 30 * guiScale, ImGui.getColorU32(0.9f, 0.9f, 0.9f, 1.0f), n.message);

            if (elapsed <= n.duration) {
                float progress = 1.0f - ((float) elapsed / n.duration);
                float barY = n.animationY + height - 3 * guiScale;
                draw.addRectFilled(n.animationX + 8 * guiScale, barY, n.animationX + 8 * guiScale + (width - 16 * guiScale) * progress, barY + 2 * guiScale, ImGui.getColorU32(n.type.r, n.type.g, n.type.b, 0.4f), 2 * guiScale);
            }
            index++;
        }
    }
    public static void addNotification(String title, String message, com.quantumclient.notification.Notification.Type type) {
        if (instance != null) {
            instance.notifications.add(new com.quantumclient.notification.Notification(title, message, type));
        }
    }
    public void renderExternalNotifications() {
        if (notifications.isEmpty()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getWindow() == null) return;

        if (mc.currentScreen instanceof ImGuiWrapperScreen) return;

        try {
            imGuiGlfw.newFrame();
            ImGui.newFrame();

            renderNotifications();

            ImGui.render();
            imGuiGl3.renderDrawData(ImGui.getDrawData());
        } catch (Exception e) {
            System.err.println("QuantumClient: Notification render failed: " + e.getMessage());
        }
    }

    private void renderCombatTab(float width, float height) {
        float columnWidth = (width - 30 * guiScale) / 2;
        List<Module> combatModules = Client.getInstance().getModuleManager().getModulesByCategory(Module.Category.COMBAT);
        float charWidth = ImGui.getFontSize() * 0.55f;

        ImGui.beginChild("CombatLeft", columnWidth, height, true);
        String leftTitle = "COMBAT MODULES";
        ImGui.setCursorPosX((columnWidth - (leftTitle.length() * charWidth)) / 2);
        ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, leftTitle);
        ImGui.separator();
        ImGui.spacing();

        int checkboxIndex = 0;
        for (Module module : Client.getInstance().getModuleManager().getModulesByCategory(Module.Category.COMBAT)) {
            float startY = ImGui.getCursorPosY();
            float[] color = getRiskColor(module.getRisk());
            ImGui.setCursorPosX(15 * guiScale);
            ImGui.pushStyleColor(ImGuiCol.Text, color[0], color[1], color[2], 1.0f);
            if (renderCheckbox(module.getName(), module.isEnabled(), checkboxIndex++)) {
                module.toggle();
            }
            ImGui.popStyleColor();
            renderAnimatedTooltip(module);

            ImGui.sameLine();
            ImGui.setCursorPosX(columnWidth - 60 * guiScale);
            String keyName = getKeyName(module.getKeyBind());

            ImGui.pushID("bind_" + module.getName());
            if (ImGui.button(keyName, 45 * guiScale, 20 * guiScale)) {
                bindingModule = module;
            }
            ImGui.popID();

            if (bindingModule == module) {
                for (int i = 32; i < 348; i++) {
                    if (org.lwjgl.glfw.GLFW.glfwGetKey(net.minecraft.client.MinecraftClient.getInstance().getWindow().getHandle(), i) == org.lwjgl.glfw.GLFW.GLFW_PRESS) {
                        module.setKeyBind(i == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE ? 0 : i);
                        bindingModule = null;
                        break;
                    }
                }
            }

            ImGui.setCursorPosY(startY + 25 * guiScale);
        }
        ImGui.endChild();

        ImGui.sameLine();

        ImGui.beginChild("CombatRight", columnWidth, height, true);
        String rightTitle = "SETTINGS";
        ImGui.setCursorPosX((columnWidth - (rightTitle.length() * charWidth)) / 2);
        ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, rightTitle);
        ImGui.separator();
        ImGui.spacing();
        boolean anyModuleActive = combatModules.stream().anyMatch(m -> m.isEnabled() && !m.getSettings().isEmpty());

        if (anyModuleActive) {
            int settingsCheckboxIndex = 100;
            for (Module module : Client.getInstance().getModuleManager().getModulesByCategory(Module.Category.COMBAT)) {
                if (module.isEnabled() && !module.getSettings().isEmpty()) {

                    ImGui.spacing();
                    renderSettingsHeader(module.getName(), columnWidth);
                    ImGui.spacing();

                    for (com.quantumclient.settings.Setting setting : module.getSettings()) {
                        float startY = ImGui.getCursorPosY();

                        if (setting instanceof com.quantumclient.settings.NumberSetting num) {
                            ImGui.setCursorPosX(20 * guiScale);
                            ImGui.textColored(0.70f, 0.70f, 0.80f, 1.00f, num.getName() + ": " + String.format("%.2f", num.getValue()));

                            ImGui.setCursorPosX(20 * guiScale);

                            float[] val = { num.getValueF() };

                            ImGui.pushItemWidth(columnWidth - 50 * guiScale);

                            if (ImGui.sliderFloat("##" + num.getName() + module.getName(), val, (float) num.getMin(), (float) num.getMax(), "%.2f")) {
                                num.setValue((double) val[0]);
                            }
                            ImGui.popItemWidth();

                            ImGui.setCursorPosY(startY + 55 * guiScale);
                        } else if (setting instanceof com.quantumclient.settings.BooleanSetting bool) {
                            ImGui.setCursorPosX(20 * guiScale);
                            if (renderCheckbox(bool.getName(), bool.isEnabled(), settingsCheckboxIndex++)) {
                                bool.toggle();
                            }
                            ImGui.setCursorPosY(startY + 32 * guiScale);
                        } else if (setting instanceof com.quantumclient.settings.ModeSetting mode) {
                            float comboStartY = ImGui.getCursorPosY();

                            ImGui.setCursorPosX(20 * guiScale);
                            ImGui.textColored(0.70f, 0.70f, 0.80f, 1.00f, mode.getName());

                            ImGui.setCursorPosX(20 * guiScale);
                            float comboWidth = columnWidth - 50 * guiScale;
                            ImGui.pushItemWidth(comboWidth);

                            if (ImGui.beginCombo("##" + mode.getName() + module.getName(), mode.getMode())) {
                                for (String m : mode.getModes()) {
                                    if (ImGui.selectable(m, mode.getMode().equals(m))) {
                                        mode.setIndex(mode.getModes().indexOf(m));
                                    }
                                }
                                ImGui.endCombo();
                            }
                            ImGui.popItemWidth();

                            ImGui.setCursorPosY(comboStartY + 50 * guiScale);
                        }
                    }
                    ImGui.dummy(0, 20 * guiScale);
                }
            }
        } else {
            ImGui.setCursorPosX(15 * guiScale);
            ImGui.textColored(0.60f, 0.60f, 0.70f, 1.00f, "Enable any module to see settings");
        }
        ImGui.endChild();
    }

    private void renderVisualsTab(float width, float height) {
        float columnWidth = (width - 30 * guiScale) / 2;
        List<Module> visualsModules = Client.getInstance().getModuleManager().getModulesByCategory(Module.Category.RENDER);
        float charWidth = ImGui.getFontSize() * 0.55f;

        ImGui.beginChild("VisualsLeft", columnWidth, height, true);

        String leftTitle = "VISUALS MODULES";
        float leftTitleWidth = leftTitle.length() * charWidth;
        ImGui.setCursorPosX((columnWidth - leftTitleWidth) / 2);
        ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, leftTitle);
        ImGui.separator();
        ImGui.spacing();

        int checkboxIndex = 0;
        for (Module module : Client.getInstance().getModuleManager().getModulesByCategory(Module.Category.RENDER)) {
            boolean enabled = module.isEnabled();
            float[] color = getRiskColor(module.getRisk());

            float startY = ImGui.getCursorPosY();
            ImGui.setCursorPosX(15 * guiScale);
            ImGui.pushStyleColor(ImGuiCol.Text, color[0], color[1], color[2], 1.0f);
            if (renderCheckbox(module.getName(), enabled, checkboxIndex++)) {
                boolean wasEnabled = module.isEnabled();

                module.toggle();

                boolean nowEnabled = module.isEnabled();

                if (module.getName().equals("ESP")) {
                    if (!wasEnabled && nowEnabled) {
                        espSettings.open((AllESPModule) module);
                    }
                    if (wasEnabled && !nowEnabled) {
                        espSettings.close();
                    }
                }
            }
            ImGui.popStyleColor();
            renderAnimatedTooltip(module);

            ImGui.sameLine();
            ImGui.setCursorPosX(columnWidth - 60 * guiScale);
            String keyName = getKeyName(module.getKeyBind());

            ImGui.pushID("bind_" + module.getName());
            if (ImGui.button(keyName, 45 * guiScale, 20 * guiScale)) {
                bindingModule = module;
            }
            ImGui.popID();

            ImGui.setCursorPosY(startY + 25 * guiScale);
        }

        ImGui.endChild();

        ImGui.sameLine();
        ImGui.beginChild("VisualsRight", columnWidth, height, true);
        String rightTitle = "SETTINGS";
        float rightTitleWidth = rightTitle.length() * charWidth;
        ImGui.setCursorPosX((columnWidth - rightTitleWidth) / 2);
        ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, rightTitle);
        ImGui.separator();
        ImGui.spacing();

        ChestESPModule chestESP = Client.getInstance().getModuleManager().getModule(ChestESPModule.class);
        BlockESPModule blockESP = Client.getInstance().getModuleManager().getModule(BlockESPModule.class);
        BaseFinderModule baseFinder = Client.getInstance().getModuleManager().getModule(BaseFinderModule.class);
        SkeletonESPModule skeletonESP = Client.getInstance().getModuleManager().getModule(SkeletonESPModule.class);
        CameraDistanceModule cameraDist = Client.getInstance().getModuleManager().getModule(CameraDistanceModule.class);
        FreecamModule freecam = Client.getInstance().getModuleManager().getModule(FreecamModule.class);
        PortalESPModule portalesp = Client.getInstance().getModuleManager().getModule(PortalESPModule.class);
        BreadcrumbsModule breadcrumbs = Client.getInstance().getModuleManager().getModule(BreadcrumbsModule.class);
        ShulkerESPModule shulkerESP = Client.getInstance().getModuleManager().getModule(ShulkerESPModule.class);
        ViewmodelModule viewmodel = Client.getInstance().getModuleManager().getModule(ViewmodelModule.class);
        AttackTrailModule attackTrail = Client.getInstance().getModuleManager().getModule(AttackTrailModule.class);

        boolean anyModuleActive = visualsModules.stream().anyMatch(Module::isEnabled);

        if (anyModuleActive) {
            if (chestESP != null && chestESP.isEnabled()) {
                renderSettingsHeader("CHEST ESP", columnWidth);
                ImGui.spacing();
                float startY1 = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Normal Chest");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 40 * guiScale);

                float[] colorArr = intToFloatArray(chestESP.getChestColor());
                if (ImGui.colorEdit3("##chestColor", colorArr, ImGuiColorEditFlags.NoInputs | ImGuiColorEditFlags.NoLabel)) {
                    chestESP.setChestColor(floatArrayToInt(colorArr));
                }
                ImGui.setCursorPosY(startY1 + 25 * guiScale);

                float startY2 = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Ender Chest");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 40 * guiScale);

                float[] enderColorArr = intToFloatArray(chestESP.getEnderChestColor());
                if (ImGui.colorEdit3("##enderColor", enderColorArr, ImGuiColorEditFlags.NoInputs | ImGuiColorEditFlags.NoLabel)) {
                    chestESP.setEnderChestColor(floatArrayToInt(enderColorArr));
                }
                ImGui.setCursorPosY(startY2 + 25 * guiScale);

            }

            if (blockESP != null && blockESP.isEnabled()) {
                renderSettingsHeader("BLOCK ESP", columnWidth);
                ImGui.spacing();
                Block[] allBlocks = {
                        Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE,
                        Blocks.ANCIENT_DEBRIS,
                        Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE,
                        Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.NETHER_GOLD_ORE,
                        Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,
                        Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE,
                        Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE,
                        Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE,
                        Blocks.NETHER_QUARTZ_ORE,

                        Blocks.SPAWNER,
                        Blocks.CRAFTING_TABLE,
                        Blocks.FURNACE,
                        Blocks.ENCHANTING_TABLE,
                        Blocks.BEACON,
                        Blocks.SHULKER_BOX,

                        Blocks.TNT,
                        Blocks.OBSIDIAN,
                        Blocks.SPONGE,
                        Blocks.WET_SPONGE
                };

                String[] blockNames = {
                        "Diamond", "Deep Diamond",
                        "Ancient Debris",
                        "Emerald", "Deep Emerald",
                        "Gold", "Deep Gold", "Nether Gold",
                        "Iron", "Deep Iron",
                        "Coal", "Deep Coal",
                        "Lapis", "Deep Lapis",
                        "Copper", "Deep Copper",
                        "Nether Quartz",

                        "Mob Spawner",
                        "Crafting Table",
                        "Furnace",
                        "Enchanting Table",
                        "Beacon",
                        "Shulker Box",

                        "TNT",
                        "Obsidian",
                        "Sponge",
                        "Wet Sponge"
                };

                float startY1 = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Target Blocks");

                ImGui.sameLine();

                float comboWidth = 80 * guiScale;
                ImGui.setCursorPosX(columnWidth - (comboWidth + 15 * guiScale));

                ImGui.setNextItemWidth(comboWidth);

                if (ImGui.beginCombo("##blockCombo", "Blocks", ImGuiComboFlags.HeightLarge)) {
                    for (int i = 0; i < allBlocks.length; i++) {
                        Block b = allBlocks[i];
                        boolean isSelected = blockESP.getSelectedBlocks().contains(b);

                        if (i == 17) ImGui.separator();

                        if (ImGui.selectable(blockNames[i], isSelected, ImGuiSelectableFlags.DontClosePopups)) {
                            if (isSelected) blockESP.getSelectedBlocks().remove(b);
                            else blockESP.getSelectedBlocks().add(b);
                        }
                    }
                    ImGui.endCombo();
                }
                ImGui.setCursorPosY(startY1 + 25 * guiScale);

                float startY2 = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Scan Range");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 110 * guiScale);

                int[] range = {blockESP.getScanRange()};
                ImGui.setNextItemWidth(100 * guiScale);
                if (ImGui.sliderInt("##range", range, 1, 5, "%d Chunks")) {
                    blockESP.setScanRange(range[0]);
                }
                ImGui.setCursorPosY(startY2 + 25 * guiScale);

                float startY3 = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Block Color");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 45 * guiScale);

                float[] colorArr = intToFloatArray(blockESP.getBlockColor());
                if (ImGui.colorEdit3("##blockColor", colorArr, ImGuiColorEditFlags.NoInputs | ImGuiColorEditFlags.NoLabel)) {
                    blockESP.setBlockColor(floatArrayToInt(colorArr));
                }
                ImGui.setCursorPosY(startY3 + 25 * guiScale);

                ImGui.setCursorPosX(15 * guiScale);
                if (renderCheckbox("Show Placed", blockESP.isShowPlaced(), checkboxIndex++)) {
                    blockESP.setShowPlaced(!blockESP.isShowPlaced());
                    blockESP.setLastScanTime(0);
                }
                ImGui.setCursorPosY(ImGui.getCursorPosY() + 5 * guiScale);
            }

            if (baseFinder != null && baseFinder.isEnabled()) {
                renderSettingsHeader("BASEFINDER ESP", columnWidth);
                ImGui.spacing();

                float startY = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Scan Range");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 110 * guiScale);

                int[] range = {baseFinder.getScanRange()};
                ImGui.setNextItemWidth(100 * guiScale);
                if (ImGui.sliderInt("##bfRange", range, 1, 12, "%d Chunks")) {
                    baseFinder.setScanRange(range[0]);
                }
                ImGui.setCursorPosY(startY + 25 * guiScale);
            }
            if (skeletonESP != null && skeletonESP.isEnabled()) {
                renderSettingsHeader("SKELETON ESP", columnWidth);
                ImGui.spacing();

                float startYColor = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Skeleton Color");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 40 * guiScale);

                float[] skelColorArr = intToFloatArray(skeletonESP.getSkeletonColor());
                if (ImGui.colorEdit3("##skelColor", skelColorArr, ImGuiColorEditFlags.NoInputs | ImGuiColorEditFlags.NoLabel)) {
                    skeletonESP.setSkeletonColor(floatArrayToInt(skelColorArr));
                }
                ImGui.setCursorPosY(startYColor + 25 * guiScale);

                float startYThick = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Line Thickness");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 110 * guiScale);

                float[] thicknessVal = {(float) skeletonESP.getThickness().getValue()};
                ImGui.setNextItemWidth(100 * guiScale);
                if (ImGui.sliderFloat("##skelThickness", thicknessVal, 0.5f, 5.0f, "%.1f px")) {
                    skeletonESP.getThickness().setValue(thicknessVal[0]);
                }
                ImGui.setCursorPosY(startYThick + 25 * guiScale);

                ImGui.setCursorPosX(15 * guiScale);
                if (renderCheckbox("Through Walls", skeletonESP.getThroughWalls().isEnabled(), checkboxIndex++)) {
                    skeletonESP.getThroughWalls().setEnabled(!skeletonESP.getThroughWalls().isEnabled());
                }
                ImGui.setCursorPosY(ImGui.getCursorPosY() + 5 * guiScale);
            }
            if (cameraDist != null && cameraDist.isEnabled()) {
                renderSettingsHeader("CAMERA DISTANCE", columnWidth);
                ImGui.spacing();

                float startY = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Distance");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 110 * guiScale);

                float[] distVal = {(float) cameraDist.distance.getValue()};
                ImGui.setNextItemWidth(100 * guiScale);

                if (ImGui.sliderFloat("##camDistVal", distVal, 0.0f, 50.0f, "%.1f blocks")) {
                    cameraDist.distance.setValue((double) distVal[0]);
                }

                ImGui.setCursorPosY(startY + 25 * guiScale);

                ImGui.setCursorPosX(15 * guiScale);
                if (renderStyledButton("Reset to Default", columnWidth - 30 * guiScale, 22 * guiScale)) {
                    cameraDist.distance.setValue(4.0);
                }
                ImGui.setCursorPosY(ImGui.getCursorPosY() + 5 * guiScale);
            }
            if (freecam != null && freecam.isEnabled()) {
                renderSettingsHeader("FREECAM", columnWidth);
                ImGui.spacing();

                float startYSpeed = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Flight Speed");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 110 * guiScale);

                float[] speedVal = {(float) freecam.speed.getValue()};
                ImGui.setNextItemWidth(100 * guiScale);
                if (ImGui.sliderFloat("##freecamSpeed", speedVal, 0.1f, 5.0f, "%.1f x")) {
                    freecam.speed.setValue((double) speedVal[0]);
                }
                ImGui.setCursorPosY(startYSpeed + 25 * guiScale);

                ImGui.setCursorPosY(ImGui.getCursorPosY() + 5 * guiScale);
                ImGui.setCursorPosX(15 * guiScale);
                if (renderStyledButton("Reset Speed", columnWidth - 30 * guiScale, 22 * guiScale)) {
                    freecam.speed.setValue(0.5);
                }
                ImGui.setCursorPosY(ImGui.getCursorPosY() + 5 * guiScale);
            }
            if (portalesp != null && portalesp.isEnabled()) {
                renderSettingsHeader("PORTAL ESP", columnWidth);
                ImGui.spacing();
                float startY1 = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Nether Portal Color");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 40 * guiScale);

                float[] colorArr = intToFloatArray(portalesp.getNetherPortalColor());
                if (ImGui.colorEdit3("##netherColor", colorArr, ImGuiColorEditFlags.NoInputs | ImGuiColorEditFlags.NoLabel)) {
                    portalesp.setNetherColor(floatArrayToInt(colorArr));
                }
                ImGui.setCursorPosY(startY1 + 25 * guiScale);

                float startY2 = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("End Portal Color");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 40 * guiScale);

                float[] enderColorArr = intToFloatArray(portalesp.getEndPortalColor());
                if (ImGui.colorEdit3("##endColor", enderColorArr, ImGuiColorEditFlags.NoInputs | ImGuiColorEditFlags.NoLabel)) {
                    portalesp.setEndColor(floatArrayToInt(enderColorArr));
                }
                ImGui.setCursorPosY(startY2 + 25 * guiScale);

            }
            if (breadcrumbs != null && breadcrumbs.isEnabled()) {
                renderSettingsHeader("BREADCRUMBS", columnWidth);
                ImGui.spacing();

                float startYSteps = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Max Steps");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 110 * guiScale);

                float[] stepsVal = { breadcrumbs.maxSteps.getValueF() };
                ImGui.setNextItemWidth(100 * guiScale);
                if (ImGui.sliderFloat("##bcSteps", stepsVal, (float)breadcrumbs.maxSteps.getMin(), (float)breadcrumbs.maxSteps.getMax(), "%.0f")) {
                    breadcrumbs.maxSteps.setValue(stepsVal[0]);
                }
                ImGui.setCursorPosY(startYSteps + 25 * guiScale);

                float startYSize = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Circle Size");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 110 * guiScale);

                float[] sizeVal = { breadcrumbs.circleRadius2.getValueF() };
                ImGui.setNextItemWidth(100 * guiScale);
                if (ImGui.sliderFloat("##bcSize", sizeVal, (float)breadcrumbs.circleRadius2.getMin(), (float)breadcrumbs.circleRadius2.getMax(), "%.2f")) {
                    breadcrumbs.circleRadius2.setValue(sizeVal[0]);
                }
                ImGui.setCursorPosY(startYSize + 25 * guiScale);

                ImGui.setCursorPosX(15 * guiScale);
                if (renderCheckbox("Show Mine", breadcrumbs.showMine.isEnabled(), checkboxIndex++)) {
                    breadcrumbs.showMine.toggle();
                }
                ImGui.setCursorPosY(ImGui.getCursorPosY() + 2 * guiScale);

                ImGui.setCursorPosX(15 * guiScale);
                if (renderCheckbox("Show Enemies", breadcrumbs.showEnemies.isEnabled(), checkboxIndex++)) {
                    breadcrumbs.showEnemies.toggle();
                }
                ImGui.setCursorPosY(ImGui.getCursorPosY() + 5 * guiScale);
            }
            if (shulkerESP != null && shulkerESP.isEnabled()) {
                renderSettingsHeader("SHULKER ESP", columnWidth);
                ImGui.spacing();
                float startY = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Shulker Color");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 40 * guiScale);

                float[] colorArr = intToFloatArray(shulkerESP.getShulkerColor());
                if (ImGui.colorEdit3("##shulkerColor", colorArr, ImGuiColorEditFlags.NoInputs | ImGuiColorEditFlags.NoLabel)) {
                    shulkerESP.setShulkerColor(floatArrayToInt(colorArr));
                }
                ImGui.setCursorPosY(startY + 25 * guiScale);
            }
            if (viewmodel != null && viewmodel.isEnabled()) {
                renderSettingsHeader("VIEWMODEL", columnWidth);
                ImGui.spacing();

                String[] names = {"X Pos", "Y Pos", "Z Pos", "Scale"};
                NumberSetting[] settings = {viewmodel.posX, viewmodel.posY, viewmodel.posZ, viewmodel.scale};

                for (int i = 0; i < names.length; i++) {
                    float startY = ImGui.getCursorPosY();
                    ImGui.setCursorPosX(15 * guiScale);
                    ImGui.text(names[i]);
                    ImGui.sameLine();
                    ImGui.setCursorPosX(columnWidth - 110 * guiScale);

                    float[] val = {settings[i].getValueF()};
                    ImGui.setNextItemWidth(100 * guiScale);
                    if (ImGui.sliderFloat("##vm" + i, val, (float)settings[i].getMin(), (float)settings[i].getMax(), "%.2f")) {
                        settings[i].setValue(val[0]);
                    }
                    ImGui.setCursorPosY(startY + 25 * guiScale);
                }
            }
            if (attackTrail != null && attackTrail.isEnabled()) {
                renderSettingsHeader("ATTACK TRAIL", columnWidth);
                ImGui.spacing();

                ImGui.setCursorPosX(15 * guiScale);
                if (renderCheckbox("Use Witch (Purple)", attackTrail.useWitch.isEnabled(), checkboxIndex++)) {
                    attackTrail.useWitch.toggle();
                }

                ImGui.setCursorPosX(15 * guiScale);
                if (renderCheckbox("Use EndRod (Glow)", attackTrail.useEndRod.isEnabled(), checkboxIndex++)) {
                    attackTrail.useEndRod.toggle();
                }

                ImGui.spacing();

                float startYAmount = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Particle Amount");
                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 110 * guiScale);

                float[] amountVal = { attackTrail.amount.getValueF() };
                ImGui.setNextItemWidth(100 * guiScale);
                if (ImGui.sliderFloat("##atAmount", amountVal, (float)attackTrail.amount.getMin(), (float)attackTrail.amount.getMax(), "%.0f")) {
                    attackTrail.amount.setValue(amountVal[0]);
                }
                ImGui.setCursorPosY(startYAmount + 25 * guiScale);
            }
        } else{
            ImGui.setCursorPosX(15 * guiScale);
            ImGui.textColored(0.60f, 0.60f, 0.70f, 1.00f, "Enable any module to see settings");
        }
        ImGui.endChild();
    }
    private float[] intToFloatArray(int color) {
        return new float[] {
                ((color >> 16) & 0xFF) / 255f,
                ((color >> 8) & 0xFF) / 255f,
                (color & 0xFF) / 255f
        };
    }

    private int floatArrayToInt(float[] color) {
        int r = (int) (color[0] * 255);
        int g = (int) (color[1] * 255);
        int b = (int) (color[2] * 255);
        return (r << 16) | (g << 8) | b;
    }
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindingModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                bindingModule = null;
            } else {
                bindingModule.setKeyBind(keyCode);
                System.out.println("QuantumClient | Module " + bindingModule.getName() + " keybind assigned " + keyCode);
                bindingModule = null;
            }
            return true;
        }
        return false;
    }

    private void renderMovementTab(float width, float height) {
        float columnWidth = (width - 30 * guiScale) / 2;
        List<Module> movementModules = Client.getInstance().getModuleManager().getModulesByCategory(Module.Category.MOVEMENT);
        float charWidth = ImGui.getFontSize() * 0.55f;

        ImGui.beginChild("MovementLeft", columnWidth, height, true);
        String leftTitle = "MOVEMENT MODULES";
        ImGui.setCursorPosX((columnWidth - (leftTitle.length() * charWidth)) / 2);
        ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, leftTitle);
        ImGui.separator();
        ImGui.spacing();

        int checkboxIndex = 100;
        for (Module module : movementModules) {
            float[] color = getRiskColor(module.getRisk());
            float startY = ImGui.getCursorPosY();
            ImGui.setCursorPosX(15 * guiScale);
            ImGui.pushStyleColor(ImGuiCol.Text, color[0], color[1], color[2], 1.0f);
            if (renderCheckbox(module.getName(), module.isEnabled(), checkboxIndex++)) {
                module.toggle();
            }
            ImGui.popStyleColor();
            renderAnimatedTooltip(module);

            ImGui.sameLine();
            ImGui.setCursorPosX(columnWidth - 60 * guiScale);
            String keyName = getKeyName(module.getKeyBind());

            ImGui.pushID("bind_move_" + module.getName());
            if (ImGui.button(keyName, 45 * guiScale, 20 * guiScale)) {
                bindingModule = module;
            }
            ImGui.popID();

            if (bindingModule == module) {
                for (int i = 32; i < 348; i++) {
                    if (org.lwjgl.glfw.GLFW.glfwGetKey(net.minecraft.client.MinecraftClient.getInstance().getWindow().getHandle(), i) == org.lwjgl.glfw.GLFW.GLFW_PRESS) {
                        module.setKeyBind(i == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE ? 0 : i);
                        bindingModule = null;
                        break;
                    }
                }
            }

            ImGui.setCursorPosY(startY + 25 * guiScale);
        }
        ImGui.endChild();

        ImGui.sameLine();

        ImGui.beginChild("MovementRight", columnWidth, height, true);
        String rightTitle = "SETTINGS";
        ImGui.setCursorPosX((columnWidth - (rightTitle.length() * charWidth)) / 2);
        ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, rightTitle);
        ImGui.separator();
        ImGui.spacing();

        boolean anyModuleActive = movementModules.stream().anyMatch(m -> m.isEnabled() && !m.getSettings().isEmpty());

        if (anyModuleActive) {
            int settingsCheckboxIndex = 300;
            for (Module module : movementModules) {
                if (module.isEnabled() && !module.getSettings().isEmpty()) {

                    ImGui.spacing();
                    renderSettingsHeader(module.getName(), columnWidth);
                    ImGui.spacing();

                    for (com.quantumclient.settings.Setting setting : module.getSettings()) {
                        float startY = ImGui.getCursorPosY();

                        if (setting instanceof com.quantumclient.settings.NumberSetting num) {
                            ImGui.setCursorPosX(20 * guiScale);
                            ImGui.textColored(0.70f, 0.70f, 0.80f, 1.00f, num.getName() + ": " + String.format("%.2f", num.getValue()));

                            ImGui.setCursorPosX(20 * guiScale);
                            float[] val = { num.getValueF() };
                            ImGui.pushItemWidth(columnWidth - 50 * guiScale);

                            if (ImGui.sliderFloat("##" + num.getName() + module.getName(), val, (float) num.getMin(), (float) num.getMax(), "%.2f")) {
                                num.setValue((double) val[0]);
                            }
                            ImGui.popItemWidth();
                            ImGui.setCursorPosY(startY + 55 * guiScale);

                        }
                        else if (setting instanceof com.quantumclient.settings.BooleanSetting bool) {
                            float[] color = getRiskColor(module.getRisk());
                            ImGui.pushStyleColor(ImGuiCol.Text, color[0], color[1], color[2], 1.0f);
                            ImGui.setCursorPosX(20 * guiScale);
                            if (renderCheckbox(bool.getName(), bool.isEnabled(), settingsCheckboxIndex++)) {
                                bool.toggle();
                            }
                            ImGui.popStyleColor();
                            ImGui.setCursorPosY(startY + 32 * guiScale);

                        }
                        else if (setting instanceof com.quantumclient.settings.ModeSetting mode) {
                            float comboStartY = ImGui.getCursorPosY();
                            ImGui.setCursorPosX(20 * guiScale);
                            ImGui.textColored(0.70f, 0.70f, 0.80f, 1.00f, mode.getName());

                            ImGui.setCursorPosX(20 * guiScale);
                            float comboWidth = columnWidth - 50 * guiScale;
                            ImGui.pushItemWidth(comboWidth);

                            if (ImGui.beginCombo("##" + mode.getName() + module.getName(), mode.getMode())) {
                                for (String m : mode.getModes()) {
                                    if (ImGui.selectable(m, mode.getMode().equals(m))) {
                                        mode.setIndex(mode.getModes().indexOf(m));
                                    }
                                }
                                ImGui.endCombo();
                            }
                            ImGui.popItemWidth();
                            ImGui.setCursorPosY(comboStartY + 50 * guiScale);
                        }
                    }
                    if (module instanceof BedrockEscapeModule be) {
                        float startY = ImGui.getCursorPosY();
                        ImGui.setCursorPosX(20 * guiScale);
                        ImGui.textColored(0.70f, 0.70f, 0.80f, 1.00f, "Target Color");

                        ImGui.sameLine();
                        ImGui.setCursorPosX(columnWidth - 40 * guiScale);

                        float[] colorArr = intToFloatArray(be.getTargetColor());
                        if (ImGui.colorEdit3("##bedrockColor", colorArr, imgui.flag.ImGuiColorEditFlags.NoInputs | imgui.flag.ImGuiColorEditFlags.NoLabel)) {
                            be.setTargetColor(floatArrayToInt(colorArr));
                        }

                        ImGui.setCursorPosY(startY + 30 * guiScale);
                    }

                    ImGui.dummy(0, 20 * guiScale);
                }
            }
        } else {
            ImGui.setCursorPosX(15 * guiScale);
            ImGui.textColored(0.60f, 0.60f, 0.70f, 1.00f, "Enable any movement module to see its settings");
        }
        ImGui.endChild();
    }

    private void renderWorldTab(float width, float height) {
        float columnWidth = (width - 30 * guiScale) / 2;
        float charWidth = ImGui.getFontSize() * 0.55f;

        List<Module> worldModules = Client.getInstance().getModuleManager().getModulesByCategory(Module.Category.WORLD);

        ImGui.beginChild("WorldLeft", columnWidth, height, true);

        String leftTitle = "WORLD MODULES";
        ImGui.setCursorPosX((columnWidth - (leftTitle.length() * charWidth)) / 2);
        ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, leftTitle);
        ImGui.separator();
        ImGui.spacing();

        int checkboxIndex = 200;
        for (Module module : worldModules) {
            float[] color = getRiskColor(module.getRisk());
            float startY = ImGui.getCursorPosY();

            ImGui.pushStyleColor(ImGuiCol.Text, color[0], color[1], color[2], 1.0f);
            ImGui.setCursorPosX(15 * guiScale);
            if (renderCheckbox(module.getName(), module.isEnabled(), checkboxIndex++)) {
                module.toggle();
            }
            ImGui.popStyleColor();
            renderAnimatedTooltip(module);

            ImGui.sameLine();
            ImGui.setCursorPosX(columnWidth - 60 * guiScale);
            String keyName = getKeyName(module.getKeyBind());

            ImGui.pushID("bind_" + module.getName());
            if (ImGui.button(keyName, 45 * guiScale, 20 * guiScale)) {
                bindingModule = module;
            }
            ImGui.popID();

            if (bindingModule == module) {
                for (int i = 32; i < 348; i++) {
                    if (org.lwjgl.glfw.GLFW.glfwGetKey(net.minecraft.client.MinecraftClient.getInstance().getWindow().getHandle(), i) == org.lwjgl.glfw.GLFW.GLFW_PRESS) {
                        module.setKeyBind(i == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE ? 0 : i);
                        bindingModule = null;
                        break;
                    }
                }
            }

            ImGui.setCursorPosY(startY + 25 * guiScale);
        }
        ImGui.endChild();

        ImGui.sameLine();

        ImGui.beginChild("WorldRight", columnWidth, height, true);

        String rightTitle = "SETTINGS";
        ImGui.setCursorPosX((columnWidth - (rightTitle.length() * charWidth)) / 2);
        ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, rightTitle);
        ImGui.separator();
        ImGui.spacing();

        boolean anyModuleActiveWithSettings = worldModules.stream()
                .anyMatch(m -> m.isEnabled() && !m.getSettings().isEmpty());

        AmbienceModule ambience = Client.getInstance().getModuleManager().getModule(AmbienceModule.class);
        boolean ambienceActive = (ambience != null && ambience.isEnabled());
        boolean anyWithSettings = worldModules.stream().anyMatch(m -> m.isEnabled() && !m.getSettings().isEmpty());

        if (anyModuleActiveWithSettings || ambienceActive) {
            int settingsCheckboxIndex = 500;
            if (ambienceActive) {
                renderSettingsHeader("AMBIENCE", columnWidth);
                ImGui.spacing();
                float startY1 = ImGui.getCursorPosY();
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.text("Sky Color");

                ImGui.sameLine();
                ImGui.setCursorPosX(columnWidth - 45 * guiScale);

                float[] colorArr = intToFloatArray(ambience.getSkyColor());
                if (ImGui.colorEdit3("##skyColor", colorArr, ImGuiColorEditFlags.NoInputs | ImGuiColorEditFlags.NoLabel)) {
                    ambience.setSkyColor(floatArrayToInt(colorArr));
                }
                ImGui.setCursorPosY(startY1 + 30 * guiScale);
            }
            for (Module module : worldModules) {
                if (module.isEnabled() && !module.getSettings().isEmpty()) {
                    float[] color = getRiskColor(module.getRisk());
                    renderSettingsHeader(module.getName().toUpperCase(), columnWidth);
                    ImGui.spacing();

                    if (module instanceof XRayModule xray) {
                        Block[] xrayBlocks = {
                                Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE,
                                Blocks.ANCIENT_DEBRIS,
                                Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE,
                                Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE,
                                Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,
                                Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE,
                                Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE,
                                Blocks.NETHER_QUARTZ_ORE,
                                Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.BARREL,
                                Blocks.SHULKER_BOX, Blocks.ENDER_CHEST,
                                Blocks.SPAWNER, Blocks.TNT, Blocks.LAVA, Blocks.WATER
                        };

                        String[] xrayBlockNames = {
                                "Diamond", "Deep Diamond", "Ancient Debris",
                                "Emerald", "Deep Emerald", "Gold", "Deep Gold",
                                "Iron", "Deep Iron", "Coal", "Deep Coal",
                                "Lapis", "Deep Lapis", "Nether Quartz",
                                "Chest", "Trapped Chest", "Barrel",
                                "Shulker Box", "Ender Chest",
                                "Mob Spawner", "TNT", "Lava", "Water"
                        };

                        ImGui.setCursorPosX(20 * guiScale);
                        ImGui.textColored(0.70f, 0.70f, 0.80f, 1.00f, "Visible Blocks:");

                        ImGui.setCursorPosX(20 * guiScale);
                        float comboWidth = columnWidth - 50 * guiScale;
                        ImGui.setNextItemWidth(comboWidth);

                        if (ImGui.beginCombo("##xrayBlocks", "Select Blocks...", ImGuiComboFlags.HeightLarge)) {
                            for (int i = 0; i < xrayBlocks.length; i++) {
                                Block b = xrayBlocks[i];
                                boolean isSelected = xray.getSelectedBlocks().contains(b);

                                if (ImGui.selectable(xrayBlockNames[i], isSelected, ImGuiSelectableFlags.DontClosePopups)) {
                                    if (isSelected) xray.getSelectedBlocks().remove(b);
                                    else xray.getSelectedBlocks().add(b);

                                    if (net.minecraft.client.MinecraftClient.getInstance().worldRenderer != null) {
                                        net.minecraft.client.MinecraftClient.getInstance().worldRenderer.reload();
                                    }
                                }
                            }
                            ImGui.endCombo();
                        }
                        ImGui.dummy(0, 10 * guiScale);
                    }

                    for (com.quantumclient.settings.Setting setting : module.getSettings()) {
                        float sY = ImGui.getCursorPosY();

                        if (setting instanceof com.quantumclient.settings.NumberSetting num) {
                            ImGui.setCursorPosX(20 * guiScale);
                            ImGui.textColored(0.70f, 0.70f, 0.80f, 1.00f, num.getName() + ": " + String.format("%.2f", num.getValue()));

                            ImGui.setCursorPosX(20 * guiScale);
                            float[] val = { num.getValueF() };
                            ImGui.pushItemWidth(columnWidth - 50 * guiScale);
                            if (ImGui.sliderFloat("##" + num.getName() + module.getName(), val, (float) num.getMin(), (float) num.getMax(), "%.2f")) {
                                num.setValue((double) val[0]);
                            }
                            ImGui.popItemWidth();
                            ImGui.setCursorPosY(sY + 55 * guiScale);

                        } else if (setting instanceof com.quantumclient.settings.BooleanSetting bool) {
                            ImGui.pushStyleColor(ImGuiCol.Text, color[0], color[1], color[2], 1.0f);
                            ImGui.setCursorPosX(20 * guiScale);
                            if (renderCheckbox(bool.getName(), bool.isEnabled(), settingsCheckboxIndex++)) {
                                bool.toggle();
                            }
                            ImGui.popStyleColor();
                            ImGui.setCursorPosY(sY + 32 * guiScale);
                        } else if (setting instanceof com.quantumclient.settings.StringSetting str) {
                            float startY = ImGui.getCursorPosY();
                            ImGui.setCursorPosX(20 * guiScale);

                            ImGui.textColored(0.70f, 0.70f, 0.80f, 1.00f, str.getName());

                            ImGui.setCursorPosX(20 * guiScale);
                            ImGui.pushItemWidth(columnWidth - 50 * guiScale);

                            imgui.type.ImString imText = new imgui.type.ImString(str.getText(), 256);

                            if (ImGui.inputText("##" + str.getName() + module.getName(), imText)) {
                                str.setText(imText.get());
                            }

                            ImGui.popItemWidth();
                            ImGui.setCursorPosY(startY + 55 * guiScale);
                        } else if (setting instanceof com.quantumclient.settings.ModeSetting mode) {
                            float comboStartY = ImGui.getCursorPosY();

                            ImGui.setCursorPosX(20 * guiScale);
                            ImGui.textColored(0.70f, 0.70f, 0.80f, 1.00f, mode.getName());

                            ImGui.setCursorPosX(20 * guiScale);
                            float comboWidth = columnWidth - 50 * guiScale;
                            ImGui.pushItemWidth(comboWidth);

                            if (ImGui.beginCombo("##" + mode.getName() + module.getName(), mode.getMode())) {
                                for (String m : mode.getModes()) {
                                    boolean isSelected = mode.getMode().equals(m);
                                    if (ImGui.selectable(m, isSelected)) {
                                        mode.setIndex(mode.getModes().indexOf(m));
                                    }
                                    if (isSelected) {
                                        ImGui.setItemDefaultFocus();
                                    }
                                }
                                ImGui.endCombo();
                            }
                            ImGui.popItemWidth();

                            ImGui.setCursorPosY(comboStartY + 50 * guiScale);
                        }
                    }
                    ImGui.dummy(0, 15 * guiScale);
                }
            }
        } else {
            ImGui.setCursorPosX(15 * guiScale);
            ImGui.textColored(0.60f, 0.60f, 0.70f, 1.00f, "Enable any module to see settings.");
        }

        ImGui.endChild();
    }

    private FlightModule findFlightModule() {
        return (FlightModule) QuantumClientClient.getClient().getModuleManager().getModules().stream()
                .filter(m -> m instanceof FlightModule)
                .findFirst()
                .orElse(null);
    }

    private void renderMiscTab(float width, float height) {
        float columnWidth = (width - 30 * guiScale) / 2;
        float charWidth = ImGui.getFontSize() * 0.55f;

        ImGui.beginChild("MiscLeft", columnWidth, height, true);

        List<Module> miscModules = Client.getInstance().getModuleManager().getModulesByCategory(Module.Category.MISC);

        String title = "MISC MODULES";
        float titleWidth = title.length() * charWidth;
        ImGui.setCursorPosX((columnWidth - titleWidth) / 2);
        ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, title);
        ImGui.separator();
        ImGui.spacing();

        int checkboxIndex = 300;
        for (Module module : miscModules) {
            float startY = ImGui.getCursorPosY();

            if (module instanceof com.quantumclient.module.modules.misc.ClickGUIModule) {
                ImGui.setCursorPosX(15 * guiScale);
                ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, "Menu Bind");
                renderAnimatedTooltip(module);
            } else {
                boolean enabled = module.isEnabled();
                float[] color = getRiskColor(module.getRisk());
                ImGui.pushStyleColor(ImGuiCol.Text, color[0], color[1], color[2], 1.0f);
                ImGui.setCursorPosX(15 * guiScale);
                if (renderCheckbox(module.getName(), enabled, checkboxIndex++)) {
                    module.toggle();
                }
                renderAnimatedTooltip(module);
                ImGui.popStyleColor();
            }

            ImGui.sameLine();
            ImGui.setCursorPosX(columnWidth - 60 * guiScale);
            String keyName = getKeyName(module.getKeyBind());

            ImGui.pushID("bind_" + module.getName());
            if (ImGui.button(keyName, 45 * guiScale, 20 * guiScale)) {
                bindingModule = module;
            }
            ImGui.popID();

            if (bindingModule == module) {
                for (int i = 32; i < 348; i++) {
                    if (GLFW.glfwGetKey(MinecraftClient.getInstance().getWindow().getHandle(), i) == GLFW.GLFW_PRESS) {
                        module.setKeyBind(i == GLFW.GLFW_KEY_ESCAPE ? 0 : i);
                        bindingModule = null;
                        break;
                    }
                }
            }

            ImGui.setCursorPosY(startY + 25 * guiScale);
        }
        ImGui.endChild();

        ImGui.sameLine();

        ImGui.beginChild("MiscRight", columnWidth, height, true);

        String settingsTitle = "SETTINGS";
        float settingsWidth = settingsTitle.length() * charWidth;
        ImGui.setCursorPosX((columnWidth - settingsWidth) / 2);
        ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, settingsTitle);
        ImGui.separator();
        ImGui.spacing();

        boolean anyModuleActiveWithSettings = miscModules.stream()
                .anyMatch(m -> m.isEnabled() && !m.getSettings().isEmpty());

        if (anyModuleActiveWithSettings) {
            int settingsCheckboxIndex = 600;
            for (Module module : miscModules) {
                if (module.isEnabled() && !module.getSettings().isEmpty()) {
                    float[] color = getRiskColor(module.getRisk());
                    renderSettingsHeader(module.getName().toUpperCase(), columnWidth);
                    ImGui.spacing();

                    for (com.quantumclient.settings.Setting setting : module.getSettings()) {
                        float sY = ImGui.getCursorPosY();

                        if (setting instanceof com.quantumclient.settings.NumberSetting num) {
                            ImGui.setCursorPosX(20 * guiScale);
                            ImGui.textColored(0.70f, 0.70f, 0.80f, 1.00f, num.getName() + ": " + String.format("%.2f", num.getValue()));

                            ImGui.setCursorPosX(20 * guiScale);
                            float[] val = { num.getValueF() };
                            ImGui.pushItemWidth(columnWidth - 50 * guiScale);
                            if (ImGui.sliderFloat("##" + num.getName() + module.getName(), val, (float) num.getMin(), (float) num.getMax(), "%.2f")) {
                                num.setValue((double) val[0]);
                            }
                            ImGui.popItemWidth();
                            ImGui.setCursorPosY(sY + 55 * guiScale);

                        } else if (setting instanceof com.quantumclient.settings.BooleanSetting bool) {
                            ImGui.pushStyleColor(ImGuiCol.Text, color[0], color[1], color[2], 1.0f);
                            ImGui.setCursorPosX(20 * guiScale);
                            if (renderCheckbox(bool.getName(), bool.isEnabled(), settingsCheckboxIndex++)) {
                                bool.toggle();
                            }
                            ImGui.popStyleColor();
                            ImGui.setCursorPosY(sY + 32 * guiScale);

                        } else if (setting instanceof com.quantumclient.settings.StringSetting str) {
                            ImGui.setCursorPosX(20 * guiScale);
                            ImGui.textColored(0.70f, 0.70f, 0.80f, 1.00f, str.getName());
                            ImGui.setCursorPosX(20 * guiScale);
                            ImGui.pushItemWidth(columnWidth - 50 * guiScale);
                            imgui.type.ImString imText = new imgui.type.ImString(str.getText(), 256);
                            if (ImGui.inputText("##" + str.getName() + module.getName(), imText)) {
                                str.setText(imText.get());
                            }
                            ImGui.popItemWidth();
                            ImGui.setCursorPosY(sY + 55 * guiScale);

                        } else if (setting instanceof com.quantumclient.settings.ModeSetting mode) {
                            ImGui.setCursorPosX(20 * guiScale);
                            ImGui.textColored(0.70f, 0.70f, 0.80f, 1.00f, mode.getName());
                            ImGui.setCursorPosX(20 * guiScale);
                            float cW = columnWidth - 50 * guiScale;
                            ImGui.pushItemWidth(cW);
                            if (ImGui.beginCombo("##" + mode.getName() + module.getName(), mode.getMode())) {
                                for (String m : mode.getModes()) {
                                    boolean isSelected = mode.getMode().equals(m);
                                    if (ImGui.selectable(m, isSelected)) {
                                        mode.setIndex(mode.getModes().indexOf(m));
                                    }
                                }
                                ImGui.endCombo();
                            }
                            ImGui.popItemWidth();
                            ImGui.setCursorPosY(sY + 50 * guiScale);
                        }
                    }
                    ImGui.dummy(0, 15 * guiScale);
                }
            }
        } else {
            ImGui.setCursorPosX(15 * guiScale);
            ImGui.textColored(0.60f, 0.60f, 0.70f, 1.00f, "Enable any misc module to see settings.");
        }

        ImGui.endChild();
    }
    private void renderConfigsTab(float width, float height) {
        float adjustedWidth = width * 0.9645f;

        ImGui.beginChild("ConfigManagerChild", adjustedWidth, height, false, ImGuiWindowFlags.NoScrollbar);

        ImGui.pushStyleColor(ImGuiCol.ChildBg, 0.12f, 0.12f, 0.16f, 0.4f);
        ImGui.pushStyleVar(ImGuiStyleVar.ChildRounding, 8.0f * guiScale);

        float creationPanelHeight = 120 * guiScale;
        if (ImGui.beginChild("CreationPanel", adjustedWidth, creationPanelHeight, true)) {
            ImGui.setCursorPos(15 * guiScale, 10 * guiScale);
            ImGui.textColored(0.80f, 0.60f, 1.00f, 0.8f, "PROFILE CREATOR");

            float contentWidth = ImGui.getContentRegionAvailX() - 20 * guiScale;

            ImGui.setCursorPosX(15 * guiScale);
            ImGui.pushItemWidth(contentWidth);
            ImGui.pushStyleColor(ImGuiCol.FrameBg, 0.08f, 0.08f, 0.12f, 1.0f);
            ImGui.inputTextWithHint("##ConfigInput", "Enter config name...", configName);
            ImGui.popStyleColor();
            ImGui.popItemWidth();

            ImGui.dummy(0, 8 * guiScale);

            float btnW = (contentWidth - 10 * guiScale) / 2;
            ImGui.setCursorPosX(15 * guiScale);

            if (renderStyledButton("CREATE & SAVE", btnW, 26 * guiScale)) {
                String name = configName.get().trim();
                if (!name.isEmpty()) {
                    configManager.saveConfig(name);
                    configs = configManager.getAvailableConfigs();
                    configName.set("");
                }
                addNotification(
                        "CONFIG",
                        "You successfully created config: " + name,
                        Notification.Type.SUCCESS
                );
            }
            ImGui.sameLine(0, 10 * guiScale);
            if (renderStyledButton("REFRESH", btnW, 26 * guiScale)) {
                configs = configManager.getAvailableConfigs();
                addNotification(
                        "CONFIG",
                        "Refreshed config list!",
                        Notification.Type.INFO
                );
            }
        }
        ImGui.endChild();
        ImGui.popStyleVar();
        ImGui.popStyleColor();

        ImGui.dummy(0, 10 * guiScale);

        ImGui.setCursorPosX(5 * guiScale);
        ImGui.textColored(0.80f, 0.60f, 1.00f, 0.4f, "SELECT CONFIGURATION");

        float listHeight = height - (creationPanelHeight + 115 * guiScale);

        ImGui.pushStyleColor(ImGuiCol.ChildBg, 0.08f, 0.08f, 0.12f, 0.3f);
        ImGui.pushStyleVar(ImGuiStyleVar.ChildRounding, 8.0f * guiScale);

        if (ImGui.beginChild("StyledList", adjustedWidth, listHeight, true, ImGuiWindowFlags.AlwaysVerticalScrollbar)) {
            float entryWidth = ImGui.getContentRegionAvailX() - 8 * guiScale;

            for (int i = 0; i < configs.size(); i++) {
                ImGui.setCursorPosX(4 * guiScale);
                if (renderConfigEntry(configs.get(i), selectedConfigIndex == i, entryWidth)) {
                    selectedConfigIndex = i;
                }
            }
        }
        ImGui.endChild();
        ImGui.popStyleVar();
        ImGui.popStyleColor();

        ImGui.dummy(0, 10 * guiScale);

        boolean isAnySelected = selectedConfigIndex != -1 && selectedConfigIndex < configs.size();
        float actionBtnWidth = (adjustedWidth - 20 * guiScale) / 3;
        ImGui.setCursorPosX(5 * guiScale);

        if (!isAnySelected) ImGui.beginDisabled();

        if (renderStyledButton("LOAD", actionBtnWidth, 34 * guiScale)) {
            configManager.loadConfig(configs.get(selectedConfigIndex));
            addNotification(
                    "CONFIG",
                    "You successfully loaded config!",
                    Notification.Type.SUCCESS
            );
        }
        ImGui.sameLine();
        if (renderStyledButton("UPDATE", actionBtnWidth, 34 * guiScale)) {
            configManager.saveConfig(configs.get(selectedConfigIndex));
            addNotification(
                    "CONFIG",
                    "You successfully updated config! ",
                    Notification.Type.SUCCESS
            );
        }
        ImGui.sameLine();

        ImGui.pushStyleColor(ImGuiCol.Button, 0.6f, 0.15f, 0.15f, 0.6f);
        ImGui.pushStyleColor(ImGuiCol.ButtonHovered, 0.8f, 0.2f, 0.2f, 0.8f);
        if (ImGui.button("DELETE", actionBtnWidth, 34 * guiScale)) {
            configManager.deleteConfig(configs.get(selectedConfigIndex));
            configs = configManager.getAvailableConfigs();
            selectedConfigIndex = -1;
            addNotification(
                    "CONFIG",
                    "You successfully deleted config!",
                    Notification.Type.SUCCESS
            );
        }
        ImGui.popStyleColor(2);

        if (!isAnySelected) ImGui.endDisabled();

        ImGui.endChild();
    }
    private float[] getRiskColor(Module.Risk risk) {
        if (risk == null) return new float[]{1.0f, 1.0f, 1.0f};
        return switch (risk) {
            case RISKY -> new float[]{1.0f, 0.3f, 0.2f};
            case LAGGY -> new float[]{1.0f, 0.7f, 0.3f};
            case DISABLED -> new float[]{1.0f, 0.3f, 0.2f};
        };
    }
    private final List<WatermarkParticle> watermarkParticles = new ArrayList<>();

    public void renderWatermark() {
        Module watermarkMod = Client.getInstance().getModuleManager().getModule(com.quantumclient.module.modules.misc.WatermarkModule.class);
        if (watermarkMod == null || !watermarkMod.isEnabled()) return;

        MinecraftClient mc = MinecraftClient.getInstance();

        int fps = mc.getCurrentFps();
        String server = (mc.getCurrentServerEntry() != null) ? mc.getCurrentServerEntry().address : "Singleplayer";
        String playerName = MinecraftClient.getInstance().getName();
        String mcVersion = MinecraftClient.getInstance().getGameVersion();
        String logoText = "QUANTUM";
        String fullInfo = " | v1.0 | " + fps + " FPS | " + server + " | " + playerName;

        imgui.ImVec2 textSize = new imgui.ImVec2();
        ImGui.calcTextSize(textSize, logoText + fullInfo);

        float paddingX = 12 * guiScale;
        float paddingY = 8 * guiScale;
        float windowWidth = textSize.x + (paddingX * 2);
        float windowHeight = textSize.y + (paddingY * 2);
        float radius = 7.0f * guiScale;

        ImGui.setNextWindowPos(15 * guiScale, 15 * guiScale, ImGuiCond.Always);
        ImGui.setNextWindowSize(windowWidth, windowHeight);

        if (ImGui.begin("##Watermark", ImGuiWindowFlags.NoTitleBar | ImGuiWindowFlags.NoResize | ImGuiWindowFlags.NoBackground | ImGuiWindowFlags.NoInputs)) {
            ImDrawList drawList = ImGui.getWindowDrawList();
            imgui.ImVec2 pos = ImGui.getWindowPos();

            drawList.addRectFilled(pos.x, pos.y, pos.x + windowWidth, pos.y + windowHeight,
                    ImGui.getColorU32(0.06f, 0.06f, 0.09f, 0.90f), radius);

            renderWatermarkParticles(drawList, pos, windowWidth, windowHeight);

            drawList.addRectFilled(pos.x, pos.y, pos.x + 3 * guiScale, pos.y + windowHeight,
                    ImGui.getColorU32(0.80f, 0.60f, 1.00f, 1.00f), radius, imgui.flag.ImDrawFlags.RoundCornersLeft);

            ImGui.setCursorPos(paddingX, paddingY);
            ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, logoText);
            ImGui.sameLine(0, 0);
            ImGui.textColored(0.95f, 0.95f, 1.00f, 1.00f, fullInfo);
        }
        ImGui.end();
    }

    private void renderWatermarkParticles(ImDrawList drawList, imgui.ImVec2 pos, float w, float h) {
        if (watermarkParticles.size() < 15) {
            watermarkParticles.add(new WatermarkParticle(w, h));
        }

        for (Iterator<WatermarkParticle> it = watermarkParticles.iterator(); it.hasNext(); ) {
            WatermarkParticle p = it.next();
            p.update();

            if (p.alpha <= 0) {
                it.remove();
                continue;
            }

            drawList.addCircleFilled(
                    pos.x + p.x, pos.y + p.y,
                    1.5f * guiScale,
                    ImGui.getColorU32(0.80f, 0.60f, 1.00f, p.alpha)
            );
        }
    }

    private class WatermarkParticle {
        float x, y, vx, vy, alpha;
        public WatermarkParticle(float w, float h) {
            this.x = (float) (Math.random() * w);
            this.y = (float) (Math.random() * h);
            this.vx = (float) (Math.random() * 0.4 - 0.2);
            this.vy = (float) (Math.random() * 0.4 - 0.2);
            this.alpha = (float) (Math.random() * 0.5 + 0.2);
        }
        public void update() {
            x += vx;
            y += vy;
            alpha -= 0.002f;
        }
    }

    public boolean renderCheckbox(String label, boolean value, int animIndex) {
        ImGui.pushID(label + animIndex);

        float animation = (animIndex < checkboxAnim.length) ? checkboxAnim[animIndex] : 0;
        float scaleAnim = (animIndex < checkboxScaleAnim.length) ? checkboxScaleAnim[animIndex] : 0;
        float hoverAnim = (animIndex < checkboxHoverAnim.length) ? checkboxHoverAnim[animIndex] : 0;
        float framePadding = ImGui.getStyle().getFramePaddingY();

        ImVec2 screenPos = new ImVec2();
        ImGui.getCursorScreenPos(screenPos);

        float startCursorX = ImGui.getCursorPosX();
        float startCursorY = ImGui.getCursorPosY();

        float x = screenPos.x;
        float y = screenPos.y + framePadding;
        float size = ImGui.getFontSize();

        ImDrawList drawList = ImGui.getWindowDrawList();

        float currentSize = size * (1.0f + 0.2f * scaleAnim);
        float offset = (currentSize - size) / 2;

        int color;
        if (value) {
            float brightness = 1.0f + 0.3f * animation;
            color = ImGui.getColorU32(0.80f * brightness, 0.60f * brightness, 1.00f * brightness, 0.9f);
        } else {
            color = ImGui.getColorU32(0.12f, 0.12f, 0.16f, 0.8f);
        }

        drawList.addRectFilled(
                x - offset, y - offset,
                x + currentSize - offset, y + currentSize - offset,
                color,
                4.0f
        );

        float labelWidth = label.length() * (ImGui.getFontSize() * 0.55f);
        float totalWidth = currentSize + 8 * guiScale + labelWidth;

        ImGui.invisibleButton("##check" + label, totalWidth, currentSize + framePadding * 2);
        boolean hovered = ImGui.isItemHovered();

        if (hovered) {
            if (animIndex < checkboxHoverAnim.length)
                checkboxHoverAnim[animIndex] = Math.min(1.0f, checkboxHoverAnim[animIndex] + 0.05f);
        } else {
            if (animIndex < checkboxHoverAnim.length)
                checkboxHoverAnim[animIndex] = Math.max(0.0f, checkboxHoverAnim[animIndex] - 0.05f);
        }

        if (animIndex < checkboxHoverAnim.length && checkboxHoverAnim[animIndex] > 0) {
            float alpha = 0.3f + 0.5f * checkboxHoverAnim[animIndex];
            float thickness = 1.0f + 1.0f * checkboxHoverAnim[animIndex];
            drawList.addRect(
                    x - offset - 1, y - offset - 1,
                    x + currentSize - offset + 1, y + currentSize - offset + 1,
                    ImGui.getColorU32(0.80f, 0.60f, 1.00f, alpha),
                    4.0f, 0, thickness
            );
        }

        ImGui.sameLine();
        ImGui.setCursorPosX(startCursorX + currentSize + 8 * guiScale);
        float textYOffset = (currentSize - ImGui.getFontSize()) / 2 + framePadding;
        ImGui.setCursorPosY(startCursorY + textYOffset);

        ImGui.text(label);

        boolean clicked = false;
        if (hovered && ImGui.isMouseClicked(0)) {
            clicked = true;
            if (animIndex < checkboxAnim.length) checkboxAnim[animIndex] = 1.0f;
            if (animIndex < checkboxScaleAnim.length) checkboxScaleAnim[animIndex] = 1.0f;
        }

        ImGui.setCursorPosY(startCursorY + currentSize + framePadding * 2);

        ImGui.popID();
        return clicked;
    }
    private boolean renderConfigEntry(String name, boolean isSelected, float width) {
        ImDrawList drawList = ImGui.getWindowDrawList();
        ImVec2 pos = new ImVec2();
        ImGui.getCursorScreenPos(pos);

        float height = 35 * guiScale;
        boolean hovered = ImGui.isWindowHovered() && ImGui.isMouseHoveringRect(pos.x, pos.y, pos.x + width, pos.y + height);

        int bgColor;
        if (isSelected) {
            bgColor = ImGui.getColorU32(0.80f, 0.60f, 1.00f, 0.25f);
        } else if (hovered) {
            bgColor = ImGui.getColorU32(1.0f, 1.0f, 1.0f, 0.05f);
        } else {
            bgColor = ImGui.getColorU32(0.15f, 0.15f, 0.20f, 0.2f);
        }

        drawList.addRectFilled(pos.x, pos.y, pos.x + width, pos.y + height, bgColor, 5.0f * guiScale);

        if (isSelected) {
            drawList.addRectFilled(pos.x, pos.y + 5, pos.x + 3, pos.y + height - 5, ImGui.getColorU32(0.80f, 0.60f, 1.00f, 1.0f), 2.0f);
        }

        ImGui.setCursorPosX(ImGui.getCursorPosX() + 10 * guiScale);
        ImGui.setCursorPosY(ImGui.getCursorPosY() + (height - ImGui.getFontSize()) / 2);
        ImGui.textColored(isSelected ? 1.0f : 0.8f, isSelected ? 1.0f : 0.8f, 1.0f, 1.0f, name);

        ImGui.setCursorScreenPos(pos.x, pos.y + height + 5 * guiScale);

        return hovered && ImGui.isMouseClicked(0);
    }
    private boolean renderStyledButton(String label, float width, float height) {
        float r = 0.80f;
        float g = 0.60f;
        float b = 1.00f;

        int id = label.hashCode();

        ImGui.pushStyleColor(ImGuiCol.Button, r, g, b, 0.6f);
        ImGui.pushStyleColor(ImGuiCol.ButtonHovered, r, g, b, 0.85f);
        ImGui.pushStyleColor(ImGuiCol.ButtonActive, r, g, b, 1.0f);
        ImGui.pushStyleVar(ImGuiStyleVar.FrameRounding, 4.0f * guiScale);

        boolean clicked = ImGui.button(label, width, height);

        ImGui.popStyleColor(3);
        ImGui.popStyleVar();

        return clicked;
    }
    private void renderAnimatedTooltip(Module module) {
        String id = module.getName();
        String desc = module.getDescription();

        if (desc == null || desc.isEmpty()) return;

        if (ImGui.isItemHovered()) {
            hoverTimers.putIfAbsent(id, System.currentTimeMillis());
            float alpha = Math.min(1.0f, (System.currentTimeMillis() - hoverTimers.get(id)) / 200.0f);

            // --- TWOJE STYLE ---
            ImGui.pushStyleVar(ImGuiStyleVar.Alpha, alpha);
            ImGui.pushStyleVar(ImGuiStyleVar.WindowPadding, 8.0f * guiScale, 4.0f * guiScale); // Lekko zwiększony padding
            ImGui.pushStyleVar(ImGuiStyleVar.WindowRounding, 4.0f * guiScale);
            ImGui.pushStyleVar(ImGuiStyleVar.WindowBorderSize, 0.0f);
            ImGui.pushStyleVar(ImGuiStyleVar.ItemSpacing, 0f, 4f * guiScale); // Zwiększony spacing dla czytelności
            ImGui.pushStyleColor(ImGuiCol.PopupBg, 0.12f, 0.12f, 0.16f, 0.98f);

            ImVec2 mousePos = ImGui.getMousePos();
            ImGui.setNextWindowPos(mousePos.x + 12, mousePos.y + 12);

            int flags = ImGuiWindowFlags.NoDecoration | ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoInputs | ImGuiWindowFlags.NoSavedSettings;

            if (ImGui.begin("##tooltip_" + id, flags)) {
                ImGui.textColored(0.80f, 0.60f, 1.00f, 1.00f, module.getName());

                ImGui.pushStyleColor(ImGuiCol.Separator, 0.80f, 0.60f, 1.00f, 0.15f);
                ImGui.separator();
                ImGui.popStyleColor();

                ImGui.pushTextWrapPos(ImGui.getFontSize() * 20.0f);
                ImGui.textColored(0.85f, 0.85f, 0.85f, 1.00f, desc);
                ImGui.popTextWrapPos();

                if (module.getRisk() != null) {
                    ImGui.pushStyleColor(ImGuiCol.Separator, 1.00f, 1.00f, 1.00f, 0.05f);
                    ImGui.separator();
                    ImGui.popStyleColor();

                    if (module.getRisk() == Module.Risk.RISKY) {
                        ImGui.textColored(1.00f, 0.30f, 0.30f, 0.60f, "Status: Risky");
                        ImGui.textColored(1.00f, 0.30f, 0.30f, 1.00f, "Can be easily detected by Anti-Cheat.");
                    } else if (module.getRisk() == Module.Risk.LAGGY) {
                        ImGui.textColored(1.00f, 0.65f, 0.20f, 0.60f, "Status: Laggy");
                        ImGui.textColored(1.00f, 0.65f, 0.20f, 1.00f, "May cause low FPS or just can be laggy.");
                    } else if (module.getRisk() == Module.Risk.DISABLED) {
                        ImGui.textColored(1.00f, 0.30f, 0.30f, 0.60f, "Status: DISABLED");
                        ImGui.textColored(1.00f, 0.30f, 0.30f, 1.00f, "Currently not working.");
                    }
                }

                if (module.getKeyBind() != 0) {
                    if (module.getRisk() == null) ImGui.separator();
                    ImGui.textColored(0.5f, 0.5f, 0.6f, 0.7f, "Bind: " + getKeyName(module.getKeyBind()));
                }
            }
            ImGui.end();

            ImGui.popStyleColor();
            ImGui.popStyleVar(5);
        } else {
            hoverTimers.remove(id);
        }
    }
    private void renderSettingsHeader(String title, float columnWidth) {
        ImVec2 screenPos = new ImVec2();
        ImGui.getCursorScreenPos(screenPos);

        float charWidth = ImGui.getFontSize() * 0.55f;
        String displayTitle = title.toUpperCase();
        float textWidth = displayTitle.length() * charWidth;

        float centerX = columnWidth / 2f;

        float lineY = screenPos.y + (ImGui.getFontSize() / 2f);

        float screenStartX = screenPos.x;

        ImDrawList drawList = ImGui.getWindowDrawList();
        int lineColor = ImGui.getColorU32(0.25f, 0.20f, 0.30f, 0.70f);

        float margin = 15 * guiScale;
        float textPadding = 10 * guiScale;

        float leftLineEnd = centerX - (textWidth / 2f) - textPadding;
        if (leftLineEnd > margin) {
            drawList.addLine(screenStartX + margin, lineY,
                    screenStartX + leftLineEnd, lineY,
                    lineColor, 1.5f * guiScale);
        }

        ImGui.setCursorPosX((columnWidth - textWidth) / 2f);
        ImGui.textColored(0.80f, 0.60f, 1.00f, 0.6f, displayTitle);

        ImGui.sameLine();
        float rightLineStart = centerX + (textWidth / 2f) + textPadding;
        if (rightLineStart < columnWidth - margin) {
            drawList.addLine(screenStartX + rightLineStart, lineY,
                    screenStartX + columnWidth - margin, lineY,
                    lineColor, 1.5f * guiScale);
        }

        ImGui.setCursorPosY(ImGui.getCursorPosY() + 8 * guiScale);
    }

    private void renderSlider(String label, float[] value, float min, float max, String format, int animIndex, float width) {
        ImGui.pushID(label);

        float hoverAnim = (animIndex < sliderHoverAnim.length) ? sliderHoverAnim[animIndex] : 0;
        boolean hovered = false;

        ImGui.setNextItemWidth(width);

        if (hovered) {
            ImGui.pushStyleColor(ImGuiCol.SliderGrab, 0.90f, 0.70f, 1.00f, 0.9f + 0.1f * hoverAnim);
        }

        ImGui.sliderFloat(label, value, min, max, format);

        if (hovered) {
            ImGui.popStyleColor();
        }

        ImGui.popID();
    }

    private void renderCombo(String label, String preview, String[] items, java.util.function.IntConsumer callback) {
        ImGui.pushID(label);

        if (ImGui.beginCombo(label, preview)) {
            for (int i = 0; i < items.length; i++) {
                boolean selected = items[i].equals(preview);

                if (ImGui.selectable(items[i], selected)) {
                    callback.accept(i);
                }

                if (selected) {
                    ImGui.setItemDefaultFocus();
                }
            }
            ImGui.endCombo();
        }

        ImGui.popID();
    }

    private String getKeyName(int key) {
        if (key == 0) return "NONE";
        switch (key) {
            case GLFW.GLFW_KEY_LEFT_SHIFT: return "LSHIFT";
            case GLFW.GLFW_KEY_RIGHT_SHIFT: return "RSHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL: return "LCTRL";
            case GLFW.GLFW_KEY_RIGHT_CONTROL: return "RCTRL";
            case GLFW.GLFW_KEY_LEFT_ALT: return "LALT";
            case GLFW.GLFW_KEY_RIGHT_ALT: return "RALT";
            case GLFW.GLFW_KEY_TAB: return "TAB";
            case GLFW.GLFW_KEY_ENTER: return "ENTER";
            case GLFW.GLFW_KEY_SPACE: return "SPACE";
            case GLFW.GLFW_KEY_ESCAPE: return "ESC";
            case GLFW.GLFW_KEY_UP: return "UP";
            case GLFW.GLFW_KEY_DOWN: return "DOWN";
            case GLFW.GLFW_KEY_LEFT: return "LEFT";
            case GLFW.GLFW_KEY_RIGHT: return "RIGHT";
            default:
                if (key >= GLFW.GLFW_KEY_A && key <= GLFW.GLFW_KEY_Z) {
                    return String.valueOf((char) ('A' + (key - GLFW.GLFW_KEY_A)));
                }
                return "KEY" + key;
        }
    }

    private static class Particle {
        float x, y;
        float vx, vy;
        float life;

        Particle(float x, float y) {
            this.x = x;
            this.y = y;
            this.vx = (float)(Math.random() - 0.5) * 1.5f;
            this.vy = (float)(Math.random() - 0.5) * 1.5f;
            this.life = 1.0f;
        }

        void update() {
            x += vx;
            y += vy;
            life -= 0.005f;
        }
    }

    private void renderParticles() {
        long now = System.currentTimeMillis();

        if (now - lastParticleTime > 30 && particles.size() < 30) {
            particles.add(new Particle(
                    (float)(Math.random() * windowWidth),
                    (float)(Math.random() * windowHeight)
            ));
            lastParticleTime = now;
        }

        ImDrawList drawList = ImGui.getWindowDrawList();
        ImVec2 windowPos = ImGui.getWindowPos();

        for (Iterator<Particle> it = particles.iterator(); it.hasNext();) {
            Particle p = it.next();
            p.update();

            if (p.life <= 0) {
                it.remove();
                continue;
            }

            drawList.addCircleFilled(
                    windowPos.x + p.x, windowPos.y + p.y,
                    2.5f * p.life * guiScale,
                    ImGui.getColorU32(0.80f, 0.60f, 1.00f, p.life * 0.15f)
            );

            for (Particle p2 : particles) {
                if (p == p2) continue;
                float dx = p.x - p2.x;
                float dy = p.y - p2.y;
                float dist = (float)Math.sqrt(dx*dx + dy*dy);

                if (dist < 80 * guiScale) {
                    float alpha = (1 - dist/(80 * guiScale)) * 0.10f * p.life;
                    drawList.addLine(
                            windowPos.x + p.x, windowPos.y + p.y,
                            windowPos.x + p2.x, windowPos.y + p2.y,
                            ImGui.getColorU32(0.80f, 0.60f, 1.00f, alpha)
                    );
                }
            }
        }
    }
}