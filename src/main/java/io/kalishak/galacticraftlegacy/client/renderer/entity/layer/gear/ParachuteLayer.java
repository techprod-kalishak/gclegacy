/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.client.renderer.entity.layer.gear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.kalishak.galacticraftlegacy.client.model.gear.ParachuteModel;
import io.kalishak.galacticraftlegacy.client.model.geom.GalacticraftModelLayers;
import io.kalishak.galacticraftlegacy.client.renderer.GalacticraftSheets;
import io.kalishak.galacticraftlegacy.client.renderer.ParachuteRenderable;
import io.kalishak.galacticraftlegacy.client.renderer.entity.state.GearRenderState;
import io.kalishak.galacticraftlegacy.client.renderer.entity.state.GearRenders;
import io.kalishak.galacticraftlegacy.data.GalacticraftTags;
import io.kalishak.galacticraftlegacy.world.item.GearEquipmentAssets;
import io.kalishak.galacticraftlegacy.world.item.component.GearEquippable;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

public class ParachuteLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends GearEquipmentLayer<S, M> implements ParachuteRenderable<S> {
    private final SpriteGetter materials;

    public ParachuteLayer(RenderLayerParent<S, M> renderer, SpriteGetter spriteGetter, EntityModelSet entityModelSet, EquipmentLayerRenderer layerRenderer, EquipmentAssetManager equipmentAssetManager) {
        super(renderer, ParachuteModel::new, GalacticraftModelLayers.PARACHUTE, entityModelSet, layerRenderer, equipmentAssetManager, 0.0F, 0.0F);
        this.materials = spriteGetter;
    }

    @Override
    public void submit(@NonNull PoseStack poseStack, @NonNull SubmitNodeCollector nodeCollector, int packedLight, @NonNull S renderState, float yRot, float xRot) {
        ItemStack stack = extractFromRenderState(renderState, GearRenderState.PARACHUTE, GearRenders::parachute);
        boolean useParachute = renderState.getRenderDataOrDefault(GearRenderState.IS_PARACHUTE_OPEN, false);

        if (stack.is(GalacticraftTags.Items.PARACHUTE) && useParachute) {
            poseStack.pushPose();
            poseStack.translate(-0.55F, 0.5F, 0.1F);
            poseStack.rotateDegrees(Axis.XP, 180.0F);
            renderParachute(poseStack, nodeCollector, packedLight, renderState);

            poseStack.popPose();
        }
    }

    @Override
    public Model<S> getParachuteModel() {
        return this.model;
    }

    @Override
    public SpriteId getParachuteMaterial(S renderState) {
        ItemStack stack = extractFromRenderState(renderState, GearRenderState.PARACHUTE, GearRenders::parachute);
        Identifier path = GearEquippable.extractAssetId(stack).orElse(GearEquipmentAssets.PARACHUTES.white()).identifier();

        return new SpriteId(GalacticraftSheets.PARACHUTE_SHEET, path);
    }

    @Override
    public SpriteGetter spriteGetter() {
        return this.materials;
    }
}
