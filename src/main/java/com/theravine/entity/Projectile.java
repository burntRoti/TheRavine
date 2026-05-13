package com.theravine.entity;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.theravine.graphics.Mesh;
import com.theravine.graphics.Renderer;
import com.theravine.physics.AABB;
import com.theravine.util.Constants;

import java.util.List;

/**
 * A fireball projectile fired by the player or boss.
 */
public class Projectile extends Entity {

    private final Vector3f direction;
    private final float speed;
    private final int damage;
    private float lifetime;

    private static final float PROJECTILE_SIZE = 0.15f;
    private static final float MAX_LIFETIME = 3.0f;

    /**
     * Creates a projectile.
     *
     * @param position  spawn position
     * @param direction normalized direction
     * @param speed     speed in m/s
     * @param damage    damage on hit
     */
    public Projectile(Vector3f position, Vector3f direction, float speed, int damage) {
        super(position);
        this.direction = new Vector3f(direction).normalize();
        this.speed = speed;
        this.damage = damage;
        this.lifetime = MAX_LIFETIME;
        this.scale.set(PROJECTILE_SIZE);
        this.boundingBox = new AABB(
                new Vector3f(-0.5f, -0.5f, -0.5f),
                new Vector3f(0.5f, 0.5f, 0.5f)
        );
        this.mesh = Mesh.createCube();
    }

    /**
     * Updates movement and checks collisions.
     *
     * @param dt     delta time
     * @param walls  wall AABBs
     * @param enemies enemy list
     */
    public void update(float dt, List<AABB> walls, List<Enemy> enemies) {
        if (!active) {
            return;
        }

        Vector3f move = new Vector3f(direction).mul(speed * dt);
        position.add(move);
        lifetime -= dt;

        AABB worldAABB = boundingBox.offset(position);

        // Wall collision
        for (AABB wall : walls) {
            if (worldAABB.intersects(wall)) {
                active = false;
                return;
            }
        }

        // Enemy collision
        for (Enemy enemy : enemies) {
            if (enemy.isActive()) {
                AABB enemyAABB = enemy.getBoundingBox().offset(enemy.getPosition());
                if (worldAABB.intersects(enemyAABB)) {
                    enemy.takeDamage(damage);
                    active = false;
                    return;
                }
            }
        }

        if (lifetime <= 0.0f) {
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

    public boolean isActive() {
        return active;
    }
}
