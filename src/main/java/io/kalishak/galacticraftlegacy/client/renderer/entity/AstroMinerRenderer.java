package io.kalishak.galacticraftlegacy.client.renderer.entity;

import io.kalishak.galacticraftlegacy.client.renderer.entity.state.RocketRenderState;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.world.entity.vehicle.AstroMiner;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class AstroMinerRenderer extends EntityRenderer<AstroMiner, RocketRenderState> {
    public static final Identifier TEXTURES = Constants.id("textures/entity/astro_miner.png");

    public AstroMinerRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public RocketRenderState createRenderState() {
        return new RocketRenderState();
    }
}
