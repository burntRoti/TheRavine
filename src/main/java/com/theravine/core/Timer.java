package com.theravine.core;

import static org.lwjgl.glfw.GLFW.glfwGetTime;

/**
 * High-precision timer using GLFW time.
 * Provides delta time, FPS, and UPS calculations.
 */
public class Timer {

    private double lastTime;
    private double deltaTime;
    private int fps;
    private int fpsCounter;
    private double fpsTimer;
    private int ups;
    private int upsCounter;
    private double upsTimer;

    /**
     * Resets the timer to the current GLFW time.
     */
    public void reset() {
        lastTime = glfwGetTime();
        deltaTime = 0.0;
        fps = 0;
        fpsCounter = 0;
        fpsTimer = 0.0;
        ups = 0;
        upsCounter = 0;
        upsTimer = 0.0;
    }

    /**
     * Updates the timer and calculates delta time.
     */
    public void update() {
        double currentTime = glfwGetTime();
        deltaTime = currentTime - lastTime;
        lastTime = currentTime;

        fpsTimer += deltaTime;
        upsTimer += deltaTime;

        fpsCounter++;
        if (fpsTimer >= 1.0) {
            fps = fpsCounter;
            fpsCounter = 0;
            fpsTimer -= 1.0;
        }
    }

    /**
     * Signals that an update tick has occurred (for UPS counting).
     */
    public void onUpdateTick() {
        upsCounter++;
        if (upsTimer >= 1.0) {
            ups = upsCounter;
            upsCounter = 0;
            upsTimer -= 1.0;
        }
    }

    /**
     * @return delta time in seconds since last frame
     */
    public double getDeltaTime() {
        return deltaTime;
    }

    /**
     * @return current FPS
     */
    public int getFPS() {
        return fps;
    }

    /**
     * @return current UPS (updates per second)
     */
    public int getUPS() {
        return ups;
    }

    /**
     * @return the current absolute time in seconds from GLFW
     */
    public static double getCurrentTime() {
        return glfwGetTime();
    }
}
