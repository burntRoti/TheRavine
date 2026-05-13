package com.theravine.core;

import com.theravine.graphics.Renderer;
import com.theravine.state.DeathState;
import com.theravine.util.Constants;
import com.theravine.state.GameStateManager;
import com.theravine.state.MenuState;
import com.theravine.state.PlayState;
import com.theravine.state.VictoryState;
import com.theravine.ui.FontRenderer;

import java.util.logging.Logger;

/**
 * Fixed-timestep game loop with state management.
 */
public class GameLoop {

    private static final Logger LOGGER = Logger.getLogger(GameLoop.class.getName());

    private final Window window;
    private final Timer timer;
    private InputManager input;
    private final Renderer renderer;
    private final GameStateManager stateManager;
    private final PlayState playState;
    private final FontRenderer fontRenderer;

    private boolean running = false;
    private double accumulator = 0.0f;

    public GameLoop(Window window, Renderer renderer) {
        this.window = window;
        this.renderer = renderer;
        this.timer = new Timer();
        this.stateManager = new GameStateManager();
        this.playState = new PlayState(renderer);
        this.fontRenderer = new FontRenderer();
    }

    public void start() throws Exception {
        LOGGER.info("Starting game loop");
        renderer.init();
        renderer.resize(window.getWidth(), window.getHeight());

        // Load system font
        fontRenderer.loadSystemFont();

        // Register states
        stateManager.registerState("MENU", new MenuState());
        stateManager.registerState("PLAY", playState);
        stateManager.registerState("DEATH", new DeathState());
        stateManager.registerState("VICTORY", new VictoryState());
        stateManager.setState("MENU");

        this.input = new InputManager(window.getHandle());
        timer.reset();
        running = true;

        while (running && !window.shouldClose()) {
            // 1. Reset one-shot input flags and mouse delta
            input.reset();

            // 2. Process GLFW events (callbacks fire here, setting input flags)
            window.pollEvents();

            // 3. Timing
            timer.update();
            double deltaTime = timer.getDeltaTime();
            accumulator += deltaTime;

            // 4. Read input (flags are fresh from pollEvents callbacks)
            stateManager.getCurrentState().handleInput(input, (float) deltaTime);

            // 5. Fixed-timestep updates
            while (accumulator >= Constants.TICK_RATE) {
                stateManager.getCurrentState().update(Constants.TICK_RATE);
                accumulator -= Constants.TICK_RATE;
                timer.onUpdateTick();
            }

            // 6. Render
            float interpolation = (float) (accumulator / Constants.TICK_RATE);
            stateManager.getCurrentState().render(renderer, window, fontRenderer);

            // 7. Swap buffers
            window.swapBuffers();

            // 8. Handle resizes
            if (window.isResized()) {
                renderer.resize(window.getWidth(), window.getHeight());
            }

            // 9. State transitions
            handleStateTransitions();
        }

        LOGGER.info("Game loop ended");
    }

    private void handleStateTransitions() {
        String current = stateManager.getCurrentStateName();

        if ("MENU".equals(current)) {
            MenuState menu = (MenuState) stateManager.getCurrentState();
            if (menu.isStartRequested()) {
                playState.setLevel(1);
                setGameplayState("PLAY");
            }
        } else if ("PLAY".equals(current)) {
            if (playState.isPlayerDied()) {
                setMenuState("DEATH");
            } else if (playState.isLevelCompleted()) {
                if (playState.getCurrentLevelNumber() < 4) {
                    playState.setLevel(playState.getCurrentLevelNumber() + 1);
                    setGameplayState("PLAY");
                } else {
                    setMenuState("VICTORY");
                }
            }
        } else if ("DEATH".equals(current)) {
            DeathState death = (DeathState) stateManager.getCurrentState();
            if (death.isRetryRequested()) {
                playState.setLevel(playState.getCurrentLevelNumber());
                setGameplayState("PLAY");
            } else if (death.isMenuRequested()) {
                setMenuState("MENU");
            }
        } else if ("VICTORY".equals(current)) {
            VictoryState victory = (VictoryState) stateManager.getCurrentState();
            if (victory.isMenuRequested()) {
                setMenuState("MENU");
            }
        }
    }

    private void setGameplayState(String name) {
        stateManager.setState(name);
        input.captureMouse();
        window.focus();
    }

    private void setMenuState(String name) {
        stateManager.setState(name);
        input.releaseMouse();
    }

    public void stop() {
        running = false;
    }

    public void cleanup() {
        LOGGER.info("Cleaning up game loop");
        stateManager.getCurrentState().exit();
        fontRenderer.cleanup();
        renderer.cleanup();
        window.cleanup();
    }
}
