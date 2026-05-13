package com.theravine.dialogue;

/**
 * A single node in a dialogue tree.
 */
public class DialogueNode {

    private final int id;
    private final String speaker;
    private final String text;
    private final int nextId;
    private final String action;

    public DialogueNode(int id, String speaker, String text, int nextId, String action) {
        this.id = id;
        this.speaker = speaker;
        this.text = text;
        this.nextId = nextId;
        this.action = action;
    }

    public int getId() {
        return id;
    }

    public String getSpeaker() {
        return speaker;
    }

    public String getText() {
        return text;
    }

    public int getNextId() {
        return nextId;
    }

    public boolean hasNext() {
        return nextId >= 0;
    }

    public String getAction() {
        return action;
    }

    public boolean hasAction() {
        return action != null && !action.isEmpty();
    }
}
