package io.kalishak.galacticraftlegacy.client.model.obj;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

public class ObjModel<S> {
    protected final StandaloneModelKey<QuadCollection> modelId;
    protected final Function<Identifier, RenderType> renderType;
    private @Nullable QuadCollection geometry;

    public ObjModel(StandaloneModelKey<QuadCollection> modelId, Function<Identifier, RenderType> renderType) {
        this.modelId = modelId;
        this.renderType = renderType;
    }

    public final Function<Identifier, RenderType> renderType() {
        return this.renderType;
    }

    public final RenderType renderType(Identifier identifier) {
        return this.renderType.apply(identifier);
    }

    public void renderToBuffer(PoseStack.Pose pose, VertexConsumer buffer, int lightCoords, int overlayCoords, int color) {
        QuadCollection quads = readGeometry();

        if (quads != null) {
            quads.getAll().forEach(bakedQuad -> buffer.putBakedQuad(pose, bakedQuad, Util.make(new QuadInstance(), instance -> {
                instance.setOverlayCoords(overlayCoords);
                instance.setLightCoords(lightCoords);
                instance.setColor(color);
            })));
        }
    }

    protected QuadCollection readGeometry() {
        if (this.geometry == null) {
            this.geometry = Minecraft.getInstance().getModelManager().getStandaloneModel(this.modelId);
        }

        return this.geometry;
    }
}
