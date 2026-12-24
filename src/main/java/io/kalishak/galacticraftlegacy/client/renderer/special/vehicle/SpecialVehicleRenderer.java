/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.client.renderer.special.vehicle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.TransformationHelper;
import org.joml.*;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public interface SpecialVehicleRenderer<S extends EntityRenderState, T extends Model<S>> extends SpecialModelRenderer<Float> {
    @NonNull T model();

    @Override
    default void getExtents(@NonNull Consumer<Vector3fc> output) {
    }

    @Override
    default @Nullable Float extractArgument(@NonNull ItemStack stack) {
        return null;
    }

    default @Nullable Matrix4fc applyTransformation(Matrix4f ret, Matrix4f mul, @NonNull ItemDisplayContext displayContext) {
        if (displayContext == ItemDisplayContext.GUI) {
            Vector3f trans = new Vector3f(-0.15F, 0.0F, -0.15F);
            ret.identity();
            mul.identity();
            Quaternionfc rot = TransformationHelper.quatFromXYZ(30, 225, 0, true);
            mul.rotate(rot);
            ret.mul(mul);
            mul.identity();
            mul.scale(0.57F);
            ret.mul(mul);
            mul.identity();
            mul.setTranslation(new Vector3f(-0.5F, -0.6F, 0.0F));
            ret.mul(mul);
            mul.identity();
            mul.rotateY(Mth.HALF_PI);
            ret.mul(mul);
            mul.identity();
            mul.rotateX(Mth.PI / 4.0F);
            ret.mul(mul);
            mul.identity();
            mul.setTranslation(trans);
            ret.mul(mul);
            mul.identity();
            ret.mul(mul);
            mul.identity();
            trans.mul(-1.0F);
            mul.setTranslation(trans);
            ret.mul(mul);
            mul.identity();
            mul.scale(0.3F);
            ret.mul(mul);
            return ret;
        }

        return null;
    }

    default void submitModel(SubmitNodeCollector submitNodeCollector, S renderState, @Nullable Float argument, PoseStack poseStack, Identifier textures, int lightCoords, int overlayCoords, int outlineColor) {
        poseStack.pushPose();

        if (argument != null) {
            poseStack.rotate(Axis.YP, argument / 1000.0F);
        }

        submitNodeCollector.submitModel(
                model(),
                renderState,
                poseStack,
                model().renderType(textures),
                lightCoords,
                overlayCoords,
                -1,
                null,
                outlineColor
        );

        poseStack.popPose();
    }
}
