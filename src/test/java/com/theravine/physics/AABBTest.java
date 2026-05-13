package com.theravine.physics;

import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for AABB intersection.
 */
public class AABBTest {

    @Test
    public void testIntersectsOverlapping() {
        AABB a = new AABB(new Vector3f(0, 0, 0), new Vector3f(2, 2, 2));
        AABB b = new AABB(new Vector3f(1, 1, 1), new Vector3f(3, 3, 3));
        assertTrue(a.intersects(b));
        assertTrue(b.intersects(a));
    }

    @Test
    public void testIntersectsNonOverlapping() {
        AABB a = new AABB(new Vector3f(0, 0, 0), new Vector3f(1, 1, 1));
        AABB b = new AABB(new Vector3f(2, 2, 2), new Vector3f(3, 3, 3));
        assertFalse(a.intersects(b));
        assertFalse(b.intersects(a));
    }

    @Test
    public void testIntersectsTouchingEdge() {
        AABB a = new AABB(new Vector3f(0, 0, 0), new Vector3f(1, 1, 1));
        AABB b = new AABB(new Vector3f(1, 0, 0), new Vector3f(2, 1, 1));
        assertTrue(a.intersects(b));
    }

    @Test
    public void testOffset() {
        AABB local = new AABB(new Vector3f(-0.5f, 0, -0.5f), new Vector3f(0.5f, 2, 0.5f));
        AABB world = local.offset(new Vector3f(5, 0, 5));
        assertEquals(4.5f, world.min.x, 0.001f);
        assertEquals(5.5f, world.max.x, 0.001f);
        assertEquals(4.5f, world.min.z, 0.001f);
        assertEquals(5.5f, world.max.z, 0.001f);
    }

    @Test
    public void testIntersectsAfterOffset() {
        AABB playerLocal = new AABB(new Vector3f(-0.3f, 0, -0.3f), new Vector3f(0.3f, 1.8f, 0.3f));
        AABB playerWorld = playerLocal.offset(new Vector3f(5, 0, 5));
        AABB wall = new AABB(new Vector3f(4.5f, 0, 4.5f), new Vector3f(5.5f, 3, 5.5f));
        assertTrue(playerWorld.intersects(wall));
    }
}
