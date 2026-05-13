package com.theravine.physics;

import org.joml.Vector3f;

import java.util.List;

/**
 * Resolves collisions between the player and world geometry.
 */
public class CollisionDetector {

    private CollisionDetector() {} // utility class

    /**
     * Attempts to move the player to desiredPos, sliding along walls on collision.
     *
     * @param currentPos      current player position
     * @param desiredPos      desired next position
     * @param playerLocalAABB player bounding box in local space
     * @param walls           list of wall AABBs in world space
     * @return the resolved position
     */
    public static Vector3f resolvePlayerMovement(Vector3f currentPos, Vector3f desiredPos,
                                                  AABB playerLocalAABB, List<AABB> walls) {
        Vector3f result = new Vector3f(currentPos);

        // Try full movement
        Vector3f tryPos = new Vector3f(desiredPos);
        AABB tryAABB = playerLocalAABB.offset(tryPos);
        if (!intersectsAny(tryAABB, walls)) {
            return tryPos;
        }

        // Try X axis only
        tryPos.set(desiredPos.x, currentPos.y, currentPos.z);
        tryAABB = playerLocalAABB.offset(tryPos);
        if (!intersectsAny(tryAABB, walls)) {
            return tryPos;
        }

        // Try Z axis only
        tryPos.set(currentPos.x, currentPos.y, desiredPos.z);
        tryAABB = playerLocalAABB.offset(tryPos);
        if (!intersectsAny(tryAABB, walls)) {
            return tryPos;
        }

        return result;
    }

    private static boolean intersectsAny(AABB aabb, List<AABB> walls) {
        for (AABB wall : walls) {
            if (aabb.intersects(wall)) {
                return true;
            }
        }
        return false;
    }
}
