package com.theravine.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for game constants.
 */
public class ConstantsTest {

    @Test
    public void testPlayerConstants() {
        assertEquals(1.8f, Constants.PLAYER_HEIGHT, 0.001f);
        assertEquals(4.0f, Constants.PLAYER_SPEED, 0.001f);
        assertEquals(0.15f, Constants.MOUSE_SENSITIVITY, 0.001f);
        assertEquals(100, Constants.MAX_HEALTH);
        assertEquals(3, Constants.MAX_INVENTORY_SLOTS);
    }

    @Test
    public void testLightingConstants() {
        assertEquals(8.0f, Constants.TORCH_RADIUS, 0.001f);
        assertEquals(2.5f, Constants.TORCH_INTENSITY, 0.001f);
        assertEquals(0.08f, Constants.AMBIENT_DARKNESS, 0.001f);
    }

    @Test
    public void testCombatConstants() {
        assertEquals(12.0f, Constants.FIREBALL_SPEED, 0.001f);
        assertEquals(15, Constants.FIREBALL_DAMAGE);
        assertEquals(0.8f, Constants.FIREBALL_COOLDOWN, 0.001f);
        assertEquals(10, Constants.ENEMY_DAMAGE);
        assertEquals(3.0f, Constants.ENEMY_SPEED, 0.001f);
    }

    @Test
    public void testBossConstants() {
        assertEquals(300, Constants.BOSS_MAX_HEALTH);
        assertEquals(8.0f, Constants.BOSS_FIREBALL_SPEED, 0.001f);
        assertEquals(20, Constants.BOSS_FIREBALL_DAMAGE);
    }

    @Test
    public void testInteractionConstants() {
        assertEquals(2.0f, Constants.INTERACT_RANGE, 0.001f);
        assertEquals(3.0f, Constants.DIALOGUE_TRIGGER_RANGE, 0.001f);
    }

    @Test
    public void testTimingConstants() {
        assertEquals(1.0f / 60.0f, Constants.TICK_RATE, 0.0001f);
        assertEquals(0.1f, Constants.NEAR_PLANE, 0.001f);
        assertEquals(100.0f, Constants.FAR_PLANE, 0.001f);
    }
}
