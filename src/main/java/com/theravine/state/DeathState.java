package com.theravine.state;

import org.joml.Vector3f;

import com.theravine.core.InputManager;
import com.theravine.core.Window;
import com.theravine.graphics.Renderer;
import com.theravine.ui.FontRenderer;

import static org.lwjgl.glfw.GLFW.*;

/**
 * Death screen with retry option.
 */
public class DeathState implements GameState {

    private boolean retryRequested = false;
    private boolean menuRequested = false;
    private float timer = 0.0f;

    @Override
    public void enter() {
        retryRequested = false;
        menuRequested = false;
        timer = 0.0f;
    }

    @Override
    public void handleInput(InputManager input, float dt) {
        if (input.isKeyPressed(GLFW_KEY_R) || input.isKeyPressed(GLFW_KEY_ENTER)) {
            retryRequested = true;
        }
        if (input.isKeyPressed(GLFW_KEY_ESCAPE) || input.isKeyPressed(GLFW_KEY_SPACE)) {
            menuRequested = true;
        }
    }

    @Override
    public void update(float dt) {
        timer += dt * 2.0f;
    }

    @Override
    public void render(Renderer renderer, Window window, FontRenderer font) {
        renderer.clear();

        int w = window.getWidth();
        int h = window.getHeight();

        renderer.beginHUD(w, h);

        // Dark red overlay
        renderer.renderHUDElement(0, 0, w, h, new Vector3f(0.25f, 0.0f, 0.0f));

        // Death message box
        float bw = 500;
        float bh = 180;
        float bx = (w - bw) / 2;
        float by = (h - bh) / 2 - 40;
        renderer.renderHUDElement(bx, by, bw, bh, new Vector3f(0.1f, 0.0f, 0.0f));
        renderer.renderHUDElement(bx, by, bw, 4, new Vector3f(0.6f, 0.1f, 0.1f));
        renderer.renderHUDElement(bx, by + bh - 4, bw, 4, new Vector3f(0.6f, 0.1f, 0.1f));

        // Retry prompt
        float pulse = (float) (0.3 + 0.2 * Math.sin(timer));
        float rw = 350;
        float rh = 45;
        renderer.renderHUDElement((w - rw) / 2, h / 2 + 80, rw, rh,
                new Vector3f(pulse, pulse * 0.8f, pulse * 0.8f));

        // Menu prompt
        float mw = 300;
        float mh = 35;
        renderer.renderHUDElement((w - mw) / 2, h / 2 + 140, mw, mh,
                new Vector3f(0.15f, 0.15f, 0.15f));

        renderer.endHUD();

        if (font != null && font.isInitialized()) {
            renderer.beginText(w, h);

            // Death text
            String death = "YOU DIED";
            float dw = death.length() * 20;
            font.renderText(renderer, death, (w - dw) / 2, by + 50,
                    new Vector3f(0.9f, 0.1f, 0.1f));

            // Retry text
            String retry = "[R] Retry";
            float rw2 = retry.length() * 14;
            font.renderText(renderer, retry, (w - rw2) / 2, h / 2 + 88,
                    new Vector3f(0.9f, 0.9f, 0.9f));

            // Menu text
            String menu = "[ESC] Menu";
            float mw2 = menu.length() * 12;
            font.renderText(renderer, menu, (w - mw2) / 2, h / 2 + 148,
                    new Vector3f(0.6f, 0.6f, 0.6f));

            renderer.endText();
        }
    }

    @Override
    public void exit() {
    }

    public boolean isRetryRequested() {
        return retryRequested;
    }

    public boolean isMenuRequested() {
        return menuRequested;
    }
}
