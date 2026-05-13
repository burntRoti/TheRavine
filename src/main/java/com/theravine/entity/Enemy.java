package com.theravine.entity;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.theravine.graphics.Mesh;
import com.theravine.graphics.Renderer;
import com.theravine.physics.AABB;
import com.theravine.physics.RayCaster;
import com.theravine.util.Constants;

import java.util.List;

/**
 * Stalker enemy — freezes when observed, moves when unseen.
 */
public class Enemy extends Entity {

    private int health;
    private float attackCooldown;
    private boolean glowingEyesVisible;

    private static final float VIEW_ANGLE_COS = (float) Math.cos(Math.toRadians(30.0));
    private static final AABB LOCAL_AABB = new AABB(
            new Vector3f(-0.4f, 0.0f, -0.4f),
            new Vector3f(0.4f, 1.6f, 0.4f)
    );

    /**
     * Creates an enemy at the given position.
     *
     * @param position spawn position
     */
    public Enemy(Vector3f position) {
        super(position);
        this.health = 50;
        this.attackCooldown = 0.0f;
        this.scale.set(0.8f);
        this.boundingBox = LOCAL_AABB;
        this.mesh = Mesh.createCube();
    }

    /**
     * Updates AI, movement, and attack.
     *
     * @param dt     delta time
     * @param player the player
     * @param walls  wall AABBs
     */
    public void update(float dt, Player player, List<AABB> walls) {
        if (!active || !player.isAlive()) {
            return;
        }

        Vector3f toPlayer = new Vector3f(player.getPosition()).sub(position);
        float distance = toPlayer.length();

        // Determine if observed
        boolean observed = checkObserved(player, distance, walls);

        if (!observed && distance > 0.1f) {
            // Move toward player
            Vector3f move = new Vector3f(toPlayer).normalize().mul(Constants.ENEMY_SPEED * dt);
            Vector3f desired = new Vector3f(position).add(move);

            // Simple wall collision
            AABB futureAABB = LOCAL_AABB.offset(desired);
            boolean hitsWall = false;
            for (AABB wall : walls) {
                if (futureAABB.intersects(wall)) {
                    hitsWall = true;
                    break;
                }
            }
            if (!hitsWall) {
                position.set(desired);
            }
        }

        // Attack
        if (distance < 1.0f && attackCooldown <= 0.0f) {
            player.takeDamage(Constants.ENEMY_DAMAGE);
            attackCooldown = 1.0f;
        }
        attackCooldown -= dt;
    }

    private boolean checkObserved(Player player, float distance, List<AABB> walls) {
        if (distance > 20.0f) {
            return false;
        }

        Vector3f toEnemy = new Vector3f(position).sub(player.getCamera().getPosition());
        toEnemy.normalize();

        float dot = player.getCamera().getFront().dot(toEnemy);
        if (dot < VIEW_ANGLE_COS) {
            return false; // outside view cone
        }

        // Line of sight raycast
        float rayDist = RayCaster.castRay(
                player.getCamera().getPosition(),
                toEnemy,
                distance,
                walls
        );
        return rayDist >= distance - 0.2f;
    }

    /**
     * Applies damage to the enemy.
     *
     * @param damage damage amount
     */
    public void takeDamage(int damage) {
        health -= damage;
        if (health <= 0) {
            health = 0;
            active = false;
        }
    }

    @Override
    public void render(Renderer renderer) {
        if (!active) {
            return;
        }
        Matrix4f model = new Matrix4f()
                .translate(position)
                .scale(scale);
        renderer.renderMesh(mesh, model);
    }

    public int getHealth() {
        return health;
    }
}
