/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.client.renderer.special.vehicle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.kalishak.galacticraftlegacy.client.model.entity.AstroMinerModel;
import io.kalishak.galacticraftlegacy.client.model.geom.GalacticraftModelLayers;
import io.kalishak.galacticraftlegacy.client.renderer.entity.AstroMinerRenderer;
import io.kalishak.galacticraftlegacy.client.renderer.entity.state.RocketRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public record AstroMinerSpecialRenderer(AstroMinerModel model, boolean doRotate) implements SpecialVehicleRenderer<RocketRenderState, AstroMinerModel> {
    @Override
    public void submit(@Nullable Float argument, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        poseStack.pushPose();

        if (doRotate() && argument != null) {
            poseStack.rotate(Axis.XP, argument / 180.0F * Mth.PI);
        }

        submitNodeCollector.submitModel(
                model(),
                RocketRenderState.INSTANCE,
                poseStack,
                model().renderType(AstroMinerRenderer.TEXTURES),
                lightCoords,
                overlayCoords,
                -1,
                null,
                outlineColor
        );

        poseStack.popPose();
    }

    public record Unbaked(boolean doRotate) implements SpecialModelRenderer.Unbaked<Float> {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.BOOL.optionalFieldOf("do_rotate", true).forGetter(Unbaked::doRotate)
        ).apply(i, Unbaked::new));

        @Override
        public AstroMinerSpecialRenderer bake(BakingContext bakingContext) {
            return new AstroMinerSpecialRenderer(new AstroMinerModel(bakingContext.entityModelSet().bakeLayer(GalacticraftModelLayers.ASTRO_MINER)), this.doRotate);
        }

        @Override
        public @NonNull MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
