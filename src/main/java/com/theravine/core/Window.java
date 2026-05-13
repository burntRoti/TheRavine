package com.theravine.core;

import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryStack;

import java.nio.IntBuffer;

import static org.lwjgl.glfw.Callbacks.glfwFreeCallbacks;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.system.MemoryStack.stackPush;
import static org.lwjgl.system.MemoryUtil.NULL;

import com.theravine.util.Constants;

/**
 * GLFW window management.
 * Creates the window, sets up the OpenGL context, and handles fullscreen toggle.
 */
public class Window {

    private long windowHandle;
    private int width;
    private int height;
    private boolean resized;
    private boolean fullscreen;
    private int prevWidth;
    private int prevHeight;
    private int prevPosX;
    private int prevPosY;

    private static final java.util.logging.Logger LOGGER =
            java.util.logging.Logger.getLogger(Window.class.getName());

    /**
     * Initializes GLFW and creates the window.
     */
    public void init() {
        LOGGER.info("Initializing GLFW window");

        GLFWErrorCallback.createPrint(System.err).set();

        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);

        this.width = Constants.WINDOW_WIDTH;
        this.height = Constants.WINDOW_HEIGHT;

        windowHandle = glfwCreateWindow(width, height, Constants.WINDOW_TITLE, NULL, NULL);
        if (windowHandle == NULL) {
            throw new RuntimeException("Failed to create the GLFW window");
        }

        glfwSetFramebufferSizeCallback(windowHandle, (win, w, h) -> {
            this.width = w;
            this.height = h;
            this.resized = true;
        });

        try (MemoryStack stack = stackPush()) {
            IntBuffer pWidth = stack.mallocInt(1);
            IntBuffer pHeight = stack.mallocInt(1);
            glfwGetWindowSize(windowHandle, pWidth, pHeight);
            GLFWVidMode vidMode = glfwGetVideoMode(glfwGetPrimaryMonitor());
            if (vidMode != null) {
                glfwSetWindowPos(
                        windowHandle,
                        (vidMode.width() - pWidth.get(0)) / 2,
                        (vidMode.height() - pHeight.get(0)) / 2
                );
            }
        }

        glfwMakeContextCurrent(windowHandle);
        glfwSwapInterval(1);
        glfwShowWindow(windowHandle);
        glfwFocusWindow(windowHandle);

        GL.createCapabilities();

        LOGGER.info("Window created: " + width + "x" + height);
    }

    /**
     * Swaps front and back buffers.
     */
    public void swapBuffers() {
        glfwSwapBuffers(windowHandle);
    }

    /**
     * Polls for window events.
     */
    public void pollEvents() {
        glfwPollEvents();
    }

    /**
     * @return true if the window should close
     */
    public boolean shouldClose() {
        return glfwWindowShouldClose(windowHandle);
    }

    /**
     * Sets the window to close.
     */
    public void setShouldClose(boolean shouldClose) {
        glfwSetWindowShouldClose(windowHandle, shouldClose);
    }

    /**
     * @return the GLFW window handle
     */
    public long getHandle() {
        return windowHandle;
    }

    /**
     * @return current framebuffer width
     */
    public int getWidth() {
        return width;
    }

    /**
     * @return current framebuffer height
     */
    public int getHeight() {
        return height;
    }

    /**
     * @return true if the window was resized this frame
     */
    public boolean isResized() {
        boolean r = resized;
        resized = false;
        return r;
    }

    /**
     * Toggles fullscreen mode.
     */
    public void toggleFullscreen() {
        fullscreen = !fullscreen;
        long monitor = glfwGetPrimaryMonitor();
        GLFWVidMode mode = glfwGetVideoMode(monitor);
        if (mode == null) return;

        if (fullscreen) {
            prevWidth = width;
            prevHeight = height;
            try (MemoryStack stack = stackPush()) {
                IntBuffer x = stack.mallocInt(1);
                IntBuffer y = stack.mallocInt(1);
                glfwGetWindowPos(windowHandle, x, y);
                prevPosX = x.get(0);
                prevPosY = y.get(0);
            }
            glfwSetWindowMonitor(windowHandle, monitor, 0, 0, mode.width(), mode.height(), mode.refreshRate());
        } else {
            glfwSetWindowMonitor(windowHandle, NULL, prevPosX, prevPosY, prevWidth, prevHeight, 0);
        }
    }

    /**
     * Focuses the window.
     */
    public void focus() {
        glfwFocusWindow(windowHandle);
    }

    /**
     * Destroys the window and terminates GLFW.
     */
    public void cleanup() {
        LOGGER.info("Destroying window");
        glfwFreeCallbacks(windowHandle);
        glfwDestroyWindow(windowHandle);
        glfwTerminate();
        glfwSetErrorCallback(null).free();
    }
}
