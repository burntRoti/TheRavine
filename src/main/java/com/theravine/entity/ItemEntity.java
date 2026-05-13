package com.theravine.entity;

import org.joml.Vector3f;

import com.theravine.graphics.Mesh;
import com.theravine.inventory.ItemType;
import com.theravine.physics.AABB;

/**
 * A pickup item entity on the ground.
 */
public class ItemEntity extends Entity {

    private final ItemType itemType;

    /**
     * Creates an item pickup.
     *
     * @param position world position
     * @param type     item type
     */
    public ItemEntity(Vector3f position, ItemType type) {
        super(position);
        this.itemType = type;
        this.scale.set(0.6f);
        this.boundingBox = new AABB(
                new Vector3f(-0.5f, 0.0f, -0.5f),
                new Vector3f(0.5f, 0.5f, 0.5f)
        );
        this.mesh = Mesh.createCube();
    }

    public ItemType getItemType() {
        return itemType;
    }

    @Override
    public void cleanup() {
        if (mesh != null) {
            mesh.cleanup();
        }
    }
}
