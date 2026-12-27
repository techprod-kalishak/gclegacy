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
import io.kalishak.galacticraftlegacy.client.model.entity.CargoRocketModel;
import io.kalishak.galacticraftlegacy.client.model.entity.Tier1RocketModel;
import io.kalishak.galacticraftlegacy.client.model.geom.GalacticraftModelLayers;
import io.kalishak.galacticraftlegacy.client.renderer.entity.CargoRocketRenderer;
import io.kalishak.galacticraftlegacy.client.renderer.entity.Tier1RocketRenderer;
import io.kalishak.galacticraftlegacy.client.renderer.entity.state.RocketRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public record CargoRocketSpecialRenderer(CargoRocketModel model, boolean doRotate) implements SpecialVehicleRenderer<RocketRenderState, CargoRocketModel> {
    @Override
    public void submit(@Nullable Float argument, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        submitModel(submitNodeCollector, RocketRenderState.INSTANCE, argument, poseStack, CargoRocketRenderer.TEXTURES, lightCoords, overlayCoords, outlineColor);
    }

    public record Unbaked(boolean doRotate) implements SpecialModelRenderer.Unbaked<Float> {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.BOOL.optionalFieldOf("do_rotate", true).forGetter(Unbaked::doRotate)
        ).apply(i, Unbaked::new));

        @Override
        public CargoRocketSpecialRenderer bake(BakingContext bakingContext) {
            return new CargoRocketSpecialRenderer(new CargoRocketModel(bakingContext.entityModelSet().bakeLayer(GalacticraftModelLayers.CARGO_ROCKET)), this.doRotate);
        }

        @Override
        public @NonNull MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
