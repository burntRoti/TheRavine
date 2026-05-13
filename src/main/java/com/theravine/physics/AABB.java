package com.theravine.physics;

import org.joml.Vector3f;

/**
 * Axis-Aligned Bounding Box for collision detection.
 */
public class AABB {

    public final Vector3f min;
    public final Vector3f max;

    /**
     * Creates an AABB from min and max corners.
     *
     * @param min minimum corner
     * @param max maximum corner
     */
    public AABB(Vector3f min, Vector3f max) {
        this.min = new Vector3f(min);
        this.max = new Vector3f(max);
    }

    /**
     * Checks if this AABB intersects another.
     *
     * @param other the other AABB
     * @return true if intersecting
     */
    public boolean intersects(AABB other) {
        return this.min.x <= other.max.x && this.max.x >= other.min.x
                && this.min.y <= other.max.y && this.max.y >= other.min.y
                && this.min.z <= other.max.z && this.max.z >= other.min.z;
    }

    /**
     * Creates a new AABB offset by the given position.
     *
     * @param position the offset to apply
     * @return a new world-space AABB
     */
    public AABB offset(Vector3f position) {
        return new AABB(
                new Vector3f(min).add(position),
                new Vector3f(max).add(position)
        );
    }
}
