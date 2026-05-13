package com.theravine.ui;

import org.joml.Vector3f;

import com.theravine.graphics.Renderer;
import com.theravine.inventory.Inventory;
import com.theravine.inventory.Item;
import com.theravine.inventory.ItemType;

/**
 * Renders the inventory bar at the bottom-center of the screen.
 */
public class InventoryUI {

    private static final int SLOT_SIZE = 50;
    private static final int SLOT_SPACING = 10;
    private static final int TOTAL_WIDTH = 3 * SLOT_SIZE + 2 * SLOT_SPACING;

    /**
     * Renders the inventory slots.
     *
     * @param renderer  the renderer
     * @param width     window width
     * @param height    window height
     * @param inventory the player's inventory
     */
    public void render(Renderer renderer, int width, int height, Inventory inventory) {
        float startX = (width - TOTAL_WIDTH) / 2.0f;
        float startY = height - 70;

        for (int i = 0; i < inventory.getSlotCount(); i++) {
            float x = startX + i * (SLOT_SIZE + SLOT_SPACING);

            // Slot background
            renderer.renderHUDElement(x, startY, SLOT_SIZE, SLOT_SIZE, new Vector3f(0.15f, 0.15f, 0.15f));

            // Item fill
            Item item = inventory.getItem(i);
            if (item != null) {
                Vector3f color = getItemColor(item.getType());
                renderer.renderHUDElement(x + 4, startY + 4, SLOT_SIZE - 8, SLOT_SIZE - 8, color);
            }

            // Selected border
            if (i == inventory.getSelectedSlot()) {
                renderer.renderHUDElement(x, startY, SLOT_SIZE, 3, new Vector3f(1.0f, 1.0f, 1.0f));
                renderer.renderHUDElement(x, startY + SLOT_SIZE - 3, SLOT_SIZE, 3, new Vector3f(1.0f, 1.0f, 1.0f));
                renderer.renderHUDElement(x, startY, 3, SLOT_SIZE, new Vector3f(1.0f, 1.0f, 1.0f));
                renderer.renderHUDElement(x + SLOT_SIZE - 3, startY, 3, SLOT_SIZE, new Vector3f(1.0f, 1.0f, 1.0f));
            }
        }
    }

    private Vector3f getItemColor(ItemType type) {
        return switch (type) {
            case WAND -> new Vector3f(0.3f, 0.5f, 0.9f);
            case HEALTH_POTION -> new Vector3f(0.2f, 0.8f, 0.3f);
            case KEY -> new Vector3f(0.9f, 0.8f, 0.2f);
        };
    }
}
