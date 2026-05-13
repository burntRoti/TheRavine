package com.theravine.inventory;

/**
 * Represents a single item instance.
 */
public class Item {

    private final ItemType type;

    /**
     * Creates an item.
     *
     * @param type the item type
     */
    public Item(ItemType type) {
        this.type = type;
    }

    public ItemType getType() {
        return type;
    }
}
