/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.client;

import io.kalishak.galacticraftlegacy.Galacticraft;
import io.kalishak.galacticraftlegacy.client.gui.SensorGlassesOverlay;
import io.kalishak.galacticraftlegacy.client.gui.TanksLayer;
import io.kalishak.galacticraftlegacy.client.gui.screens.inventory.DungeonChestScreen;
import io.kalishak.galacticraftlegacy.client.gui.screens.inventory.GearInventoryScreen;
import io.kalishak.galacticraftlegacy.client.gui.screens.inventory.MagneticCraftingTableScreen;
import io.kalishak.galacticraftlegacy.client.gui.screens.inventory.ParachestScreen;
import io.kalishak.galacticraftlegacy.client.gui.screens.inventory.machine.*;
import io.kalishak.galacticraftlegacy.client.gui.screens.inventory.workbench.NasaWorkbenchEmptyPageScreen;
import io.kalishak.galacticraftlegacy.client.gui.screens.inventory.workbench.NasaWorkbenchPageScreen;
import io.kalishak.galacticraftlegacy.client.gui.screens.inventory.workbench.NasaWorkbenchScreen;
import io.kalishak.galacticraftlegacy.client.gui.screens.recipebook.GalacticraftClientRecipeBookCategories;
import io.kalishak.galacticraftlegacy.client.gui.screens.transition.SpaceTravelLoadingScreen;
import io.kalishak.galacticraftlegacy.client.item.ColorByFluid;
import io.kalishak.galacticraftlegacy.client.item.WeightedVehicleItemExtension;
import io.kalishak.galacticraftlegacy.client.model.FlagModel;
import io.kalishak.galacticraftlegacy.client.model.block.EmergencyPostModel;
import io.kalishak.galacticraftlegacy.client.model.block.NasaWorkbenchModel;
import io.kalishak.galacticraftlegacy.client.model.block.SolarPanelModel;
import io.kalishak.galacticraftlegacy.client.model.entity.*;
import io.kalishak.galacticraftlegacy.client.model.gear.FrequencyModuleModel;
import io.kalishak.galacticraftlegacy.client.model.gear.OxygenGearModel;
import io.kalishak.galacticraftlegacy.client.model.gear.OxygenTankModel;
import io.kalishak.galacticraftlegacy.client.model.gear.ParachuteModel;
import io.kalishak.galacticraftlegacy.client.model.geom.GalacticraftModelLayers;
import io.kalishak.galacticraftlegacy.client.model.item.KeyModel;
import io.kalishak.galacticraftlegacy.client.model.item.ThrownMeteorChunkModel;
import io.kalishak.galacticraftlegacy.client.renderer.GalacticraftSheets;
import io.kalishak.galacticraftlegacy.client.renderer.blockentity.*;
import io.kalishak.galacticraftlegacy.client.renderer.entity.*;
import io.kalishak.galacticraftlegacy.client.renderer.entity.layer.gear.GearEquipmentLayer;
import io.kalishak.galacticraftlegacy.client.renderer.entity.layer.gear.OxygenMaskLayer;
import io.kalishak.galacticraftlegacy.client.renderer.entity.monster.*;
import io.kalishak.galacticraftlegacy.client.renderer.entity.state.GearRenderState;
import io.kalishak.galacticraftlegacy.client.renderer.environment.DummyCloudsRenderer;
import io.kalishak.galacticraftlegacy.client.renderer.environment.DummyWeatherRenderer;
import io.kalishak.galacticraftlegacy.client.renderer.environment.sky.MoonSkyRenderer;
import io.kalishak.galacticraftlegacy.client.renderer.environment.sky.OrbitalSkyRenderer;
import io.kalishak.galacticraftlegacy.client.renderer.environment.sky.SpaceSkyRenderer;
import io.kalishak.galacticraftlegacy.client.renderer.item.model.RotatingSpecialModelWrapper;
import io.kalishak.galacticraftlegacy.client.renderer.item.properties.conditional.ClientConfigProperty;
import io.kalishak.galacticraftlegacy.client.renderer.item.properties.conditional.IsHotProperty;
import io.kalishak.galacticraftlegacy.client.renderer.item.properties.numeric.DungeonLocatorAngle;
import io.kalishak.galacticraftlegacy.client.renderer.item.properties.range.FluidAmountProperty;
import io.kalishak.galacticraftlegacy.client.renderer.item.properties.select.SchematicTierProperty;
import io.kalishak.galacticraftlegacy.client.renderer.special.KeySpecialRenderer;
import io.kalishak.galacticraftlegacy.client.renderer.special.NasaWorkbenchSpecialRenderer;
import io.kalishak.galacticraftlegacy.client.renderer.special.vehicle.*;
import io.kalishak.galacticraftlegacy.data.client.GalacticraftSpritesProvider;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.world.entity.GalacticraftEntityTypes;
import io.kalishak.galacticraftlegacy.world.inventory.GalacticraftMenuType;
import io.kalishak.galacticraftlegacy.world.item.GalacticraftItems;
import io.kalishak.galacticraftlegacy.world.level.block.GalacticraftBlocks;
import io.kalishak.galacticraftlegacy.world.level.block.entity.GalacticraftBlockEntityTypes;
import io.kalishak.galacticraftlegacy.world.level.dimension.GalacticraftDimensions;
import io.kalishak.galacticraftlegacy.world.level.material.fluid.GalacticraftFluidType;
import io.kalishak.galacticraftlegacy.world.level.material.fluid.GalacticraftFluids;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;

