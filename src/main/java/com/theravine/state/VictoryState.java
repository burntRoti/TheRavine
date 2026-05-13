package com.theravine.state;

import org.joml.Vector3f;

import com.theravine.core.InputManager;
import com.theravine.core.Window;
import com.theravine.graphics.Renderer;
import com.theravine.ui.FontRenderer;

import static org.lwjgl.glfw.GLFW.*;

/**
 * Victory screen after defeating the boss.
 */
public class VictoryState implements GameState {

    private boolean menuRequested = false;
    private float timer = 0.0f;

    @Override
    public void enter() {
        menuRequested = false;
        timer = 0.0f;
    }

    @Override
    public void handleInput(InputManager input, float dt) {
        if (input.isKeyPressed(GLFW_KEY_ENTER)
                || input.isKeyPressed(GLFW_KEY_ESCAPE)
                || input.isKeyPressed(GLFW_KEY_SPACE)) {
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

        // Golden overlay
        renderer.renderHUDElement(0, 0, w, h, new Vector3f(0.12f, 0.1f, 0.03f));

        // Victory box
        float bw = 550;
        float bh = 220;
        float bx = (w - bw) / 2;
        float by = (h - bh) / 2 - 40;
        renderer.renderHUDElement(bx, by, bw, bh, new Vector3f(0.25f, 0.2f, 0.05f));
        renderer.renderHUDElement(bx, by, bw, 5, new Vector3f(0.8f, 0.7f, 0.2f));
        renderer.renderHUDElement(bx, by + bh - 5, bw, 5, new Vector3f(0.8f, 0.7f, 0.2f));

        // Continue prompt
        float pulse = (float) (0.5 + 0.3 * Math.sin(timer));
        float pw = 400;
        float ph = 50;
        renderer.renderHUDElement((w - pw) / 2, h / 2 + 100, pw, ph,
                new Vector3f(pulse, pulse * 0.85f, pulse * 0.4f));

        renderer.endHUD();

        if (font != null && font.isInitialized()) {
            renderer.beginText(w, h);

            // Victory text
            String victory = "YOU ESCAPED";
            float vw = victory.length() * 20;
            font.renderText(renderer, victory, (w - vw) / 2, by + 60,
                    new Vector3f(0.9f, 0.8f, 0.2f));

            // Souls text
            String souls = "The souls guide you to freedom";
            float sw = souls.length() * 14;
            font.renderText(renderer, souls, (w - sw) / 2, by + 110,
                    new Vector3f(0.7f, 0.7f, 0.5f));

            // Continue text
            String cont = "Press any key";
            float cw = cont.length() * 14;
            font.renderText(renderer, cont, (w - cw) / 2, h / 2 + 108,
                    new Vector3f(0.9f, 0.9f, 0.9f));

            renderer.endText();
        }
    }

    @Override
    public void exit() {
    }

    public boolean isMenuRequested() {
        return menuRequested;
    }
}
