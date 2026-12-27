/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.client.renderer.special.vehicle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.joml.*;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public interface SpecialVehicleRenderer<S extends EntityRenderState, T extends Model<S>> extends SpecialModelRenderer<Float> {
    @NonNull T model();

    default boolean doRotate() {
        return true;
    }

    @Override
    default void getExtents(@NonNull Consumer<Vector3fc> output) {
    }

    @Override
    default @Nullable Float extractArgument(@NonNull ItemStack stack) {
        return null;
    }

    default void submitModel(SubmitNodeCollector submitNodeCollector, S renderState, @Nullable Float argument, PoseStack poseStack, Identifier textures, int lightCoords, int overlayCoords, int outlineColor) {
        poseStack.pushPose();

        if (doRotate() && argument != null) {
            poseStack.rotate(Axis.YP, argument / 180.0F * Mth.PI);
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

    static void submitArmTransformation(HumanoidModel<?> model, HumanoidRenderState entity, HumanoidArm arm) {
        ItemStack inHand = entity.getUseItemStackForArm(arm);
        boolean isEmpty = inHand.isEmpty();

        entity.isCrouching = !isEmpty;
        if (!isEmpty) {
            model.leftArm.xRot = 135.0F;
            model.rightArm.xRot = 135.0F;
        }
    }
}
