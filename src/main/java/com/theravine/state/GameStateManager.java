package com.theravine.state;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages switching between game states.
 */
public class GameStateManager {

    private final Map<String, GameState> states = new HashMap<>();
    private GameState currentState;
    private String currentStateName;

    /**
     * Registers a state.
     *
     * @param name  state identifier
     * @param state the state instance
     */
    public void registerState(String name, GameState state) {
        states.put(name, state);
    }

    /**
     * Switches to the given state.
     *
     * @param name state identifier
     */
    public void setState(String name) {
        if (currentState != null) {
            currentState.exit();
        }
        currentState = states.get(name);
        currentStateName = name;
        if (currentState != null) {
            currentState.enter();
        }
    }

    /**
     * @return the current active state
     */
    public GameState getCurrentState() {
        return currentState;
    }

    /**
     * @return the current state name
     */
    public String getCurrentStateName() {
        return currentStateName;
    }
}
