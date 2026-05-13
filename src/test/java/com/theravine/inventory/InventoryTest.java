package com.theravine.inventory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the inventory system.
 */
public class InventoryTest {

    @Test
    public void testAddItemToEmptySlot() {
        Inventory inv = new Inventory();
        assertTrue(inv.addItem(new Item(ItemType.WAND)));
        assertNotNull(inv.getItem(0));
        assertEquals(ItemType.WAND, inv.getItem(0).getType());
    }

    @Test
    public void testInventoryFull() {
        Inventory inv = new Inventory();
        inv.addItem(new Item(ItemType.WAND));
        inv.addItem(new Item(ItemType.HEALTH_POTION));
        inv.addItem(new Item(ItemType.KEY));
        assertTrue(inv.isFull());
        assertFalse(inv.addItem(new Item(ItemType.HEALTH_POTION)));
    }

    @Test
    public void testSelectSlot() {
        Inventory inv = new Inventory();
        inv.selectSlot(1);
        assertEquals(1, inv.getSelectedSlot());
        inv.selectSlot(5); // out of bounds
        assertEquals(1, inv.getSelectedSlot());
    }

    @Test
    public void testRemoveItem() {
        Inventory inv = new Inventory();
        inv.addItem(new Item(ItemType.HEALTH_POTION));
        inv.removeItem(0);
        assertNull(inv.getItem(0));
    }

    @Test
    public void testGetItemOutOfBounds() {
        Inventory inv = new Inventory();
        assertNull(inv.getItem(-1));
        assertNull(inv.getItem(10));
    }
}
