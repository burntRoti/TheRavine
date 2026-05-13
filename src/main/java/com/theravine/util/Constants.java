package com.theravine.util;

/**
 * Global game constants. All gameplay values are defined here — never use magic numbers.
 */
public final class Constants {

    // Player
    public static final float PLAYER_HEIGHT = 1.8f;
    public static final float PLAYER_SPEED = 4.0f;
    public static final float MOUSE_SENSITIVITY = 0.15f;
    public static final int   MAX_HEALTH = 100;
    public static final int   MAX_INVENTORY_SLOTS = 3;

    // Lighting
    public static final float TORCH_RADIUS = 8.0f;
    public static final float TORCH_INTENSITY = 2.5f;
    public static final float AMBIENT_DARKNESS = 0.08f;

    // Combat
    public static final float FIREBALL_SPEED = 12.0f;
    public static final int   FIREBALL_DAMAGE = 15;
    public static final float FIREBALL_COOLDOWN = 0.8f;
    public static final int   ENEMY_DAMAGE = 10;
    public static final float ENEMY_SPEED = 3.0f;

    // Boss
    public static final int   BOSS_MAX_HEALTH = 300;
    public static final float BOSS_FIREBALL_SPEED = 8.0f;
    public static final int   BOSS_FIREBALL_DAMAGE = 20;

    // Interaction
    public static final float INTERACT_RANGE = 2.0f;
    public static final float DIALOGUE_TRIGGER_RANGE = 3.0f;

    // Window
    public static final int   WINDOW_WIDTH = 1280;
    public static final int   WINDOW_HEIGHT = 720;
    public static final String WINDOW_TITLE = "The Ravine";
    public static final float FIELD_OF_VIEW = 70.0f;

    // Timing
    public static final float TICK_RATE = 1.0f / 60.0f;
    public static final float NEAR_PLANE = 0.1f;
    public static final float FAR_PLANE = 100.0f;

    private Constants() {} // prevent instantiation
}
