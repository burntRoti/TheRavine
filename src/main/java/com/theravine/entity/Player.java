package com.theravine.entity;

import org.joml.Vector2f;
import org.joml.Vector3f;

import com.theravine.core.InputManager;
import com.theravine.graphics.Camera;
import com.theravine.inventory.Inventory;
import com.theravine.inventory.Item;
import com.theravine.inventory.ItemType;
import com.theravine.physics.AABB;
import com.theravine.physics.CollisionDetector;
import com.theravine.util.Constants;

import java.util.List;

import static org.lwjgl.glfw.GLFW.*;

/**
 * The player entity with first-person camera, health, inventory, and combat.
 */
public class Player extends Entity {

    private final Camera camera;
    private int health;
    private final AABB localAABB;
    private final Inventory inventory;
    private float attackCooldown;
    private boolean torchActive;

    /**
     * Creates the player at the given spawn position.
     *
     * @param spawnPosition feet position
     */
    public Player(Vector3f spawnPosition) {
        super(spawnPosition);
        this.camera = new Camera(new Vector3f(spawnPosition).add(0.0f, Constants.PLAYER_HEIGHT, 0.0f));
        this.health = Constants.MAX_HEALTH;
        this.localAABB = new AABB(
                new Vector3f(-0.3f, 0.0f, -0.3f),
                new Vector3f(0.3f, Constants.PLAYER_HEIGHT, 0.3f)
        );
        this.boundingBox = localAABB;
        this.inventory = new Inventory();
        this.inventory.addItem(new Item(ItemType.WAND));
        this.attackCooldown = 0.0f;
        this.torchActive = true;
    }

    /**
     * Processes input and updates movement with collision.
     *
     * @param input the input manager
     * @param walls list of wall AABBs
     * @param dt    delta time
     */
    public void processInput(InputManager input, List<AABB> walls, float dt) {
        if (!isAlive()) {
            return;
        }

        Vector3f move = new Vector3f();

        if (input.isKeyDown(GLFW_KEY_W)) {
            move.add(camera.getFront());
        }
        if (input.isKeyDown(GLFW_KEY_S)) {
            move.sub(camera.getFront());
        }
        if (input.isKeyDown(GLFW_KEY_A)) {
            move.sub(camera.getRight());
        }
        if (input.isKeyDown(GLFW_KEY_D)) {
            move.add(camera.getRight());
        }

        move.y = 0.0f;

        if (move.lengthSquared() > 0.0f) {
            move.normalize().mul(Constants.PLAYER_SPEED * dt);
            Vector3f desiredPos = new Vector3f(position).add(move);
            position = CollisionDetector.resolvePlayerMovement(position, desiredPos, localAABB, walls);
        }

        if (input.isMouseCaptured()) {
            Vector2f delta = input.getMouseDelta();
            camera.updateRotation(delta.x, delta.y);
        }

        camera.getPosition().set(position).add(0.0f, Constants.PLAYER_HEIGHT, 0.0f);

        // Slot selection
        if (input.isKeyPressed(GLFW_KEY_1)) inventory.selectSlot(0);
        if (input.isKeyPressed(GLFW_KEY_2)) inventory.selectSlot(1);
        if (input.isKeyPressed(GLFW_KEY_3)) inventory.selectSlot(2);

        attackCooldown -= dt;
    }

    /**
     * Attempts to fire a projectile.
     *
     * @return a new projectile, or null if on cooldown
     */
    public Projectile attack() {
        if (attackCooldown <= 0.0f && isAlive()) {
            attackCooldown = Constants.FIREBALL_COOLDOWN;
            Vector3f spawnPos = new Vector3f(camera.getPosition())
                    .add(new Vector3f(camera.getFront()).mul(0.5f));
            return new Projectile(spawnPos, camera.getFront(), Constants.FIREBALL_SPEED, Constants.FIREBALL_DAMAGE);
        }
        return null;
    }

    /**
     * Toggles the wand torch mode.
     */
    public void toggleTorch() {
        torchActive = !torchActive;
    }

    /**
     * @return true if the torch is active
     */
    public boolean isTorchActive() {
        return torchActive;
    }

    /**
     * Attempts to use the selected inventory item.
     */
    public void useSelectedItem() {
        Item item = inventory.getItem(inventory.getSelectedSlot());
        if (item != null && item.getType() == ItemType.HEALTH_POTION) {
            heal(25);
            inventory.removeItem(inventory.getSelectedSlot());
        }
    }

    /**
     * Attempts to pick up a nearby item entity.
     *
     * @param items list of item entities in the world
     * @return the picked up entity, or null
     */
    public ItemEntity interact(List<ItemEntity> items) {
        ItemEntity nearest = null;
        float nearestDist = Constants.INTERACT_RANGE;

        for (ItemEntity item : items) {
            if (!item.isActive()) continue;
            float dist = position.distance(item.getPosition());
            if (dist < nearestDist) {
                nearest = item;
                nearestDist = dist;
            }
        }

        if (nearest != null) {
            boolean added = inventory.addItem(new Item(nearest.getItemType()));
            if (added) {
                nearest.setActive(false);
                return nearest;
            }
        }
        return null;
    }

    /**
     * Applies damage to the player.
     *
     * @param damage amount of damage
     */
    public void takeDamage(int damage) {
        health -= damage;
        if (health < 0) {
            health = 0;
        }
    }

    /**
     * Heals the player.
     *
     * @param amount heal amount
     */
    public void heal(int amount) {
        health += amount;
        if (health > Constants.MAX_HEALTH) {
            health = Constants.MAX_HEALTH;
        }
    }

    public Camera getCamera() {
        return camera;
    }

    public int getHealth() {
        return health;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public Inventory getInventory() {
        return inventory;
    }
}
