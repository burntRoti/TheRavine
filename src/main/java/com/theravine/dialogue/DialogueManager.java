package com.theravine.dialogue;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Loads and manages dialogue scripts from JSON.
 */
public class DialogueManager {

    private final Map<Integer, DialogueNode> nodes = new HashMap<>();
    private DialogueNode currentNode;
    private boolean active;
    private float typewriterTimer;
    private int visibleChars;
    private static final float CHAR_DELAY = 0.03f;

    /**
     * Loads a dialogue script from a classpath resource.
     *
     * @param resourcePath path to JSON dialogue
     * @throws Exception if loading fails
     */
    public void loadDialogue(String resourcePath) throws Exception {
        nodes.clear();
        String json = loadResource(resourcePath);
        JSONObject obj = new JSONObject(json);
        JSONArray nodeArray = obj.getJSONArray("nodes");

        for (int i = 0; i < nodeArray.length(); i++) {
            JSONObject n = nodeArray.getJSONObject(i);
            int id = n.getInt("id");
            String speaker = n.getString("speaker");
            String text = n.getString("text");
            int next = n.optInt("next", -1);
            String action = n.optString("action", null);
            if (action != null && action.isEmpty()) {
                action = null;
            }
            nodes.put(id, new DialogueNode(id, speaker, text, next, action));
        }

        currentNode = nodes.get(0);
        active = currentNode != null;
        typewriterTimer = 0.0f;
        visibleChars = 0;
    }

    private String loadResource(String path) throws Exception {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(path)) {
            if (is == null) {
                throw new RuntimeException("Resource not found: " + path);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }

    /**
     * Advances to the next dialogue node.
     *
     * @return the action string if the current node has one, else null
     */
    public String advance() {
        if (!active || currentNode == null) {
            return null;
        }

        // If still typing, finish immediately
        if (visibleChars < currentNode.getText().length()) {
            visibleChars = currentNode.getText().length();
            return null;
        }

        String action = currentNode.hasAction() ? currentNode.getAction() : null;

        if (currentNode.hasNext()) {
            currentNode = nodes.get(currentNode.getNextId());
            typewriterTimer = 0.0f;
            visibleChars = 0;
        } else {
            active = false;
            currentNode = null;
        }

        return action;
    }

    /**
     * Updates the typewriter effect.
     *
     * @param dt delta time
     */
    public void update(float dt) {
        if (!active || currentNode == null) {
            return;
        }

        typewriterTimer += dt;
        while (typewriterTimer >= CHAR_DELAY && visibleChars < currentNode.getText().length()) {
            visibleChars++;
            typewriterTimer -= CHAR_DELAY;
        }
    }

    public boolean isActive() {
        return active;
    }

    public DialogueNode getCurrentNode() {
        return currentNode;
    }

    public String getVisibleText() {
        if (currentNode == null) {
            return "";
        }
        return currentNode.getText().substring(0, Math.min(visibleChars, currentNode.getText().length()));
    }

    public boolean isTyping() {
        return currentNode != null && visibleChars < currentNode.getText().length();
    }
}
