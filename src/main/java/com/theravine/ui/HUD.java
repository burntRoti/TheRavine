package com.theravine.ui;

import org.joml.Vector3f;

import com.theravine.dialogue.DialogueManager;
import com.theravine.graphics.Renderer;
import com.theravine.inventory.Inventory;
import com.theravine.util.Constants;

/**
 * In-game HUD: health bar, crosshair, inventory, boss health, and dialogue.
 */
public class HUD {

    private static final int BAR_MAX_WIDTH = 200;
    private static final int BAR_HEIGHT = 20;
    private static final int CROSSHAIR_SIZE = 10;
    private static final int BUBBLE_WIDTH = 600;
    private static final int BUBBLE_HEIGHT = 80;

    private final InventoryUI inventoryUI;
    private float dialoguePulse;

    public HUD() {
        this.inventoryUI = new InventoryUI();
    }

    /**
     * Renders the HUD.
     */
    public void render(Renderer renderer, int windowWidth, int windowHeight,
                       int playerHealth, Inventory inventory, int bossHealth, int bossMaxHealth,
                       DialogueManager dialogue, float dt) {
        renderer.beginHUD(windowWidth, windowHeight);

        // Health bar background
        renderer.renderHUDElement(20, 20, BAR_MAX_WIDTH, BAR_HEIGHT, new Vector3f(0.2f, 0.0f, 0.0f));

        // Health bar fill
        float healthPercent = (float) playerHealth / Constants.MAX_HEALTH;
        renderer.renderHUDElement(20, 20, BAR_MAX_WIDTH * healthPercent, BAR_HEIGHT, new Vector3f(0.8f, 0.1f, 0.1f));

        // Crosshair
        float cx = windowWidth / 2.0f - CROSSHAIR_SIZE / 2.0f;
        float cy = windowHeight / 2.0f - CROSSHAIR_SIZE / 2.0f;
        renderer.renderHUDElement(cx, cy, CROSSHAIR_SIZE, CROSSHAIR_SIZE, new Vector3f(1.0f, 1.0f, 1.0f));

        // Inventory
        inventoryUI.render(renderer, windowWidth, windowHeight, inventory);

        // Boss health bar
        if (bossHealth > 0) {
            int bossBarWidth = 400;
            float bossPct = (float) bossHealth / bossMaxHealth;
            float bx = (windowWidth - bossBarWidth) / 2.0f;
            renderer.renderHUDElement(bx, 60, bossBarWidth, 24, new Vector3f(0.2f, 0.0f, 0.0f));
            renderer.renderHUDElement(bx, 60, bossBarWidth * bossPct, 24, new Vector3f(0.8f, 0.0f, 0.0f));
        }

        // Dialogue speech bubble
        if (dialogue != null && dialogue.isActive()) {
            renderDialogue(renderer, windowWidth, windowHeight, dt);
        }

        renderer.endHUD();
    }

    private void renderDialogue(Renderer renderer, int w, int h, float dt) {
        dialoguePulse += dt * 4.0f;
        float pulse = (float) (0.5 + 0.4 * Math.abs(Math.sin(dialoguePulse)));

        float x = (w - BUBBLE_WIDTH) / 2.0f;
        float y = h - 150;

        // Bubble background
        renderer.renderHUDElement(x, y, BUBBLE_WIDTH, BUBBLE_HEIGHT, new Vector3f(0.05f, 0.05f, 0.05f));

        // Bright gold border
        renderer.renderHUDElement(x, y, BUBBLE_WIDTH, 4, new Vector3f(0.9f, 0.7f, 0.2f));
        renderer.renderHUDElement(x, y + BUBBLE_HEIGHT - 4, BUBBLE_WIDTH, 4, new Vector3f(0.9f, 0.7f, 0.2f));
        renderer.renderHUDElement(x, y, 4, BUBBLE_HEIGHT, new Vector3f(0.9f, 0.7f, 0.2f));
        renderer.renderHUDElement(x + BUBBLE_WIDTH - 4, y, 4, BUBBLE_HEIGHT, new Vector3f(0.9f, 0.7f, 0.2f));

        // Pulsing "press key" indicator inside the bubble
        float indicatorW = 200;
        float indicatorH = 24;
        float ix = x + (BUBBLE_WIDTH - indicatorW) / 2.0f;
        float iy = y + (BUBBLE_HEIGHT - indicatorH) / 2.0f;
        renderer.renderHUDElement(ix, iy, indicatorW, indicatorH,
                new Vector3f(pulse, pulse * 0.85f, pulse * 0.5f));
    }
}
