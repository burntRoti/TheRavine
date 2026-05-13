package com.theravine.state;

import org.joml.Vector3f;

import com.theravine.core.InputManager;
import com.theravine.core.Window;
import com.theravine.dialogue.DialogueManager;
import com.theravine.entity.Enemy;
import com.theravine.entity.ItemEntity;
import com.theravine.entity.Player;
import com.theravine.entity.Projectile;
import com.theravine.entity.Wizard;
import com.theravine.graphics.PointLight;
import com.theravine.graphics.Renderer;
import com.theravine.inventory.ItemType;
import com.theravine.ui.HUD;
import com.theravine.util.Constants;
import com.theravine.world.Level;
import com.theravine.world.LevelLoader;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Logger;

import static org.lwjgl.glfw.GLFW.*;

/**
 * Active gameplay state for Levels 1-4.
 */
public class PlayState implements GameState {

    private static final Logger LOGGER = Logger.getLogger(PlayState.class.getName());

    private final Renderer renderer;
    private final HUD hud;
    private DialogueManager dialogueManager;

    private Level level;
    private Player player;
    private Wizard wizard;
    private int currentLevelNumber;
    private boolean levelCompleted;
    private boolean playerDied;
    private boolean bossDefeated;

    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<ItemEntity> items = new ArrayList<>();

    private float exitCheckTimer = 0.0f;

    public PlayState(Renderer renderer) {
        this.renderer = renderer;
        this.hud = new HUD();
        this.dialogueManager = new DialogueManager();
        this.currentLevelNumber = 1;
    }

    public void setLevel(int levelNumber) {
        this.currentLevelNumber = levelNumber;
    }

