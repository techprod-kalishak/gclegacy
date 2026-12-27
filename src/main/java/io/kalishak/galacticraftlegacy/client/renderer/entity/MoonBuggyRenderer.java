package io.kalishak.galacticraftlegacy.client.renderer.entity;

import io.kalishak.galacticraftlegacy.client.renderer.entity.state.MoonBuggyRenderState;
import io.kalishak.galacticraftlegacy.world.entity.vehicle.MoonBuggy;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class MoonBuggyRenderer extends EntityRenderer<MoonBuggy, MoonBuggyRenderState> {
    public MoonBuggyRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public MoonBuggyRenderState createRenderState() {
        return new MoonBuggyRenderState();
    }
}
