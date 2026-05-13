package com.theravine.graphics;

import org.joml.Vector3f;

/**
 * Represents a point light source in the world.
 */
public class PointLight {

    private final Vector3f position;
    private final Vector3f color;
    private float radius;
    private float intensity;

    /**
     * Creates a point light.
     *
     * @param position  world position
     * @param color     RGB color
     * @param radius    effective radius in meters
     * @param intensity brightness multiplier
     */
    public PointLight(Vector3f position, Vector3f color, float radius, float intensity) {
        this.position = new Vector3f(position);
        this.color = new Vector3f(color);
        this.radius = radius;
        this.intensity = intensity;
    }

    public Vector3f getPosition() {
        return position;
    }

    public Vector3f getColor() {
        return color;
    }

    public float getRadius() {
        return radius;
    }

    public void setRadius(float radius) {
        this.radius = radius;
    }

    public float getIntensity() {
        return intensity;
    }

    public void setIntensity(float intensity) {
        this.intensity = intensity;
    }
}