    @Override
    public void enter() {
        LOGGER.info("Entering PlayState for level " + currentLevelNumber);
        try {
            loadLevel(currentLevelNumber);
        } catch (Exception e) {
            LOGGER.severe("Failed to load level: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        levelCompleted = false;
        playerDied = false;
        bossDefeated = false;
        exitCheckTimer = 0.0f;
        LOGGER.info("Level " + currentLevelNumber + " loaded successfully. Player at " + player.getPosition());
    }

    private void loadLevel(int levelNum) throws Exception {
        cleanupLevel();
        level = LevelLoader.load("levels/level_" + levelNum + ".json");
        player = new Player(level.getPlayerSpawn());
        enemies.clear();
        items.clear();
        projectiles.clear();

        for (Vector3f pos : level.getEnemySpawns()) {
            enemies.add(new Enemy(pos));
        }

        for (Level.ItemSpawn spawn : level.getItemSpawns()) {
            items.add(new ItemEntity(spawn.position, spawn.type));
        }

        if (levelNum == 4) {
            List<Vector3f> teleports = new ArrayList<>();
            teleports.add(new Vector3f(15, 0, 15));
            teleports.add(new Vector3f(35, 0, 15));
            teleports.add(new Vector3f(15, 0, 35));
            teleports.add(new Vector3f(35, 0, 35));
            wizard = new Wizard(new Vector3f(25, 0, 25), teleports);
        } else {
            wizard = null;
        }

        if (levelNum == 1) {
            try {
                dialogueManager.loadDialogue("dialogues/level_1_dialogue.json");
                LOGGER.info("Dialogue loaded for level 1");
            } catch (Exception e) {
                LOGGER.warning("Dialogue load failed: " + e.getMessage() + " — continuing without dialogue");
                dialogueManager = new DialogueManager(); // reset to inactive
            }
        }
    }

    private void cleanupLevel() {
        for (Projectile p : projectiles) {
            p.cleanup();
        }
        for (Enemy e : enemies) {
            e.cleanup();
        }
        for (ItemEntity item : items) {
            item.cleanup();
        }
        if (wizard != null) {
            wizard.cleanup();
        }
        if (level != null) {
            level.cleanup();
        }
    }

    @Override
    public void handleInput(InputManager input, float dt) {
        if (dialogueManager.isActive()) {
            // Accept ANY key press or mouse click to advance dialogue
            if (anyKeyPressed(input) || input.isMouseButtonPressed(GLFW_MOUSE_BUTTON_LEFT)
                    || input.isMouseButtonPressed(GLFW_MOUSE_BUTTON_RIGHT)) {
                String action = dialogueManager.advance();
                if ("GIVE_WAND".equals(action)) {
                    // Wand already given at start
                }
            }
            return;
        }

        player.processInput(input, level.getWallAABBs(), dt);

        if (input.isKeyPressed(GLFW_KEY_E)) {
            player.interact(items);
        }

        if (input.isMouseButtonPressed(GLFW_MOUSE_BUTTON_LEFT)) {
            Projectile p = player.attack();
            if (p != null) {
                projectiles.add(p);
            }
        }

        if (input.isMouseButtonPressed(GLFW_MOUSE_BUTTON_RIGHT)) {
            player.toggleTorch();
        }
    }

    private boolean anyKeyPressed(InputManager input) {
        // Check common keys
        return input.isKeyPressed(GLFW_KEY_E)
                || input.isKeyPressed(GLFW_KEY_SPACE)
                || input.isKeyPressed(GLFW_KEY_ENTER)
                || input.isKeyPressed(GLFW_KEY_W)
                || input.isKeyPressed(GLFW_KEY_A)
                || input.isKeyPressed(GLFW_KEY_S)
                || input.isKeyPressed(GLFW_KEY_D);
    }

    @Override
    public void update(float dt) {
        dialogueManager.update(dt);

        if (dialogueManager.isActive()) {
            return;
        }

        if (!player.isAlive()) {
            playerDied = true;
            return;
        }

        Iterator<Projectile> projIter = projectiles.iterator();
        while (projIter.hasNext()) {
            Projectile p = projIter.next();
            p.update(dt, level.getWallAABBs(), enemies);
            if (!p.isActive()) {
                p.cleanup();
                projIter.remove();
            }
        }

        for (Enemy enemy : enemies) {
            enemy.update(dt, player, level.getWallAABBs());
        }

        if (wizard != null && wizard.isActive()) {
            List<Projectile> bossShots = wizard.update(dt, player, level.getWallAABBs());
            projectiles.addAll(bossShots);
        }

        if (wizard != null && !wizard.isActive() && !bossDefeated) {
            bossDefeated = true;
        }

        exitCheckTimer += dt;
        if (exitCheckTimer >= 0.5f) {
            exitCheckTimer = 0.0f;
            checkExit();
        }

        enemies.removeIf(e -> !e.isActive());
    }

    private void checkExit() {
        if (!level.hasExit()) {
            return;
        }
        float dist = player.getPosition().distance(level.getExitPosition());
        if (dist < 2.0f) {
            if (currentLevelNumber < 4) {
                levelCompleted = true;
            } else if (bossDefeated) {
                levelCompleted = true;
            }
        }
    }

    @Override
    public void render(Renderer renderer, Window window, com.theravine.ui.FontRenderer font) {
        renderer.clear();

        if (player.isTorchActive()) {
            PointLight torch = new PointLight(
                    player.getCamera().getPosition(),
                    new Vector3f(1.0f, 0.7f, 0.4f),
                    Constants.TORCH_RADIUS,
                    Constants.TORCH_INTENSITY
            );
            renderer.clearLights();
            renderer.addPointLight(torch);
        } else {
            renderer.clearLights();
        }

        for (Projectile p : projectiles) {
            if (p.isActive()) {
                renderer.addPointLight(new PointLight(
                        p.getPosition(),
                        new Vector3f(1.0f, 0.4f, 0.1f),
                        1.5f,
                        0.8f
                ));
            }
        }

        renderer.beginFrame(player.getCamera());
        level.render(renderer);

        for (Projectile p : projectiles) {
            p.render(renderer);
        }

        for (Enemy enemy : enemies) {
            enemy.render(renderer);
        }

        for (ItemEntity item : items) {
            if (item.isActive()) {
                item.render(renderer);
            }
        }

        if (wizard != null) {
            wizard.render(renderer);
        }

        renderer.endFrame();

        int bossHealth = wizard != null && wizard.isActive() ? wizard.getHealth() : 0;
        hud.render(renderer, window.getWidth(), window.getHeight(),
                player.getHealth(), player.getInventory(), bossHealth, Constants.BOSS_MAX_HEALTH,
                dialogueManager, Constants.TICK_RATE);
    }

    @Override
    public void exit() {
        cleanupLevel();
    }

    public boolean isLevelCompleted() {
        return levelCompleted;
    }

    public boolean isPlayerDied() {
        return playerDied;
    }

    public boolean isBossDefeated() {
        return bossDefeated;
    }

    public int getCurrentLevelNumber() {
        return currentLevelNumber;
    }
}
