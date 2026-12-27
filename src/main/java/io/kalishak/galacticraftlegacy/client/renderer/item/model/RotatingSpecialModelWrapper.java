package io.kalishak.galacticraftlegacy.client.renderer.item.model;

import com.mojang.math.Transformation;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Optional;

@ParametersAreNonnullByDefault
public class RotatingSpecialModelWrapper implements ItemModel {
    protected final SpecialModelRenderer<Float> specialRenderer;
    protected final ModelRenderProperties properties;
    protected final Matrix4fc transformation;
    protected float rotation;

    public RotatingSpecialModelWrapper(SpecialModelRenderer<Float> specialRenderer, ModelRenderProperties properties, Matrix4fc transformation) {
        this.specialRenderer = specialRenderer;
        this.properties = properties;
        this.transformation = transformation;
    }

    @Override
    public final void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        output.appendModelIdentityElement(this);

        ItemStackRenderState.LayerRenderState layer = output.newLayer();

        if (item.hasFoil()) {
            ItemStackRenderState.FoilType foilType = ItemStackRenderState.FoilType.STANDARD;
            layer.setFoilType(foilType);
            output.setAnimated();
            output.appendModelIdentityElement(foilType);
        }

        layer.setLocalTransform(this.transformation);
        layer.setupSpecialModel(this.specialRenderer, this.rotation);
        output.appendModelIdentityElement(this.rotation);

        this.properties.applyToLayer(layer, displayContext);

        this.rotation = (this.rotation + 1.0F) % 360.0F;
    }

    @SuppressWarnings("all")
    public record Unbaked(Identifier base, SpecialModelRenderer.Unbaked<?> specialModel, Optional<Transformation> transformation) implements ItemModel.Unbaked {
        public static final MapCodec<RotatingSpecialModelWrapper.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Identifier.CODEC.fieldOf("base").forGetter(RotatingSpecialModelWrapper.Unbaked::base),
                SpecialModelRenderers.CODEC.fieldOf("model").forGetter(RotatingSpecialModelWrapper.Unbaked::specialModel),
                Transformation.EXTENDED_CODEC.optionalFieldOf("transformation").forGetter(Unbaked::transformation)
        ).apply(i, RotatingSpecialModelWrapper.Unbaked::new));

        @Override
        public void resolveDependencies(Resolver resolver) {
            resolver.markDependency(this.base);
        }

        @Override
        public @NonNull ItemModel bake(BakingContext context, Matrix4fc transformation) {;
            SpecialModelRenderer<Float> bakedSpecialModel = (SpecialModelRenderer<Float>) this.specialModel.bake(context);
            Matrix4fc matrix = Transformation.compose(transformation, this.transformation);

            if (bakedSpecialModel == null) {
                return context.missingItemModel(matrix);
            }

            ModelRenderProperties properties = getProperties(context);
            return new RotatingSpecialModelWrapper(bakedSpecialModel, properties, transformation);
        }

        private ModelRenderProperties getProperties(ItemModel.BakingContext context) {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel model = baker.getModel(this.base);
            TextureSlots textureSlots = model.getTopTextureSlots();

            return ModelRenderProperties.fromResolvedModel(baker, model, textureSlots);
        }

        @Override
        public MapCodec<RotatingSpecialModelWrapper.Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
