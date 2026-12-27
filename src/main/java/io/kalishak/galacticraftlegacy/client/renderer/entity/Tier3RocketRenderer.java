package io.kalishak.galacticraftlegacy.client.renderer.entity;

import io.kalishak.galacticraftlegacy.client.renderer.entity.state.Tier3RocketRenderState;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.world.entity.vehicle.rocket.Tier3Rocket;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class Tier3RocketRenderer extends EntityRenderer<Tier3Rocket, Tier3RocketRenderState> {
    public static final Identifier TEXTURES = Constants.id("textures/entity/rocket/tier_3.png");

    public Tier3RocketRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public Tier3RocketRenderState createRenderState() {
        return new Tier3RocketRenderState();
    }
}
