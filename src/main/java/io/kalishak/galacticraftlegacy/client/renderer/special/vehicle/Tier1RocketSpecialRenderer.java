/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.client.renderer.special.vehicle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import io.kalishak.galacticraftlegacy.client.model.entity.Tier1RocketModel;
import io.kalishak.galacticraftlegacy.client.model.geom.GalacticraftModelLayers;
import io.kalishak.galacticraftlegacy.client.renderer.entity.Tier1RocketRenderer;
import io.kalishak.galacticraftlegacy.client.renderer.entity.state.RocketRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.common.util.TransformationHelper;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public record Tier1RocketSpecialRenderer(Tier1RocketModel model) implements SpecialVehicleRenderer<RocketRenderState, Tier1RocketModel> {
    @Override
    public void submit(@Nullable Float argument, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        submitModel(submitNodeCollector, RocketRenderState.INSTANCE, argument, poseStack, Tier1RocketRenderer.TEXTURES, lightCoords, overlayCoords, outlineColor);
    }

    @Override
    public Matrix4fc applyTransformation(Matrix4f ret, Matrix4f mul, ItemDisplayContext displayContext) {
        return switch (displayContext) {
            case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
                Vector3f trans = new Vector3f(0.5F, -3.2F, -2.6F);
                ret.identity();
                mul.identity();
                Quaternionfc rot = TransformationHelper.quatFromXYZ(0.0F, 45.0F, 0.0F, true);
                mul.rotate(rot);
                ret.mul(mul);
                mul.identity();
                mul.scale(0.5F);
                ret.mul(mul);
                mul.identity();
                mul.rotateX(Mth.HALF_PI);
                ret.mul(mul);
                mul.identity();
                mul.rotateZ(-0.65F);
                ret.mul(mul);
                mul.identity();
                mul.setTranslation(trans);
                ret.mul(mul);
                yield ret;
            }

            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
                Vector3f trans = new Vector3f(0.4F, -2.8F, 1.2F);
                ret.identity();
                mul.identity();
                Quaternionfc rot = TransformationHelper.quatFromXYZ(75.0F, 0.0F, 0.0F, true);
                mul.rotate(rot);
                ret.mul(mul);
                mul.identity();
                mul.scale(0.5F);
                ret.mul(mul);
                mul.identity();
                mul.rotateZ(-Mth.HALF_PI);
                ret.mul(mul);
                mul.identity();
                mul.rotateY(Mth.HALF_PI);
                ret.mul(mul);
                mul.identity();
                mul.rotateX(0.2F);
                ret.mul(mul);
                mul.identity();
                mul.rotateZ(0.5F);
                ret.mul(mul);
                mul.identity();
                mul.rotateZ(-0.65F);
                ret.mul(mul);
                mul.identity();
                mul.setTranslation(trans);
                ret.mul(mul);
                yield ret;
            }

            case GROUND -> {
                ret.identity();
                mul.identity();
                mul.scale(0.1F);
                ret.mul(mul);
                mul.identity();
                mul.setTranslation(new Vector3f(0.5F, 0.0F, 0.5F));
                ret.mul(mul);
                yield ret;
            }

            case FIXED -> {
                ret.identity();
                mul.identity();
                mul.scale(0.135F);
                ret.mul(mul);
                mul.identity();
                mul.rotateY(0.0F);
                ret.mul(mul);
                mul.identity();
                mul.setTranslation(new Vector3f(0.5F, -2.75F, 0.5F));
                ret.mul(mul);
                yield ret;
            }

            default -> SpecialVehicleRenderer.super.applyTransformation(ret, mul, displayContext);
        };
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<Float> {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(Unbaked::new);

        @Override
        public Tier1RocketSpecialRenderer bake(BakingContext bakingContext) {
            return new Tier1RocketSpecialRenderer(new Tier1RocketModel(bakingContext.entityModelSet().bakeLayer(GalacticraftModelLayers.TIER_1_ROCKET)));
        }

        @Override
        public @NonNull MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
