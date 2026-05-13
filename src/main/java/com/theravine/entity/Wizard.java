package com.theravine.entity;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.theravine.graphics.Mesh;
import com.theravine.graphics.Renderer;
import com.theravine.physics.AABB;
import com.theravine.util.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The wizard boss with 3 combat phases.
 */
public class Wizard extends Entity {

    private int health;
    public float attackCooldown;
    private float teleportCooldown;
    private int phase;
    private final Random random;
    private final List<Vector3f> teleportPoints;

    private static final AABB LOCAL_AABB = new AABB(
            new Vector3f(-0.5f, 0.0f, -0.5f),
            new Vector3f(0.5f, 2.0f, 0.5f)
    );

    public Wizard(Vector3f position, List<Vector3f> teleportPoints) {
        super(position);
        this.health = Constants.BOSS_MAX_HEALTH;
        this.attackCooldown = 2.0f;
        this.teleportCooldown = 5.0f;
        this.phase = 1;
        this.random = new Random();
        this.teleportPoints = new ArrayList<>(teleportPoints);
        this.scale.set(1.2f);
        this.boundingBox = LOCAL_AABB;
        this.mesh = Mesh.createCube();
    }

    public List<Projectile> update(float dt, Player player, List<AABB> walls) {
        List<Projectile> spawned = new ArrayList<>();
        if (!active || !player.isAlive()) {
            return spawned;
        }

        updatePhase();

        attackCooldown -= dt;
        teleportCooldown -= dt;

        if (teleportCooldown <= 0.0f && phase >= 2) {
            teleport();
            teleportCooldown = phase == 3 ? 2.5f : 4.0f;
        }

        if (attackCooldown <= 0.0f) {
            spawned.addAll(fireAtPlayer(player));
            attackCooldown = getAttackCooldown();
        }

        return spawned;
    }

    private void updatePhase() {
        float pct = (float) health / Constants.BOSS_MAX_HEALTH;
        if (pct > 0.66f) {
            phase = 1;
        } else if (pct > 0.33f) {
            phase = 2;
        } else {
            phase = 3;
        }
    }

    private float getAttackCooldown() {
        return switch (phase) {
            case 1 -> 2.0f;
            case 2 -> 1.5f;
            case 3 -> 0.8f;
            default -> 2.0f;
        };
    }

    private void teleport() {
        if (teleportPoints.isEmpty()) {
            return;
        }
        Vector3f dest = teleportPoints.get(random.nextInt(teleportPoints.size()));
        position.set(dest);
    }

    private List<Projectile> fireAtPlayer(Player player) {
        List<Projectile> shots = new ArrayList<>();
        Vector3f toPlayer = new Vector3f(player.getPosition()).sub(position);
        toPlayer.y = 0.0f;
        float dist = toPlayer.length();
        if (dist > 0.1f) {
            toPlayer.normalize();
        } else {
            toPlayer.set(0, 0, 1);
        }

        int count = phase >= 2 ? 3 : 1;
        for (int i = 0; i < count; i++) {
            Vector3f dir = new Vector3f(toPlayer);
            if (count > 1) {
                float spread = (i - 1) * 0.15f;
                dir.rotateY(spread);
            }
            Vector3f spawn = new Vector3f(position).add(0, 1.5f, 0);
            shots.add(new Projectile(spawn, dir, Constants.BOSS_FIREBALL_SPEED, Constants.BOSS_FIREBALL_DAMAGE));
        }
        return shots;
    }

    public void takeDamage(int damage) {
        health -= damage;
        if (health < 0) {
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

    public int getPhase() {
        return phase;
    }
}
