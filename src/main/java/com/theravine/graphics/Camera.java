package com.theravine.graphics;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.theravine.util.Constants;

/**
 * First-person camera with yaw/pitch rotation.
 * Pitch is clamped to +/- 89 degrees to prevent camera flip.
 */
public class Camera {

    private final Vector3f position;
    private final Vector3f front;
    private final Vector3f up;
    private final Vector3f right;
    private final Vector3f worldUp;

    private float yaw;
    private float pitch;

    private final Matrix4f viewMatrix;

    /**
     * Creates a camera at the given position.
     *
     * @param position initial position
     */
    public Camera(Vector3f position) {
        this.position = new Vector3f(position);
        this.front = new Vector3f(0.0f, 0.0f, -1.0f);
        this.up = new Vector3f(0.0f, 1.0f, 0.0f);
        this.right = new Vector3f();
        this.worldUp = new Vector3f(0.0f, 1.0f, 0.0f);
        this.yaw = -90.0f; // face negative Z
        this.pitch = 0.0f;
        this.viewMatrix = new Matrix4f();
        updateCameraVectors();
    }

    /**
     * Updates rotation from mouse movement.
     *
     * @param mouseDX mouse delta X
     * @param mouseDY mouse delta Y
     */
    public void updateRotation(float mouseDX, float mouseDY) {
        yaw += mouseDX * Constants.MOUSE_SENSITIVITY;
        pitch += mouseDY * Constants.MOUSE_SENSITIVITY;

        if (pitch > 89.0f) {
            pitch = 89.0f;
        }
        if (pitch < -89.0f) {
            pitch = -89.0f;
        }

        updateCameraVectors();
    }

    private void updateCameraVectors() {
        front.x = (float) Math.cos(Math.toRadians(yaw)) * (float) Math.cos(Math.toRadians(pitch));
        front.y = (float) Math.sin(Math.toRadians(pitch));
        front.z = (float) Math.sin(Math.toRadians(yaw)) * (float) Math.cos(Math.toRadians(pitch));
        front.normalize();

        front.cross(worldUp, right).normalize();
        right.cross(front, up).normalize();
    }

    /**
     * @return the view matrix for this camera
     */
    public Matrix4f getViewMatrix() {
        return viewMatrix.setLookAt(position, new Vector3f(position).add(front), up);
    }

    /**
     * @return camera position
     */
    public Vector3f getPosition() {
        return position;
    }

    /**
     * @return camera front direction
     */
    public Vector3f getFront() {
        return front;
    }

    /**
     * @return camera right direction
     */
    public Vector3f getRight() {
        return right;
    }

    /**
     * @return camera up direction
     */
    public Vector3f getUp() {
        return up;
    }

    /**
     * @return current yaw
     */
    public float getYaw() {
        return yaw;
    }

    /**
     * @return current pitch
     */
    public float getPitch() {
        return pitch;
    }
}
