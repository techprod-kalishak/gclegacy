package io.kalishak.galacticraftlegacy.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import io.kalishak.galacticraftlegacy.client.model.obj.BubbleModel;
import io.kalishak.galacticraftlegacy.client.model.obj.ObjModel;
import io.kalishak.galacticraftlegacy.client.renderer.blockentity.state.BubbleDistributorRenderState;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.BubbleProvider;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class BubbleDistributorBlockRenderer<T extends BlockEntity & BubbleProvider> implements BlockEntityRenderer<@NonNull T, BubbleDistributorRenderState> {
    public static final Identifier TEXTURES = Constants.id("textures/entity/bubble.png");

    private final ObjModel<BubbleDistributorRenderState> bubbleModel;

    public BubbleDistributorBlockRenderer(BlockEntityRendererProvider.Context ignored) {
        this.bubbleModel = new BubbleModel();
    }

    @Override
    public @NonNull BubbleDistributorRenderState createRenderState() {
        return new BubbleDistributorRenderState();
    }

    @Override
    public void extractRenderState(T blockEntity, BubbleDistributorRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.isBubbleVisible = blockEntity.isBubbleVisible();
        state.bubbleSize = blockEntity.getBubbleSize();
        state.bubbleColor = blockEntity.getBubbleColor();
    }

    @Override
    public void submit(BubbleDistributorRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        if (state.isBubbleVisible) {
            poseStack.pushPose();

            poseStack.translate(0.5D, 1.0D, 0.5D);
            poseStack.scale(state.bubbleSize, state.bubbleSize, state.bubbleSize);
            submitNodeCollector.submitCustomGeometry(poseStack, this.bubbleModel.renderType(TEXTURES), (pose, buffer) -> {
                this.bubbleModel.renderToBuffer(pose, buffer, state.lightCoords, OverlayTexture.NO_OVERLAY, state.bubbleColor);
            });
            poseStack.popPose();
        }
    }
}
