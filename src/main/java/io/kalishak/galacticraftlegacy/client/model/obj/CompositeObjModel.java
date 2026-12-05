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

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class CompositeObjModel<S> {
    protected final Map<String, StandaloneModelKey<QuadCollection>> modelIds;
    protected final Function<Identifier, RenderType> renderType;
    private final Map<StandaloneModelKey<QuadCollection>, QuadCollection> geometry = new HashMap<>();

    public CompositeObjModel(Map<String, StandaloneModelKey<QuadCollection>> modelIds, Function<Identifier, RenderType> renderType) {
        this.modelIds = modelIds;
        this.renderType = renderType;
    }

    public final Function<Identifier, RenderType> renderType() {
        return this.renderType;
    }

    public final RenderType renderType(Identifier identifier) {
        return this.renderType.apply(identifier);
    }

    public void renderToBuffer(S state, PoseStack.Pose pose, VertexConsumer buffer, int lightCoords, int overlayCoords, int color) {
        this.modelIds.forEach((modelName, modelId) -> {
            if (shouldRender(modelName, state)) {
                QuadCollection quads = readGeometry(modelId);
                quads.getAll().forEach(bakedQuad -> buffer.putBakedQuad(pose, bakedQuad, Util.make(new QuadInstance(), instance -> {
                    instance.setOverlayCoords(overlayCoords);
                    instance.setLightCoords(lightCoords);
                    instance.setColor(color);
                })));
            }
        });
    }

    public boolean shouldRender(String modelName, S state) {
        return this.modelIds.containsKey(modelName);
    }

    protected QuadCollection readGeometry(StandaloneModelKey<QuadCollection> modelId) {
        if (!this.geometry.containsKey(modelId)) {
            QuadCollection ret = Minecraft.getInstance().getModelManager().getStandaloneModel(modelId);
            this.geometry.put(modelId, ret);
        }

        return this.geometry.get(modelId);
    }

    public static class Builder<S> {
        private final Map<String, StandaloneModelKey<QuadCollection>> geometry = new HashMap<>();

        public Builder() {
        }

        public void add(String modelName, StandaloneModelKey<QuadCollection> modelId) {
            this.geometry.put(modelName, modelId);
        }

        public void add(Identifier id, String prefix) {
            this.geometry.put(id.getPath(), new StandaloneModelKey<>(() -> id.withPrefix(prefix).toString()));
        }

        public CompositeObjModel<S> build(Function<Identifier, RenderType> renderType) {
            return new CompositeObjModel<>(this.geometry, renderType);
        }
    }
}
