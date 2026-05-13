package com.theravine.physics;

import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for collision resolution.
 */
public class CollisionDetectorTest {

    private static final AABB PLAYER_LOCAL = new AABB(
            new Vector3f(-0.3f, 0.0f, -0.3f),
            new Vector3f(0.3f, 1.8f, 0.3f)
    );

    @Test
    public void testNoCollisionMovesFreely() {
        List<AABB> walls = Arrays.asList(
                new AABB(new Vector3f(10, 0, 10), new Vector3f(11, 3, 11))
        );
        Vector3f current = new Vector3f(0, 0, 0);
        Vector3f desired = new Vector3f(1, 0, 0);
        Vector3f result = CollisionDetector.resolvePlayerMovement(current, desired, PLAYER_LOCAL, walls);
        assertEquals(1.0f, result.x, 0.001f);
        assertEquals(0.0f, result.z, 0.001f);
    }

    @Test
    public void testWallCollisionBlocksMovement() {
        List<AABB> walls = Arrays.asList(
                new AABB(new Vector3f(0.5f, 0, -1), new Vector3f(1.5f, 3, 1))
        );
        Vector3f current = new Vector3f(0, 0, 0);
        Vector3f desired = new Vector3f(1, 0, 0);
        Vector3f result = CollisionDetector.resolvePlayerMovement(current, desired, PLAYER_LOCAL, walls);
        assertEquals(0.0f, result.x, 0.001f);
        assertEquals(0.0f, result.z, 0.001f);
    }

    @Test
    public void testSlideAlongZWhenXBlocked() {
        // Wall blocks X but not Z when player is at x=0
        List<AABB> walls = Arrays.asList(
                new AABB(new Vector3f(0.5f, 0, -1), new Vector3f(1.5f, 3, 3))
        );
        Vector3f current = new Vector3f(0, 0, 0);
        Vector3f desired = new Vector3f(1, 0, 2);
        Vector3f result = CollisionDetector.resolvePlayerMovement(current, desired, PLAYER_LOCAL, walls);
        assertEquals(0.0f, result.x, 0.001f);
        assertEquals(2.0f, result.z, 0.001f);
    }

    @Test
    public void testSlideAlongXWhenZBlocked() {
        // Wall blocks Z but not X when player is at z=0
        List<AABB> walls = Arrays.asList(
                new AABB(new Vector3f(-1, 0, 0.5f), new Vector3f(3, 3, 1.5f))
        );
        Vector3f current = new Vector3f(0, 0, 0);
        Vector3f desired = new Vector3f(2, 0, 1);
        Vector3f result = CollisionDetector.resolvePlayerMovement(current, desired, PLAYER_LOCAL, walls);
        assertEquals(2.0f, result.x, 0.001f);
        assertEquals(0.0f, result.z, 0.001f);
    }
}
