package io.kalishak.galacticraftlegacy.client.renderer.entity;

import io.kalishak.galacticraftlegacy.client.renderer.entity.state.RocketRenderState;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.world.entity.vehicle.rocket.Tier2Rocket;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class Tier2RocketRenderer extends EntityRenderer<Tier2Rocket, RocketRenderState> {
    public static final Identifier TEXTURES = Constants.id("textures/entity/rocket/tier_2.png");

    public Tier2RocketRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public RocketRenderState createRenderState() {
        return new RocketRenderState();
    }
}