@SuppressWarnings("unused")
@Mod(value = Galacticraft.MODID, dist = Dist.CLIENT)
public class GalacticraftClient {
    public static final Logger LOGGER = LoggerFactory.getLogger(GalacticraftClient.class);

    public GalacticraftClient(IEventBus bus, ModContainer container) {
        bus.addListener(this::registerAtlases);
        bus.addListener(this::registerClientExtensions);
        bus.addListener(this::registerEntityRenderers);
        bus.addListener(this::registerEnvironmentEffects);
        bus.addListener(this::registerFluidModels);
        bus.addListener(this::registerOverlays);
        bus.addListener(this::registerLayerDefinitions);
        bus.addListener(this::registerScreens);
        bus.addListener(this::registerTintSources);
        bus.addListener(this::registerBlockTintSources);
        bus.addListener(this::registerRangedItemModelProperty);
        bus.addListener(this::registerConditionalItemModelProperty);
        bus.addListener(this::addRenderStates);

        bus.addListener(this::registerSelectItemModelProperty);
        bus.addListener(this::registerItemModelWrappers);
        bus.addListener(this::registerSpecialRenderers);
        bus.addListener(this::registerDimensionTransitionScreen);

        bus.addListener(EntityRenderersEvent.AddLayers.class, GearEquipmentLayer::registerAdditionalLayers);
        bus.addListener(GalacticraftClientRecipeBookCategories::registerBookCategories);
        bus.addListener(GalacticraftKeys::registerKeyMappings);

        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        NeoForge.EVENT_BUS.register(new NeoForgeClientEventHandler());
        NeoForge.EVENT_BUS.addListener(SpaceSkyRenderer::extractSkyRenderState);
    }

    private void registerAtlases(RegisterTextureAtlasesEvent event) {
        event.register(new AtlasManager.AtlasConfig(
                GalacticraftSheets.SCHEMATIC_SHEET,
                GalacticraftSpritesProvider.SCHEMATICS,
                false,
                Set.of()
        ));
        event.register(new AtlasManager.AtlasConfig(
                GalacticraftSheets.PARACHUTE_SHEET,
                GalacticraftSpritesProvider.PARACHUTES,
                false,
                Set.of()
        ));
        event.register(new AtlasManager.AtlasConfig(
                GalacticraftSheets.CELESTIAL_BODY_SHEET,
                GalacticraftSpritesProvider.CELESTIAL_BODIES,
                false,
                Set.of()
        ));
        event.register(new AtlasManager.AtlasConfig(
                GalacticraftSheets.FLAG_SHEET,
                GalacticraftSpritesProvider.FLAGS,
                false,
                Set.of()
        ));
    }

