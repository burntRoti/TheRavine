package com.theravine.world;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.json.JSONArray;
import org.json.JSONObject;

import com.theravine.graphics.Mesh;
import com.theravine.inventory.ItemType;
import com.theravine.physics.AABB;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Loads level data from JSON resources and builds geometry.
 */
public class LevelLoader {

    private LevelLoader() {} // utility class

    /**
     * Loads a level from a classpath JSON resource.
     *
     * @param resourcePath path to JSON (e.g. "levels/level_1.json")
     * @return the loaded level
     * @throws Exception if loading fails
     */
    public static Level load(String resourcePath) throws Exception {
        String json = loadResource(resourcePath);
        JSONObject obj = new JSONObject(json);

        int width = obj.getInt("width");
        int height = obj.getInt("height");
        float cellSize = (float) obj.getDouble("cellSize");
        JSONArray grid = obj.getJSONArray("grid");

        Level level = new Level();
        Mesh sharedMesh = Mesh.createCube();
        level.setWallMesh(sharedMesh);

        float wallHeight = 3.0f;

        for (int z = 0; z < height; z++) {
            JSONArray row = grid.getJSONArray(z);
            for (int x = 0; x < width; x++) {
                int cell = row.getInt(x);
                float worldX = x * cellSize;
                float worldZ = z * cellSize;
                float centerX = worldX + cellSize / 2.0f;
                float centerZ = worldZ + cellSize / 2.0f;

                if (cell == 1) {
                    // Wall
                    Matrix4f transform = new Matrix4f()
                            .translate(centerX, wallHeight / 2.0f, centerZ)
                            .scale(cellSize, wallHeight, cellSize);
                    AABB aabb = new AABB(
                            new Vector3f(worldX, 0.0f, worldZ),
                            new Vector3f(worldX + cellSize, wallHeight, worldZ + cellSize)
                    );
                    level.addWall(transform, aabb);
                } else {
                    // Floor
                    Matrix4f transform = new Matrix4f()
                            .translate(centerX, -0.1f, centerZ)
                            .scale(cellSize, 0.2f, cellSize);
                    level.addFloor(transform);
                }
            }
        }

        JSONObject spawn = obj.getJSONObject("playerSpawn");
        level.setPlayerSpawn(new Vector3f(
                (float) spawn.getDouble("x") * cellSize + cellSize / 2.0f,
                0.0f,
                (float) spawn.getDouble("z") * cellSize + cellSize / 2.0f
        ));

        // Parse entities
        if (obj.has("entities")) {
            JSONArray entities = obj.getJSONArray("entities");
            for (int i = 0; i < entities.length(); i++) {
                JSONObject e = entities.getJSONObject(i);
                String type = e.getString("type");
                float ex = (float) e.getDouble("x") * cellSize + cellSize / 2.0f;
                float ez = (float) e.getDouble("z") * cellSize + cellSize / 2.0f;
                Vector3f pos = new Vector3f(ex, 0.0f, ez);

                if ("ENEMY".equals(type)) {
                    level.addEnemySpawn(pos);
                } else if ("ITEM".equals(type)) {
                    String itemType = e.getString("item");
                    level.addItemSpawn(pos, ItemType.valueOf(itemType));
                }
            }
        }

        // Parse exit
        if (obj.has("exit")) {
            JSONObject exit = obj.getJSONObject("exit");
            float ex = (float) exit.getDouble("x") * cellSize + cellSize / 2.0f;
            float ez = (float) exit.getDouble("z") * cellSize + cellSize / 2.0f;
            level.setExitPosition(new Vector3f(ex, 0.0f, ez));
        }

        return level;
    }

    private static String loadResource(String path) throws Exception {
        try (InputStream is = LevelLoader.class.getClassLoader().getResourceAsStream(path)) {
            if (is == null) {
                throw new RuntimeException("Resource not found: " + path);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }
}
