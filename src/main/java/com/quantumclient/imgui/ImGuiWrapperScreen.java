package com.quantumclient.imgui;

import com.quantumclient.core.Client;
import imgui.ImGui;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ImGuiWrapperScreen extends Screen {

    private static ImGuiWrapperScreen instance;
    private ImGuiIntegration imgui;
    private boolean initialized = false;

    protected ImGuiWrapperScreen() {
        super(Text.literal("QuantumClient"));
        System.out.println("QauntumClient | Creating ScreenWrapper");
        imgui = ImGuiIntegration.getInstance();
    }


    @Override
    protected void init() {
        super.init();

        if (client.getWindow() != null) {
            long handle = client.getWindow().getHandle();
            imgui.initialize(handle);

            imgui.setScreenActive(true);

            initialized = true;
        } else {
            System.err.println("QuantumClient | client.getWindow() == null");
        }

        GLFW.glfwSetInputMode(client.getWindow().getHandle(), GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
    }
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (imgui.isInitialized()) {
            imgui.render();
        } else {
           System.out.println("QuantumClient | Couldn't initialize the menu");
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {

        int titleBarY = 20;

        if (mouseY < titleBarY) {
        }

        if (imgui.isInitialized()) {
            ImGui.getIO().setMouseDown(button, true);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (imgui.isInitialized()) {
            ImGui.getIO().setMouseDown(button, false);
        }
        return true;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (imgui.isInitialized()) {
            ImGui.getIO().setMousePos((float)mouseX, (float)mouseY);
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (imgui.isInitialized()) {
            ImGui.getIO().setMousePos((float)mouseX, (float)mouseY);
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (imgui.isInitialized()) {
            ImGui.getIO().setMouseWheel((float)verticalAmount);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (imgui.isInitialized()) {
            if (imgui.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }

        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }


    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (imgui.isInitialized()) {
            ImGui.getIO().setKeysDown(keyCode, false);
        }
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        //if (imgui.isInitialized()) {
        //    ImGui.getIO().addInputCharacter(chr);
        //}
        return true;
    }

    @Override
    public void close() {
        imgui.setScreenActive(false);
        MinecraftClient.getInstance().setScreen(null);
    }

    public static ImGuiWrapperScreen getInstance() {
        if (instance == null) {
            instance = new ImGuiWrapperScreen();
        }
        return instance;
    }
}