    private void registerEnvironmentEffects(RegisterCustomEnvironmentEffectRendererEvent event) {
        event.registerSkyboxRenderer(MoonSkyRenderer.ID, new MoonSkyRenderer());
        event.registerSkyboxRenderer(OrbitalSkyRenderer.ID, new OrbitalSkyRenderer());

        event.registerCloudRenderer(DummyCloudsRenderer.ID, new DummyCloudsRenderer());
        event.registerWeatherEffectRenderer(DummyWeatherRenderer.ID, new DummyWeatherRenderer());
    }

    private void registerFluidModels(RegisterFluidModelsEvent event) {
        event.register(new FluidModel.Unbaked(
                new Material(Constants.id("block/oxygen")),
                new Material(Constants.id("block/oxygen")),
                null,
                _ -> 0xFFAFEEEE
        ), GalacticraftFluids.OXYGEN::value, GalacticraftFluids.OXYGEN_FLOWING::value);
        event.register(new FluidModel.Unbaked(
                new Material(Constants.id("block/oxygen")),
                new Material(Constants.id("block/oxygen")),
                null,
                _ -> 0xD76453
        ), GalacticraftFluids.LOX::value, GalacticraftFluids.LOX_FLOWING::value);
        event.register(new FluidModel.Unbaked(
                new Material(Constants.id("block/oil_still")),
                new Material(Constants.id("block/oil_flow")),
                null,
                _ -> 0xFF281E15
        ), GalacticraftFluids.OIL::value, GalacticraftFluids.OIL_FLOWING::value);
        event.register(new FluidModel.Unbaked(
                new Material(Constants.id("block/fuel_still")),
                new Material(Constants.id("block/fuel_flow")),
                null,
                _ -> 0xFFECF542
        ), GalacticraftFluids.FUEL::value, GalacticraftFluids.FUEL_FLOWING::value);
        event.register(new FluidModel.Unbaked(
                new Material(Constants.id("block/bacterial_sludge_still")),
                new Material(Constants.id("block/bacterial_sludge_flow")),
                new Material(Constants.id("block/bacterial_sludge_overlay")),
                _ -> 0x073F0A
        ), GalacticraftFluids.BACTERIAL_SLUDGE::value, GalacticraftFluids.BACTERIAL_SLUDGE_FLOWING::value);
        event.register(new FluidModel.Unbaked(
                new Material(Constants.id("block/sulfuric_acid_still")),
                new Material(Constants.id("block/sulfuric_acid_flow")),
                new Material(Constants.id("block/sulfuric_acid_overlay")),
                _ -> 0x70F430
        ), GalacticraftFluids.SULFURIC_ACID::value, GalacticraftFluids.SULFURIC_ACID_FLOWING::value);
    }

    private void registerStandaloneModels(ModelEvent.RegisterStandalone event) {
        event.register(FrequencyModuleModel.BASE_MODEL_KEY, SimpleUnbakedStandaloneModel.quadCollection(FrequencyModuleModel.ID));
        event.register(FrequencyModuleModel.RADAR_MODEL_KEY, SimpleUnbakedStandaloneModel.quadCollection(FrequencyModuleModel.RADAR_ID));
        event.register(ThrownMeteorChunkModel.KEY, SimpleUnbakedStandaloneModel.quadCollection(ThrownMeteorChunkModel.ID));
    }

