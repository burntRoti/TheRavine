package com.theravine.state;

import com.theravine.core.InputManager;
import com.theravine.core.Window;
import com.theravine.graphics.Renderer;

/**
 * Interface for all game states.
 */
public interface GameState {

    /**
     * Called when entering this state.
     */
    void enter();

    /**
     * Processes input for this state.
     *
     * @param input the input manager
     * @param dt    delta time
     */
    void handleInput(InputManager input, float dt);

    /**
     * Updates logic.
     *
     * @param dt delta time
     */
    void update(float dt);

    /**
     * Renders the state.
     *
     * @param renderer     the renderer
     * @param window       the window
     * @param fontRenderer the font renderer (may be uninitialized)
     */
    void render(Renderer renderer, Window window, com.theravine.ui.FontRenderer fontRenderer);

    /**
     * Called when leaving this state.
     */
    void exit();
}
