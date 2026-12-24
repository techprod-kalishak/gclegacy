package io.kalishak.galacticraftlegacy.client.renderer.item.model;

import net.minecraft.world.item.ItemDisplayContext;

public class RotatingItemRenderState {
    private float rotation;
    public ItemDisplayContext displayContext;

    public void updateRotation() {
        if (++this.rotation > 360) {
            this.rotation = 0;
        }
    }

    public float getRotation() {
        return this.rotation;
    }
}