    private void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public Identifier getRenderOverlayTexture(@NonNull Minecraft mc) {
                return Constants.id("textures/misc/underoil.png");
            }
        }, GalacticraftFluidType.OIL);
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public Identifier getRenderOverlayTexture(@NonNull Minecraft mc) {
                return Constants.id("textures/misc/underfuel.png");
            }
        }, GalacticraftFluidType.FUEL);
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public Identifier getRenderOverlayTexture(@NonNull Minecraft mc) {
                return Constants.id("textures/misc/undersludge.png");
            }
        }, GalacticraftFluidType.BACTERIAL_SLUDGE);
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public Identifier getRenderOverlayTexture(@NonNull Minecraft mc) {
                return Constants.id("textures/misc/underacid.png");
            }
        }, GalacticraftFluidType.SULFURIC_ACID);

        event.registerItem(
                WeightedVehicleItemExtension.INSTANCE,
                GalacticraftItems.TIER_1_ROCKET,
                GalacticraftItems.TIER_2_ROCKET,
                GalacticraftItems.TIER_3_ROCKET,
                GalacticraftItems.CARGO_ROCKET
        );
    }

    private void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(GalacticraftEntityTypes.FLAG.get(), FlagRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.FALLEN_METEOR.get(), FallingBlockRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.SCHEMATIC.get(), SchematicRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.THROWN_METEOR_CHUNK.get(), ThrownMeteorRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.FALLING_PARACHEST.get(), FallingParachestRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.EVOLVED_CREEPER.get(), EvolvedCreeperRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.EVOLVED_ENDERMAN.get(), EvolvedEndermanRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.EVOLVED_SKELETON.get(), EvolvedSkeletonRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.EVOLVED_SPIDER.get(), EvolvedSpiderRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.EVOLVED_ZOMBIE.get(), EvolvedZombieRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.EVOLVED_WITCH.get(), EvolvedWitchRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.ALIEN_VILLAGER.get(), AlienVillagerRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.SKELETON_BOSS.get(), SkeletonBossRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.NO_GRAVITY_MOVING_BLOCK.get(), NoGravityMovingBlockRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.TIER_1_ROCKET.get(), Tier1RocketRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.BUGGY.get(), MoonBuggyRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.TIER_2_ROCKET.get(), Tier2RocketRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.CARGO_ROCKET.get(), CargoRocketRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.TIER_3_ROCKET.get(), Tier3RocketRenderer::new);
        event.registerEntityRenderer(GalacticraftEntityTypes.ASTRO_MINER.get(), AstroMinerRenderer::new);


        event.registerBlockEntityRenderer(GalacticraftBlockEntityTypes.EMERGENCY_POST.get(), EmergencyPostBlockRenderer::new);
        event.registerBlockEntityRenderer(GalacticraftBlockEntityTypes.FLUID_TANK.get(), FluidTankBlockRenderer::new);
        event.registerBlockEntityRenderer(GalacticraftBlockEntityTypes.DUNGEON_CHEST.get(), DungeonBlockRenderer::new);
        event.registerBlockEntityRenderer(GalacticraftBlockEntityTypes.NASA_WORKBENCH.get(), NasaWorkbenchBlockRenderer::new);
        event.registerBlockEntityRenderer(GalacticraftBlockEntityTypes.PARACHEST.get(), ParachestBlockRenderer::new);
        event.registerBlockEntityRenderer(GalacticraftBlockEntityTypes.BASIC_SOLAR_PANEL.get(), SolarPanelBlockRenderer::new);
        event.registerBlockEntityRenderer(GalacticraftBlockEntityTypes.ADVANCED_SOLAR_PANEL.get(), SolarPanelBlockRenderer::new);
        event.registerBlockEntityRenderer(GalacticraftBlockEntityTypes.TERRAFORMER.get(), BubbleDistributorBlockRenderer::new);
    }

    private void registerOverlays(RegisterGuiLayersEvent event) {
        event.registerAboveAll(Constants.id("sensor_glasses"), new SensorGlassesOverlay());
        event.registerBelow(Constants.id("sensor_glasses"), Constants.id("tanks"), new TanksLayer());
    }

    private void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GalacticraftModelLayers.KEY, KeyModel::createLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.OXYGEN_MASK, OxygenMaskLayer::createOxygenMaskLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.OXYGEN_GEAR, OxygenGearModel::createOxygenGearLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.HEAVY_OXYGEN_TANK, OxygenTankModel::createHeavyTankLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.MEDIUM_OXYGEN_TANK, OxygenTankModel::createMediumTankLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.LIGHT_OXYGEN_TANK, OxygenTankModel::createLightTankLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.NASA_WORKBENCH, NasaWorkbenchModel::createArmLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.SOLAR_PANEL, SolarPanelModel::createBodyLayer);
        GalacticraftModelLayers.EMERGENCY_POST.forEach((modelType, layerLocation) -> event.registerLayerDefinition(layerLocation, () -> EmergencyPostModel.createEmergencyPostLayerFor(modelType)));
        event.registerLayerDefinition(GalacticraftModelLayers.PARACHUTE, ParachuteModel::createParachuteLayer);
        ArmorModelSet<LayerDefinition> thermalPadding = PlayerModel.createArmorMeshSet(new CubeDeformation(0.032F), new CubeDeformation(0.06F)).map(layer -> LayerDefinition.create(layer, 64, 32));
        event.registerLayerDefinition(GalacticraftModelLayers.THERMAL_PADDING.head(), thermalPadding::head);
        event.registerLayerDefinition(GalacticraftModelLayers.THERMAL_PADDING.chest(), thermalPadding::chest);
        event.registerLayerDefinition(GalacticraftModelLayers.THERMAL_PADDING.legs(), thermalPadding::legs);
        event.registerLayerDefinition(GalacticraftModelLayers.THERMAL_PADDING.feet(), thermalPadding::feet);
        event.registerLayerDefinition(GalacticraftModelLayers.SHIELD_CONTROLLER, () -> LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(1.4F), false), 64, 64));
        event.registerLayerDefinition(GalacticraftModelLayers.SHIELD_CONTROLLER_SLIM, () -> LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(1.4F), true), 64, 64));
        event.registerLayerDefinition(GalacticraftModelLayers.EVOLVED_CREEPER, EvolvedCreeperModel::createBodyLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.EVOLVED_SPIDER, EvolvedSpiderModel::createBodyLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.EVOLVED_WITCH, EvolvedWitchModel::createBodyLayer);
        MeshTransformer villagerLikeScale = MeshTransformer.scaling(0.9375F);
        event.registerLayerDefinition(GalacticraftModelLayers.ALIEN_VILLAGER, () -> LayerDefinition.create(AlienVillagerModel.createBodyModel(), 64, 64).apply(villagerLikeScale));
        event.registerLayerDefinition(GalacticraftModelLayers.ALIEN_VILLAGER_BABY, () -> LayerDefinition.create(BabyAlienVillagerModel.createBodyModel(), 64, 64));
        event.registerLayerDefinition(GalacticraftModelLayers.ALIEN_VILLAGER_NO_HAT, () -> LayerDefinition.create(AlienVillagerModel.createNoHatModel(), 64, 64).apply(villagerLikeScale));
        event.registerLayerDefinition(GalacticraftModelLayers.ALIEN_VILLAGER_BABY_NO_HAT, () -> LayerDefinition.create(BabyAlienVillagerModel.createNoHatModel(), 64, 64));
        event.registerLayerDefinition(GalacticraftModelLayers.SKELETON_BOSS, SkeletonBossModel::createBodyLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.TIER_1_ROCKET, Tier1RocketModel::createLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.MOON_BUGGY, MoonBuggyModel::createLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.TIER_2_ROCKET, Tier2RocketModel::createLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.CARGO_ROCKET, Tier1RocketModel::createLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.TIER_3_ROCKET, Tier1RocketModel::createLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.ASTRO_MINER, AstroMinerModel::createLayer);
        event.registerLayerDefinition(GalacticraftModelLayers.FLAG, FlagModel::createBaseLayer);
    }

    private void registerScreens(RegisterMenuScreensEvent event) {
        event.register(GalacticraftMenuType.ELECTRIC_FURNACE.get(), ElectricFurnaceScreen::new);
        event.register(GalacticraftMenuType.ELECTRIC_ARC_FURNACE.get(), ElectricArcFurnaceScreen::new);
        event.register(GalacticraftMenuType.COAL_GENERATOR.get(), CoalGeneratorScreen::new);
        event.register(GalacticraftMenuType.CIRCUIT_FABRICATOR.get(), CircuitFabricatorScreen::new);
        event.register(GalacticraftMenuType.COMPRESSOR.get(), CompressorScreen::new);
        event.register(GalacticraftMenuType.DUNGEON_CHEST.get(), DungeonChestScreen::new);
        event.register(GalacticraftMenuType.ELECTRIC_COMPRESSOR.get(), ElectricCompressorScreen::new);
        event.register(GalacticraftMenuType.GEAR.get(), GearInventoryScreen::new);
        event.register(GalacticraftMenuType.MAGNETIC_CRAFTING.get(), MagneticCraftingTableScreen::new);
        event.register(GalacticraftMenuType.PARACHEST.get(), ParachestScreen::new);
        event.register(GalacticraftMenuType.OXYGEN_COLLECTOR.get(), OxygenCollectorScreen::new);
        event.register(GalacticraftMenuType.SOLAR_PANEL.get(), SolarPanelScreen::new);
        event.register(GalacticraftMenuType.TERRAFORMER.get(), TerraformerScreen::new);

        event.register(GalacticraftMenuType.NASA_WORKBENCH.get(), NasaWorkbenchScreen::new);
        event.register(GalacticraftMenuType.NASA_WORKBENCH_PAGE.get(), NasaWorkbenchPageScreen::new);
        event.register(GalacticraftMenuType.NASA_WORKBENCH_EMPTY_PAGE.get(), NasaWorkbenchEmptyPageScreen::new);
    }

    private void registerDimensionTransitionScreen(RegisterDimensionTransitionScreenEvent event) {
        event.registerIncomingEffect(GalacticraftDimensions.MOON, SpaceTravelLoadingScreen::new);
    }

    private void registerTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(Constants.id("color_by_fluid"), ColorByFluid.CODEC);
    }

    private void registerBlockTintSources(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(GalacticraftBlockTintSources.meteor()), GalacticraftBlocks.FALLEN_METEOR.get());
    }

    private void registerRangedItemModelProperty(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(Constants.id("fluid_amount"), FluidAmountProperty.CODEC);
        event.register(Constants.id("dungeon_location"), DungeonLocatorAngle.MAP_CODEC);
    }

    private void registerItemModelWrappers(RegisterItemModelsEvent event) {
        event.register(Constants.id("special_rotating"), RotatingSpecialModelWrapper.Unbaked.MAP_CODEC);
    }

    private void registerSpecialRenderers(RegisterSpecialModelRendererEvent event) {
        event.register(Constants.id("key_renderer"), KeySpecialRenderer.Unbaked.MAP_CODEC);
        event.register(Constants.id("nasa_workbench_renderer"), NasaWorkbenchSpecialRenderer.Unbaked.MAP_CODEC);

        event.register(Constants.id("tier_1_rocket"), Tier1RocketSpecialRenderer.Unbaked.MAP_CODEC);
        event.register(Constants.id("buggy"), BuggySpecialRenderer.Unbaked.MAP_CODEC);
        event.register(Constants.id("tier_2_rocket"), Tier2RocketSpecialRenderer.Unbaked.MAP_CODEC);
        event.register(Constants.id("tier_3_rocket"), Tier3RocketSpecialRenderer.Unbaked.MAP_CODEC);
        event.register(Constants.id("cargo_rocket"), CargoRocketSpecialRenderer.Unbaked.MAP_CODEC);
        event.register(Constants.id("astro_miner"), AstroMinerSpecialRenderer.Unbaked.MAP_CODEC);
    }

    private void registerConditionalItemModelProperty(RegisterConditionalItemModelPropertyEvent event) {
        event.register(Constants.id("is_hot"), IsHotProperty.MAP_CODEC);
        event.register(Constants.id("icon_rotate"), ClientConfigProperty.MAP_CODEC);
    }

    private void addRenderStates(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(
                new AvatarRenderStateModifier() {
                    @Override
                    public <T extends Avatar & ClientAvatarEntity> void accept(@NonNull T avatar, @NonNull AvatarRenderState renderState) {
                        GearRenderState.appendPlayerRenderStates(avatar, renderState);
                    }
                }
        );
    }

    private void registerSelectItemModelProperty(RegisterSelectItemModelPropertyEvent event) {
        event.register(Constants.id("schematic_level"), SchematicTierProperty.TYPE);
    }
}
