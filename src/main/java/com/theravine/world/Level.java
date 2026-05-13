package com.theravine.world;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.theravine.graphics.Mesh;
import com.theravine.graphics.Renderer;
import com.theravine.inventory.ItemType;
import com.theravine.physics.AABB;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds all geometry and collision data for a loaded level.
 */
public class Level {

    private Mesh wallMesh;
    private final List<Matrix4f> wallTransforms = new ArrayList<>();
    private final List<Matrix4f> floorTransforms = new ArrayList<>();
    private final List<AABB> wallAABBs = new ArrayList<>();
    private final List<Vector3f> enemySpawns = new ArrayList<>();
    private final List<ItemSpawn> itemSpawns = new ArrayList<>();
    private Vector3f playerSpawn = new Vector3f();
    private Vector3f exitPosition = new Vector3f();

    public void setWallMesh(Mesh mesh) {
        this.wallMesh = mesh;
    }

    public void addWall(Matrix4f transform, AABB aabb) {
        wallTransforms.add(new Matrix4f(transform));
        wallAABBs.add(aabb);
    }

    public void addFloor(Matrix4f transform) {
        floorTransforms.add(new Matrix4f(transform));
    }

    public void addEnemySpawn(Vector3f position) {
        enemySpawns.add(new Vector3f(position));
    }

    public void addItemSpawn(Vector3f position, ItemType type) {
        itemSpawns.add(new ItemSpawn(new Vector3f(position), type));
    }

    public void setPlayerSpawn(Vector3f position) {
        this.playerSpawn.set(position);
    }

    public void setExitPosition(Vector3f position) {
        this.exitPosition.set(position);
    }

    public List<AABB> getWallAABBs() {
        return wallAABBs;
    }

    public Vector3f getPlayerSpawn() {
        return playerSpawn;
    }

    public Vector3f getExitPosition() {
        return exitPosition;
    }

    public List<Vector3f> getEnemySpawns() {
        return enemySpawns;
    }

    public List<ItemSpawn> getItemSpawns() {
        return itemSpawns;
    }

    public boolean hasExit() {
        return exitPosition.lengthSquared() > 0.001f;
    }

    /**
     * Renders all level geometry.
     *
     * @param renderer the renderer
     */
    public void render(Renderer renderer) {
        for (Matrix4f transform : wallTransforms) {
            renderer.renderMesh(wallMesh, transform);
        }
        for (Matrix4f transform : floorTransforms) {
            renderer.renderMesh(wallMesh, transform);
        }
    }

    /**
     * Cleans up shared GPU resources.
     */
    public void cleanup() {
        if (wallMesh != null) {
            wallMesh.cleanup();
        }
    }

    /**
     * Simple data holder for item spawn positions.
     */
    public static class ItemSpawn {
        public final Vector3f position;
        public final ItemType type;

        public ItemSpawn(Vector3f position, ItemType type) {
            this.position = position;
            this.type = type;
        }
    }
}
