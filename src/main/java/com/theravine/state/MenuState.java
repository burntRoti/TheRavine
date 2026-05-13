package com.theravine.state;

import org.joml.Vector3f;

import com.theravine.core.InputManager;
import com.theravine.core.Window;
import com.theravine.graphics.Renderer;
import com.theravine.ui.FontRenderer;

import static org.lwjgl.glfw.GLFW.*;

/**
 * Main menu state with title and start prompt.
 */
public class MenuState implements GameState {

    private boolean startRequested = false;
    private float timer = 0.0f;

    @Override
    public void enter() {
        startRequested = false;
        timer = 0.0f;
    }

    @Override
    public void handleInput(InputManager input, float dt) {
        if (input.isKeyPressed(GLFW_KEY_ENTER)
                || input.isKeyPressed(GLFW_KEY_SPACE)
                || input.isMouseButtonPressed(GLFW_MOUSE_BUTTON_LEFT)
                || input.isMouseButtonPressed(GLFW_MOUSE_BUTTON_RIGHT)) {
            startRequested = true;
        }
    }

    @Override
    public void update(float dt) {
        timer += dt * 3.0f;
    }

    @Override
    public void render(Renderer renderer, Window window, FontRenderer font) {
        renderer.clear();

        int w = window.getWidth();
        int h = window.getHeight();

        renderer.beginHUD(w, h);

        // Dark background
        renderer.renderHUDElement(0, 0, w, h, new Vector3f(0.02f, 0.02f, 0.04f));

        // Title block
        float titleW = 500;
        float titleH = 80;
        float titleX = (w - titleW) / 2;
        float titleY = h / 3 - 40;
        renderer.renderHUDElement(titleX, titleY, titleW, titleH, new Vector3f(0.15f, 0.05f, 0.05f));
        renderer.renderHUDElement(titleX, titleY, titleW, 4, new Vector3f(0.5f, 0.2f, 0.2f));
        renderer.renderHUDElement(titleX, titleY + titleH - 4, titleW, 4, new Vector3f(0.5f, 0.2f, 0.2f));

        // Start prompt
        float pulse = (float) (0.4 + 0.3 * Math.sin(timer));
        float promptW = 350;
        float promptH = 50;
        float promptX = (w - promptW) / 2;
        float promptY = h / 2 + 60;
        renderer.renderHUDElement(promptX, promptY, promptW, promptH,
                new Vector3f(pulse, pulse * 0.9f, pulse * 0.7f));
        renderer.renderHUDElement(promptX, promptY, promptW, 3, new Vector3f(0.8f, 0.7f, 0.5f));
        renderer.renderHUDElement(promptX, promptY + promptH - 3, promptW, 3, new Vector3f(0.8f, 0.7f, 0.5f));

        renderer.endHUD();

        // Text overlay
        if (font != null && font.isInitialized()) {
            renderer.beginText(w, h);

            // Title text
            String title = "THE RAVINE";
            float tw = title.length() * 18;
            font.renderText(renderer, title, (w - tw) / 2, titleY + 20,
                    new Vector3f(0.9f, 0.3f, 0.3f));

            // Start prompt text
            String start = "PRESS ANY KEY";
            float sw = start.length() * 16;
            font.renderText(renderer, start, (w - sw) / 2, promptY + 14,
                    new Vector3f(0.2f, 0.15f, 0.1f));

            // Version
            font.renderText(renderer, "v0.1.0", w - 90, h - 30,
                    new Vector3f(0.5f, 0.5f, 0.5f));

            renderer.endText();
        }
    }

    @Override
    public void exit() {
    }

    public boolean isStartRequested() {
        return startRequested;
    }
}
