package com.theravine.core;

import com.theravine.graphics.Renderer;

import java.util.logging.Logger;

/**
 * Entry point for The Ravine.
 * Initializes systems and starts the game loop.
 */
public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        LOGGER.info("Starting The Ravine v0.1.0");

        Window window = new Window();
        Renderer renderer = new Renderer();
        GameLoop gameLoop = new GameLoop(window, renderer);

        try {
            window.init();
            gameLoop.start();
        } catch (Exception e) {
            LOGGER.severe("Fatal error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            gameLoop.cleanup();
            LOGGER.info("The Ravine shut down");
        }
    }
}
