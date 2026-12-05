package io.kalishak.galacticraftlegacy.client.model.obj;

import io.kalishak.galacticraftlegacy.client.renderer.blockentity.state.BubbleDistributorRenderState;
import io.kalishak.galacticraftlegacy.references.Constants;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

public class BubbleModel extends ObjModel<BubbleDistributorRenderState> {
    private static final Identifier ID = Constants.id("entity/bubble");
    public static final StandaloneModelKey<QuadCollection> MODEL_KEY = new StandaloneModelKey<>(ID::toString);

    public BubbleModel() {
        super(MODEL_KEY, RenderTypes::entityTranslucent);
    }
}
