package com.theravine.core;

import org.joml.Vector2f;

import static org.lwjgl.glfw.GLFW.*;

/**
 * Manages all GLFW input callbacks and provides query methods for key and mouse state.
 * This is the ONLY class that registers GLFW input callbacks.
 */
public class InputManager {

    private final long windowHandle;
    private final boolean[] keysDown = new boolean[GLFW_KEY_LAST + 1];
    private final boolean[] keysPressed = new boolean[GLFW_KEY_LAST + 1];
    private final boolean[] mouseDown = new boolean[GLFW_MOUSE_BUTTON_LAST + 1];
    private final boolean[] mousePressed = new boolean[GLFW_MOUSE_BUTTON_LAST + 1];
    private final Vector2f mouseDelta = new Vector2f();
    private double lastMouseX;
    private double lastMouseY;
    private boolean firstMouse = true;
    private boolean mouseCaptured = false;

    /**
     * Creates the InputManager and registers GLFW callbacks.
     *
     * @param windowHandle the GLFW window handle
     */
    public InputManager(long windowHandle) {
        this.windowHandle = windowHandle;
        registerCallbacks();
    }

    private void registerCallbacks() {
        glfwSetKeyCallback(windowHandle, (window, key, scancode, action, mods) -> {
            if (key >= 0 && key < keysDown.length) {
                if (action == GLFW_PRESS) {
                    keysDown[key] = true;
                    keysPressed[key] = true;
                } else if (action == GLFW_RELEASE) {
                    keysDown[key] = false;
                }
            }
            if (key == GLFW_KEY_ESCAPE && action == GLFW_PRESS) {
                toggleMouseCapture();
            }
        });

        glfwSetCursorPosCallback(windowHandle, (window, xpos, ypos) -> {
            if (firstMouse) {
                lastMouseX = xpos;
                lastMouseY = ypos;
                firstMouse = false;
            }
            double dx = xpos - lastMouseX;
            double dy = lastMouseY - ypos; // inverted Y
            lastMouseX = xpos;
            lastMouseY = ypos;
            mouseDelta.x += (float) dx;
            mouseDelta.y += (float) dy;
        });

        glfwSetMouseButtonCallback(windowHandle, (window, button, action, mods) -> {
            if (button >= 0 && button < mouseDown.length) {
                if (action == GLFW_PRESS) {
                    mouseDown[button] = true;
                    mousePressed[button] = true;
                } else if (action == GLFW_RELEASE) {
                    mouseDown[button] = false;
                }
            }
        });
    }

    /**
     * Captures the mouse cursor for first-person look.
     */
    public void captureMouse() {
        if (!mouseCaptured) {
            glfwSetInputMode(windowHandle, GLFW_CURSOR, GLFW_CURSOR_DISABLED);
            mouseCaptured = true;
            firstMouse = true;
        }
    }

    /**
     * Releases the mouse cursor.
     */
    public void releaseMouse() {
        if (mouseCaptured) {
            glfwSetInputMode(windowHandle, GLFW_CURSOR, GLFW_CURSOR_NORMAL);
            mouseCaptured = false;
        }
    }

    /**
     * Toggles mouse capture state.
     */
    public void toggleMouseCapture() {
        if (mouseCaptured) {
            releaseMouse();
        } else {
            captureMouse();
        }
    }

    /**
     * @return true if the mouse is currently captured
     */
    public boolean isMouseCaptured() {
        return mouseCaptured;
    }

    /**
     * @param key GLFW key code
     * @return true if the key is currently held down
     */
    public boolean isKeyDown(int key) {
        if (key >= 0 && key < keysDown.length) {
            return keysDown[key];
        }
        return false;
    }

    /**
     * @param key GLFW key code
     * @return true if the key was pressed this frame (one-shot)
     */
    public boolean isKeyPressed(int key) {
        if (key >= 0 && key < keysPressed.length) {
            boolean pressed = keysPressed[key];
            keysPressed[key] = false;
            return pressed;
        }
        return false;
    }

    /**
     * @param button GLFW mouse button code
     * @return true if the button is currently held down
     */
    public boolean isMouseButtonDown(int button) {
        if (button >= 0 && button < mouseDown.length) {
            return mouseDown[button];
        }
        return false;
    }

    /**
     * @param button GLFW mouse button code
     * @return true if the button was pressed this frame (one-shot)
     */
    public boolean isMouseButtonPressed(int button) {
        if (button >= 0 && button < mousePressed.length) {
            boolean pressed = mousePressed[button];
            mousePressed[button] = false;
            return pressed;
        }
        return false;
    }

    /**
     * @return the accumulated mouse delta since last call, then resets it
     */
    public Vector2f getMouseDelta() {
        Vector2f delta = new Vector2f(mouseDelta);
        mouseDelta.set(0, 0);
        return delta;
    }

    /**
     * Resets pressed keys and buttons (call at end of frame).
     */
    public void reset() {
        for (int i = 0; i < keysPressed.length; i++) {
            keysPressed[i] = false;
        }
        for (int i = 0; i < mousePressed.length; i++) {
            mousePressed[i] = false;
        }
        mouseDelta.set(0, 0);
    }
}
