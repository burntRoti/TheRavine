package com.theravine.physics;

import org.joml.Vector3f;

import java.util.List;

/**
 * Ray casting utility for line-of-sight and interaction checks.
 */
public class RayCaster {

    private RayCaster() {} // utility class

    /**
     * Casts a ray against a list of AABBs and returns the distance to the first hit.
     *
     * @param origin    ray origin
     * @param direction normalized ray direction
     * @param maxDist   maximum ray distance
     * @param aabbs     list of AABBs to test
     * @return distance to first hit, or maxDist if no hit
     */
    public static float castRay(Vector3f origin, Vector3f direction, float maxDist, List<AABB> aabbs) {
        float closest = maxDist;
        Vector3f invDir = new Vector3f(1.0f / direction.x, 1.0f / direction.y, 1.0f / direction.z);

        for (AABB aabb : aabbs) {
            float t = intersectRayAABB(origin, invDir, aabb);
            if (t >= 0.0f && t < closest) {
                closest = t;
            }
        }
        return closest;
    }

    private static float intersectRayAABB(Vector3f origin, Vector3f invDir, AABB aabb) {
        float tmin = (aabb.min.x - origin.x) * invDir.x;
        float tmax = (aabb.max.x - origin.x) * invDir.x;
        if (tmin > tmax) {
            float tmp = tmin;
            tmin = tmax;
            tmax = tmp;
        }

        float tymin = (aabb.min.y - origin.y) * invDir.y;
        float tymax = (aabb.max.y - origin.y) * invDir.y;
        if (tymin > tymax) {
            float tmp = tymin;
            tymin = tymax;
            tymax = tmp;
        }

        if (tmin > tymax || tymin > tmax) {
            return Float.MAX_VALUE;
        }

        tmin = Math.max(tmin, tymin);
        tmax = Math.min(tmax, tymax);

        float tzmin = (aabb.min.z - origin.z) * invDir.z;
        float tzmax = (aabb.max.z - origin.z) * invDir.z;
        if (tzmin > tzmax) {
            float tmp = tzmin;
            tzmin = tzmax;
            tzmax = tmp;
        }

        if (tmin > tzmax || tzmin > tmax) {
            return Float.MAX_VALUE;
        }

        tmin = Math.max(tmin, tzmin);
        tmax = Math.min(tmax, tzmax);

        if (tmax < 0.0f) {
            return Float.MAX_VALUE;
        }
        return tmin;
    }
}
