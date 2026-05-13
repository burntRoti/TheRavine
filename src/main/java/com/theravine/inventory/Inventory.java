package com.theravine.inventory;

import com.theravine.util.Constants;

/**
 * Player inventory with a fixed number of slots.
 */
public class Inventory {

    private final Item[] slots;
    private int selectedSlot;

    /**
     * Creates an empty inventory.
     */
    public Inventory() {
        this.slots = new Item[Constants.MAX_INVENTORY_SLOTS];
        this.selectedSlot = 0;
    }

    /**
     * Adds an item to the first empty slot.
     *
     * @param item the item to add
     * @return true if added successfully
     */
    public boolean addItem(Item item) {
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] == null) {
                slots[i] = item;
                return true;
            }
        }
        return false;
    }

    /**
     * Removes the item in the given slot.
     *
     * @param slot slot index
     */
    public void removeItem(int slot) {
        if (slot >= 0 && slot < slots.length) {
            slots[slot] = null;
        }
    }

    /**
     * @param slot slot index
     * @return item in slot, or null
     */
    public Item getItem(int slot) {
        if (slot >= 0 && slot < slots.length) {
            return slots[slot];
        }
        return null;
    }

    /**
     * @return currently selected slot index
     */
    public int getSelectedSlot() {
        return selectedSlot;
    }

    /**
     * Selects a slot.
     *
     * @param slot slot index (0-based)
     */
    public void selectSlot(int slot) {
        if (slot >= 0 && slot < slots.length) {
            this.selectedSlot = slot;
        }
    }

    /**
     * @return total number of slots
     */
    public int getSlotCount() {
        return slots.length;
    }

    /**
     * Checks if the inventory is full.
     *
     * @return true if no empty slots
     */
    public boolean isFull() {
        for (Item slot : slots) {
            if (slot == null) {
                return false;
            }
        }
        return true;
    }
}
