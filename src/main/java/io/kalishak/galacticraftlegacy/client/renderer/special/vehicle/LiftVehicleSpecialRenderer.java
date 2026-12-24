package io.kalishak.galacticraftlegacy.client.renderer.special.vehicle;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3fc;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public interface LiftVehicleSpecialRenderer<S extends EntityRenderState, T extends Model<S>> extends SpecialModelRenderer<Unit> {
    @NonNull T model();

    @Override
    default void getExtents(@NonNull Consumer<Vector3fc> output) {
    }

    @Override
    default @Nullable Unit extractArgument(@NonNull ItemStack stack) {
        return Unit.INSTANCE;
    }

    default void submitVehicle(SubmitNodeCollector submitNodeCollector, S renderState, PoseStack poseStack, Identifier textures, int lightCoords, int overlayCoords, int outlineColor) {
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
    }
}
