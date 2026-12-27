package io.kalishak.galacticraftlegacy.client.renderer.entity;

import io.kalishak.galacticraftlegacy.client.renderer.entity.state.RocketRenderState;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.world.entity.vehicle.rocket.CargoRocket;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class CargoRocketRenderer extends EntityRenderer<CargoRocket, RocketRenderState> {
    public static final Identifier TEXTURES = Constants.id("textures/entity/rocket/cargo.png");

    public CargoRocketRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public RocketRenderState createRenderState() {
        return new RocketRenderState();
    }
}
