package com.theravine.entity;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.theravine.graphics.Mesh;
import com.theravine.graphics.Renderer;
import com.theravine.physics.AABB;

/**
 * Base class for all game entities.
 */
public class Entity {

    protected Vector3f position;
    protected Vector3f rotation;
    protected Vector3f scale;
    protected AABB boundingBox;
    protected Mesh mesh;
    protected boolean active;

    /**
     * Creates an entity at the given position.
     *
     * @param position initial world position
     */
    public Entity(Vector3f position) {
        this.position = new Vector3f(position);
        this.rotation = new Vector3f();
        this.scale = new Vector3f(1.0f);
        this.active = true;
    }

    /**
     * Updates the entity.
     *
     * @param dt delta time in seconds
     */
    public void update(float dt) {
        // override in subclasses
    }

    /**
     * Renders the entity via the renderer.
     *
     * @param renderer the renderer
     */
    public void render(Renderer renderer) {
        if (mesh != null && active) {
            Matrix4f model = new Matrix4f()
                    .translate(position)
                    .rotateXYZ(rotation)
                    .scale(scale);
            renderer.renderMesh(mesh, model);
        }
    }

    /**
     * Cleans up GPU resources.
     */
    public void cleanup() {
        if (mesh != null) {
            mesh.cleanup();
        }
    }

    public Vector3f getPosition() {
        return position;
    }

    public void setPosition(Vector3f position) {
        this.position.set(position);
    }

    public Vector3f getRotation() {
        return rotation;
    }

    public void setRotation(Vector3f rotation) {
        this.rotation.set(rotation);
    }

    public Vector3f getScale() {
        return scale;
    }

    public void setScale(Vector3f scale) {
        this.scale.set(scale);
    }

    public AABB getBoundingBox() {
        return boundingBox;
    }

    public void setBoundingBox(AABB boundingBox) {
        this.boundingBox = boundingBox;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
