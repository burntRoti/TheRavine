package com.theravine.ui;

import org.joml.Vector3f;

import com.theravine.dialogue.DialogueManager;
import com.theravine.graphics.Renderer;

/**
 * Renders dialogue speech bubbles with typewriter text.
 */
public class SpeechBubble {

    private static final int BUBBLE_WIDTH = 600;
    private static final int BUBBLE_HEIGHT = 80;

    /**
     * Renders the active dialogue.
     *
     * @param renderer the renderer
     * @param width    window width
     * @param height   window height
     * @param dialogue the dialogue manager
     */
    public void render(Renderer renderer, int width, int height, DialogueManager dialogue) {
        if (!dialogue.isActive()) {
            return;
        }

        float x = (width - BUBBLE_WIDTH) / 2.0f;
        float y = height - 140;

        // Background
        renderer.renderHUDElement(x, y, BUBBLE_WIDTH, BUBBLE_HEIGHT, new Vector3f(0.05f, 0.05f, 0.05f));

        // Border
        renderer.renderHUDElement(x, y, BUBBLE_WIDTH, 2, new Vector3f(0.6f, 0.5f, 0.3f));
        renderer.renderHUDElement(x, y + BUBBLE_HEIGHT - 2, BUBBLE_WIDTH, 2, new Vector3f(0.6f, 0.5f, 0.3f));

        // For now we just render the bubble; text rendering requires a font system.
        // We indicate dialogue is active via the bubble presence.
    }
}
