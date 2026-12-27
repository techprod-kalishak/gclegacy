/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.data.client.models.model;

import io.kalishak.galacticraftlegacy.aunified.data.model.ExtendedItemModelGenerator;
import io.kalishak.galacticraftlegacy.client.item.ColorByFluid;
import io.kalishak.galacticraftlegacy.client.renderer.item.model.RotatingSpecialModelWrapper;
import io.kalishak.galacticraftlegacy.client.renderer.item.properties.conditional.ClientConfigProperty;
import io.kalishak.galacticraftlegacy.client.renderer.item.properties.conditional.IsHotProperty;
import io.kalishak.galacticraftlegacy.client.renderer.item.properties.numeric.DungeonLocatorAngle;
import io.kalishak.galacticraftlegacy.client.renderer.item.properties.range.FluidAmountProperty;
import io.kalishak.galacticraftlegacy.client.renderer.item.properties.select.SchematicTierProperty;
import io.kalishak.galacticraftlegacy.client.renderer.special.KeySpecialRenderer;
import io.kalishak.galacticraftlegacy.client.renderer.special.vehicle.SpecialVehicleRenderer;
import io.kalishak.galacticraftlegacy.component.GalacticraftDataComponents;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.world.item.FeatureTier;
import io.kalishak.galacticraftlegacy.world.item.VehicleItem;
import io.kalishak.galacticraftlegacy.world.item.equipment.trim.GalacticraftTrimMaterials;
import io.kalishak.galacticraftlegacy.world.level.block.GalacticraftBlocks;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.properties.select.DisplayContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.template.ExtendedModelTemplateBuilder;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class GalacticraftItemModelGenerators extends ExtendedItemModelGenerator {
    public static final List<TrimMaterialData> MODDED_TRIMS = List.of(
            new TrimMaterialData(GalacticraftTrimMaterials.Palette.STEEL, GalacticraftTrimMaterials.STEEL),
            new TrimMaterialData(GalacticraftTrimMaterials.Palette.CHEESE, GalacticraftTrimMaterials.CHEESE),
            new TrimMaterialData(GalacticraftTrimMaterials.Palette.DESH, GalacticraftTrimMaterials.DESH),
            new TrimMaterialData(GalacticraftTrimMaterials.Palette.TITANIUM, GalacticraftTrimMaterials.TITANIUM),
            new TrimMaterialData(GalacticraftTrimMaterials.Palette.LEAD, GalacticraftTrimMaterials.LEAD)
    );
    
    public GalacticraftItemModelGenerators(ItemModelGenerators gen) {
        super(gen.itemModelOutput, gen.modelOutput);
    }

    @Override
    public List<TrimMaterialData> getExtraTrims() {
        return MODDED_TRIMS;
    }

    public void createDungeonLocator(Item item) {
        this.itemModelOutput
                .accept(
                        item,
                        ItemModelUtils.rangeSelect(new DungeonLocatorAngle(), 32.0F, createCompassModels(item))
                );
    }

    public void createFluidTank(Item item) {
        ItemModel.Unbaked emptyTank = ItemModelUtils.plainModel(createFlatItemModel(item, ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked partialModel_1 = ItemModelUtils.tintedModel(createFlatItemModel(item, "_partial_1", ModelTemplates.FLAT_ITEM), new ColorByFluid());
        ItemModel.Unbaked partialModel_2 = ItemModelUtils.tintedModel(createFlatItemModel(item, "_partial_2", ModelTemplates.FLAT_ITEM), new ColorByFluid());
        ItemModel.Unbaked partialModel_3 = ItemModelUtils.tintedModel(createFlatItemModel(item, "_partial_3", ModelTemplates.FLAT_ITEM), new ColorByFluid());
        ItemModel.Unbaked partialModel_4 = ItemModelUtils.tintedModel(createFlatItemModel(item, "_partial_4", ModelTemplates.FLAT_ITEM), new ColorByFluid());
        ItemModel.Unbaked partialModel_5 = ItemModelUtils.tintedModel(createFlatItemModel(item, "_partial_5", ModelTemplates.FLAT_ITEM), new ColorByFluid());
        ItemModel.Unbaked partialModel_6 = ItemModelUtils.tintedModel(createFlatItemModel(item, "_partial_6", ModelTemplates.FLAT_ITEM), new ColorByFluid());

        this.itemModelOutput.accept(
                item,
                ItemModelUtils.composite(
                        emptyTank,
                        ItemModelUtils.rangeSelect(
                                new FluidAmountProperty(),
                                emptyTank,
                                ItemModelUtils.override(partialModel_1, 0.13F),
                                ItemModelUtils.override(partialModel_2, 0.28F),
                                ItemModelUtils.override(partialModel_3, 0.42F),
                                ItemModelUtils.override(partialModel_4, 0.57F),
                                ItemModelUtils.override(partialModel_5, 0.71F),
                                ItemModelUtils.override(partialModel_6, 0.85F)
                        )
                )
        );
    }

    public void createKey(Item key, FeatureTier featureTier) {
        Identifier model = createFlatItemModel(key, ExtendedModelTemplateBuilder.builder().parent(Constants.id("item/key_template")).build());
        ItemModel.Unbaked unbakedModel = ItemModelUtils.specialModel(model, new KeySpecialRenderer.Unbaked(featureTier));
        this.itemModelOutput.accept(key, unbakedModel);
    }

    private ItemModel.Unbaked getUnbakedSchematic(Item item, FeatureTier tier) {
        return ItemModelUtils.plainModel(createFlatItemModel(item, tier.getSuffix(), ModelTemplates.FLAT_ITEM));
    }

    public void createSchematic(Item item) {
        Identifier itemModel = ModelLocationUtils.getModelLocation(item);
        ItemModel.Unbaked fallback = getUnbakedSchematic(item, FeatureTier.TIER_1);

        ModelTemplates.FLAT_ITEM.create(itemModel, TextureMapping.layer0(item), this.modelOutput);

        this.itemModelOutput.accept(
                item,
                ItemModelUtils.conditional(
                        ItemModelUtils.hasComponent(GalacticraftDataComponents.SCHEMATIC.get()),
                        ItemModelUtils.select(
                                new SchematicTierProperty(),
                                ItemModelUtils.when(FeatureTier.TIER_1, fallback),
                                ItemModelUtils.when(FeatureTier.TIER_2, getUnbakedSchematic(item, FeatureTier.TIER_2)),
                                ItemModelUtils.when(FeatureTier.TIER_3, getUnbakedSchematic(item, FeatureTier.TIER_3))
                        ),
                        fallback
                )
        );
    }

    public void createVehicleLike(VehicleItem rocketItem, SpecialVehicleRenderer.Unbaked<Float> unbaked) {
        Identifier base = GalacticraftModelTemplates.ROCKET.create(rocketItem, TextureMapping.particle(GalacticraftBlocks.ASTEROID_ROCK.get()), this.modelOutput);
        ItemModel.Unbaked rotatedUnbaked = new RotatingSpecialModelWrapper.Unbaked(base, unbaked, Optional.empty());
        this.itemModelOutput.accept(
                rocketItem,
                ItemModelUtils.conditional(
                        ClientConfigProperty.ICONS_ROTATION,
                        rotatedUnbaked,
                        ItemModelUtils.plainModel(ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(rocketItem).withPath(path -> path + "_plain"), TextureMapping.layer0(rocketItem), this.modelOutput))
                )
        );
    }

    public void createRotationalVehicle(VehicleItem rocketItem, Function<Boolean, ? extends SpecialVehicleRenderer.Unbaked<?>> unbaked, ModelTemplate baseTemplate, ModelTemplate rotatingTemplate) {
        Identifier base = baseTemplate.create(rocketItem, TextureMapping.particle(GalacticraftBlocks.ASTEROID_ROCK.get()), this.modelOutput);
        Identifier baseInventory = rotatingTemplate.create(rocketItem, TextureMapping.particle(GalacticraftBlocks.ASTEROID_ROCK.get()), this.modelOutput);
        ItemModel.Unbaked rotatedUnbaked = new RotatingSpecialModelWrapper.Unbaked(baseInventory, unbaked.apply(true), Optional.empty());
        ItemModel.Unbaked regularUnbaked = ItemModelUtils.specialModel(base, unbaked.apply(false));
        this.itemModelOutput.accept(
                rocketItem,
                ItemModelUtils.select(
                        new DisplayContext(),
                        regularUnbaked,
                        ItemModelUtils.when(
                                ItemDisplayContext.GUI,
                                ItemModelUtils.conditional(
                                        ClientConfigProperty.ICONS_ROTATION,
                                        rotatedUnbaked,
                                        ItemModelUtils.plainModel(ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(rocketItem).withPath(path -> path + "_plain"), TextureMapping.layer0(rocketItem), this.modelOutput))
                                )
                        )
                )

        );
    }

    public void createRotationalVehicle(VehicleItem rocketItem, Function<Boolean, ? extends SpecialVehicleRenderer.Unbaked<?>> unbaked) {
        createRotationalVehicle(rocketItem, unbaked, GalacticraftModelTemplates.ROCKET, GalacticraftModelTemplates.ROTATING_ROCKET);
    }

    public void createMeteorChunk(Item meteorChunk) {
        //Identifier model = createFlatItemModel(meteorChunk, ExtendedModelTemplateBuilder.builder().customLoader(ObjModelBuilder::new, obj -> obj.modelLocation(Constants.id("models/entity/thrown_meteor_chunk"))).build());
        Identifier model = ModelLocationUtils.getModelLocation(meteorChunk);
        ItemModel.Unbaked hotModel = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(meteorChunk, "_hot"));
        ItemModel.Unbaked conditionalModel = ItemModelUtils.conditional(new IsHotProperty(), hotModel, ItemModelUtils.plainModel(model));
        this.itemModelOutput.accept(meteorChunk, conditionalModel);
    }
}
