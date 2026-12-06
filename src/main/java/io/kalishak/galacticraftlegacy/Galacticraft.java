/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy;

import io.kalishak.galacticraftlegacy.advancements.GalacticraftCriteriaTriggers;
import io.kalishak.galacticraftlegacy.attachment.GalacticraftAttachments;
import io.kalishak.galacticraftlegacy.component.GalacticraftDataComponents;
import io.kalishak.galacticraftlegacy.component.flag.FlagTypeProviders;
import io.kalishak.galacticraftlegacy.config.ClientConfig;
import io.kalishak.galacticraftlegacy.config.CommonConfig;
import io.kalishak.galacticraftlegacy.config.ServerConfig;
import io.kalishak.galacticraftlegacy.config.condition.GalacticraftConditions;
import io.kalishak.galacticraftlegacy.data.GalacticraftData;
import io.kalishak.galacticraftlegacy.data.datamap.GalacticraftDataMaps;
import io.kalishak.galacticraftlegacy.data.villager.GalacticraftPoiTypes;
import io.kalishak.galacticraftlegacy.data.villager.GalacticraftVillagerProfession;
import io.kalishak.galacticraftlegacy.data.worldgen.feature.GalacticraftFeatures;
import io.kalishak.galacticraftlegacy.galaxies.GalacticraftCelestialTypes;
import io.kalishak.galacticraftlegacy.network.GalacticraftNetworkHandler;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.registry.GalacticraftRegistries;
import io.kalishak.galacticraftlegacy.registry.PackedNodeNetworkTypes;
import io.kalishak.galacticraftlegacy.server.commands.GalacticraftCommands;
import io.kalishak.galacticraftlegacy.sounds.GalacticraftSounds;
import io.kalishak.galacticraftlegacy.world.attribute.GalacticraftEnvironmentAttributes;
import io.kalishak.galacticraftlegacy.world.entity.GalacticraftEntityTypes;
import io.kalishak.galacticraftlegacy.world.entity.ai.attributes.GalacticraftAttributes;
import io.kalishak.galacticraftlegacy.world.entity.ai.sensing.GalacticraftSensorTypes;
import io.kalishak.galacticraftlegacy.world.entity.npc.villager.GalacticraftVillagerTypes;
import io.kalishak.galacticraftlegacy.world.inventory.GalacticraftMenuType;
import io.kalishak.galacticraftlegacy.world.item.GalacticraftCreativeModeTabs;
import io.kalishak.galacticraftlegacy.world.item.GalacticraftItems;
import io.kalishak.galacticraftlegacy.world.item.crafting.GalacticraftRecipeBookCategories;
import io.kalishak.galacticraftlegacy.world.item.crafting.display.GalacticraftRecipeDisplay;
import io.kalishak.galacticraftlegacy.world.item.crafting.display.GalacticraftSlotDisplays;
import io.kalishak.galacticraftlegacy.world.item.crafting.ingredient.GalacticraftIngredientTypes;
import io.kalishak.galacticraftlegacy.world.item.crafting.recipe.GalacticraftRecipeSerializer;
import io.kalishak.galacticraftlegacy.world.item.crafting.recipe.GalacticraftRecipeType;
import io.kalishak.galacticraftlegacy.world.level.GalacticraftParticleTypes;
import io.kalishak.galacticraftlegacy.world.level.block.GalacticraftBlocks;
import io.kalishak.galacticraftlegacy.world.level.block.cauldron.GalacticraftCauldronInteractions;
import io.kalishak.galacticraftlegacy.world.level.block.dispenser.GalacticraftDispenserBehaviors;
import io.kalishak.galacticraftlegacy.world.level.block.entity.GalacticraftBlockEntityTypes;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.status.MachineStatusRegistry;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function.BuiltinTerraformingFunctionTypes;
import io.kalishak.galacticraftlegacy.world.level.dimension.transition.BuiltinTransitionType;
import io.kalishak.galacticraftlegacy.world.level.dimension.transition.LanderPlanetaryTransition;
import io.kalishak.galacticraftlegacy.world.level.material.fluid.GalacticraftFluidType;
import io.kalishak.galacticraftlegacy.world.level.material.fluid.GalacticraftFluids;
import io.kalishak.galacticraftlegacy.world.level.storage.loot.functions.GalacticraftLootFunctions;
import io.kalishak.galacticraftlegacy.world.level.storage.loot.predicates.GalacticraftLootItemConditions;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlags;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.RegisterCauldronFluidContentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Galacticraft.MODID)
public class Galacticraft {
    public static final String MODID = "galacticraftlegacy";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);
    public static final FeatureFlag ADVENTURE_MODE = FeatureFlags.REGISTRY.getFlag(Constants.id("adventure_mode"));

    public Galacticraft(IEventBus modEventBus, ModContainer modContainer) {
        GalacticraftAttachments.init(modEventBus);
        GalacticraftAttributes.init(modEventBus);
        GalacticraftBlocks.init(modEventBus);
        GalacticraftBlockEntityTypes.init(modEventBus);
        GalacticraftConditions.init(modEventBus);
        GalacticraftCreativeModeTabs.init(modEventBus);
        GalacticraftCriteriaTriggers.init(modEventBus);
        GalacticraftDataComponents.init(modEventBus);
        GalacticraftEntityTypes.init(modEventBus);
        GalacticraftEnvironmentAttributes.init(modEventBus);
        FlagTypeProviders.init(modEventBus);
        GalacticraftFeatures.init(modEventBus);
        GalacticraftFluidType.init(modEventBus);
        GalacticraftFluids.init(modEventBus);
        GalacticraftCelestialTypes.init(modEventBus);
        GalacticraftItems.init(modEventBus);
        GalacticraftIngredientTypes.init(modEventBus);
        GalacticraftLootItemConditions.init(modEventBus);
        GalacticraftLootFunctions.init(modEventBus);
        MachineStatusRegistry.init(modEventBus);
        GalacticraftMenuType.init(modEventBus);
        PackedNodeNetworkTypes.init(modEventBus);
        GalacticraftParticleTypes.init(modEventBus);
        GalacticraftPoiTypes.init(modEventBus);
        GalacticraftRecipeBookCategories.init(modEventBus);
        GalacticraftRecipeDisplay.init(modEventBus);
        GalacticraftRecipeSerializer.init(modEventBus);
        GalacticraftRecipeType.init(modEventBus);
        GalacticraftSensorTypes.init(modEventBus);
        GalacticraftSounds.init(modEventBus);
        GalacticraftSlotDisplays.init(modEventBus);
        BuiltinTerraformingFunctionTypes.init(modEventBus);
        BuiltinTransitionType.init(modEventBus);
        GalacticraftVillagerProfession.init(modEventBus);
        GalacticraftVillagerTypes.init(modEventBus);

        modEventBus.addListener(this::setup);
        modEventBus.addListener(this::registerCauldronFluids);
        modEventBus.addListener(LanderPlanetaryTransition::onConfigReloaded);

        GalacticraftCauldronInteractions.init(modEventBus);
        modEventBus.addListener(GalacticraftNetworkHandler::registerPackets);
        modEventBus.addListener(GalacticraftDataMaps::registerDataMaps);
        modEventBus.register(GalacticraftData.class);
        modEventBus.register(GalacticraftRegistries.class);

        NeoForge.EVENT_BUS.register(new NeoEventHandler());
        NeoForge.EVENT_BUS.addListener(GalacticraftCommands::registerCommands);
        modContainer.registerConfig(ModConfig.Type.SYNCED, ServerConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.LOCAL, CommonConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(GalacticraftDispenserBehaviors::registerDispenseBehaviors);
    }

    private void registerCauldronFluids(RegisterCauldronFluidContentEvent event) {
        event.register(GalacticraftBlocks.OIL_CAULDRON.get(), GalacticraftFluids.OIL.get(), 1000, null);
        event.register(GalacticraftBlocks.FUEL_CAULDRON.get(), GalacticraftFluids.FUEL.get(), 1000, null);
    }
}
