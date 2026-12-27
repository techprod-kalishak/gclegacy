/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.client.renderer.special.vehicle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.kalishak.galacticraftlegacy.client.model.entity.Tier3RocketModel;
import io.kalishak.galacticraftlegacy.client.model.geom.GalacticraftModelLayers;
import io.kalishak.galacticraftlegacy.client.renderer.entity.Tier3RocketRenderer;
import io.kalishak.galacticraftlegacy.client.renderer.entity.state.Tier3RocketRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public record Tier3RocketSpecialRenderer(Tier3RocketModel model, boolean doRotate) implements SpecialVehicleRenderer<Tier3RocketRenderState, Tier3RocketModel> {
    @Override
    public void submit(@Nullable Float argument, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        submitModel(submitNodeCollector, new Tier3RocketRenderState(), argument, poseStack, Tier3RocketRenderer.TEXTURES, lightCoords, overlayCoords, outlineColor);
    }

    public record Unbaked(boolean doRotate) implements SpecialModelRenderer.Unbaked<Float> {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.BOOL.optionalFieldOf("do_rotate", true).forGetter(Unbaked::doRotate)
        ).apply(i, Unbaked::new));

        @Override
        public Tier3RocketSpecialRenderer bake(BakingContext bakingContext) {
            return new Tier3RocketSpecialRenderer(new Tier3RocketModel(bakingContext.entityModelSet().bakeLayer(GalacticraftModelLayers.TIER_3_ROCKET)), this.doRotate);
        }

        @Override
        public @NonNull MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
