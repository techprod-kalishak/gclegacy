/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.level.block.entity;

import io.kalishak.galacticraftlegacy.Galacticraft;
import io.kalishak.galacticraftlegacy.references.GalacticraftBlockEntityIds;
import io.kalishak.galacticraftlegacy.registry.deferred.DeferredBlockEntityTypeRegister;
import io.kalishak.galacticraftlegacy.world.level.block.GalacticraftBlocks;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.CompressorBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.LaunchControllerBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.OxygenDetectorBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.electric.*;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.oxygen.OxygenCollectorBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.TerraformerBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.block.entity.spawner.SkeletonBossSpawnerBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.block.entity.wire.ColoredPipeBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.block.entity.wire.DenseWireBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.block.entity.wire.WireBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Set;

public final class GalacticraftBlockEntityTypes {
    private static final DeferredBlockEntityTypeRegister REGISTRY = DeferredBlockEntityTypeRegister.createBlockEntities(Galacticraft.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BasicSolarPanelBlockEntity>> BASIC_SOLAR_PANEL = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.BASIC_SOLAR_PANEL,
            BasicSolarPanelBlockEntity::new,
            GalacticraftBlocks.BASIC_SOLAR_PANEL
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AdvancedSolarPanelBlockEntity>> ADVANCED_SOLAR_PANEL = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.ADVANCED_SOLAR_PANEL,
            AdvancedSolarPanelBlockEntity::new,
            GalacticraftBlocks.ADVANCED_SOLAR_PANEL
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricArcFurnaceBlockEntity>> ELECTRIC_ARC_FURNACE = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.ELECTRIC_ARC_FURNACE,
            ElectricArcFurnaceBlockEntity::new,
            GalacticraftBlocks.ELECTRIC_ARC_FURNACE
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ColoredPipeBlockEntity>> COLORED_PIPE = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.FLUID_PIPE,
            ColoredPipeBlockEntity::new,
            Set.copyOf(GalacticraftBlocks.FLUID_PIPE.asList())
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressorBlockEntity>> COMPRESSOR = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.COMPRESSOR,
            CompressorBlockEntity::new,
            GalacticraftBlocks.COMPRESSOR
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DungeonChestBlockEntity>> DUNGEON_CHEST = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.DUNGEON_CHEST,
            DungeonChestBlockEntity::new,
            Set.of(
                    GalacticraftBlocks.MOON_DUNGEON_CHEST,
                    GalacticraftBlocks.MARS_DUNGEON_CHEST,
                    GalacticraftBlocks.VENUS_DUNGEON_CHEST
            )
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricCompressorBlockEntity>> ELECTRIC_COMPRESSOR = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.ELECTRIC_COMPRESSOR,
            ElectricCompressorBlockEntity::new,
            GalacticraftBlocks.ELECTRIC_COMPRESSOR
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AdvancedCompressorBlockEntity>> ADVANCED_COMPRESSOR = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.ADVANCED_COMPRESSOR,
            AdvancedCompressorBlockEntity::new,
            GalacticraftBlocks.ADVANCED_COMPRESSOR
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricFurnaceBlockEntity>> ELECTRIC_FURNACE = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.ELECTRIC_FURNACE,
            ElectricFurnaceBlockEntity::new,
            GalacticraftBlocks.ELECTRIC_FURNACE
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EmergencyPostBlockEntity>> EMERGENCY_POST = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.EMERGENCY_POST,
            EmergencyPostBlockEntity::new,
            GalacticraftBlocks.EMERGENCY_POST
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FallenMeteorBlockEntity>> FALLEN_METEOR = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.FALLEN_METEOR,
            FallenMeteorBlockEntity::new,
            GalacticraftBlocks.FALLEN_METEOR
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidTankBlockEntity>> FLUID_TANK = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.FLUID_TANK,
            FluidTankBlockEntity::new,
            GalacticraftBlocks.FLUID_TANK
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuelingPadBlockEntity>> FUELING_PAD = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.FUELING_PAD,
            FuelingPadBlockEntity::new,
            GalacticraftBlocks.FUELING_PAD
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoalGeneratorBlockEntity>> COAL_GENERATOR = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.COAL_GENERATOR,
            CoalGeneratorBlockEntity::new,
            GalacticraftBlocks.COAL_GENERATOR
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CircuitFabricatorBlockEntity>> CIRCUIT_FABRICATOR = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.CIRCUIT_FABRICATOR,
            CircuitFabricatorBlockEntity::new,
            GalacticraftBlocks.CIRCUIT_FABRICATOR
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LandingPadBlockEntity>> LANDING_PAD = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.LANDING_PAD,
            LandingPadBlockEntity::new,
            GalacticraftBlocks.LANDING_PAD
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LaunchControllerBlockEntity>> LAUNCH_CONTROLLER = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.LAUNCH_CONTROLLER,
            LaunchControllerBlockEntity::new,
            Set.of()
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MagneticCraftingBlockEntity>> MAGNETIC_CRAFTING_TABLE = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.MAGNETIC_CRAFTING_TABLE,
            MagneticCraftingBlockEntity::new,
            GalacticraftBlocks.MAGNETIC_CRAFTING_TABLE
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParachestBlockEntity>> PARACHEST = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.PARACHEST,
            ParachestBlockEntity::new,
            Set.of(
                    GalacticraftBlocks.PARACHEST,
                    GalacticraftBlocks.PARACHEST_18,
                    GalacticraftBlocks.PARACHEST_36,
                    GalacticraftBlocks.PARACHEST_54
            )
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OxygenCollectorBlockEntity>> OXYGEN_COLLECTOR = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.OXYGEN_COLLECTOR,
            OxygenCollectorBlockEntity::new,
            GalacticraftBlocks.OXYGEN_COLLECTOR
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OxygenDetectorBlockEntity>> OXYGEN_DETECTOR = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.OXYGEN_DETECTOR,
            OxygenDetectorBlockEntity::new,
            GalacticraftBlocks.OXYGEN_DETECTOR
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WireBlockEntity>> WIRE = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.WIRE,
            WireBlockEntity::new,
            GalacticraftBlocks.ALUMINUM_WIRE
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DenseWireBlockEntity>> DENSE_WIRE = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.DENSE_WIRE,
            DenseWireBlockEntity::new,
            GalacticraftBlocks.HEAVY_ALUMINUM_WIRE
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NasaWorkbenchBlockEntity>> NASA_WORKBENCH = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.NASA_WORKBENCH,
            NasaWorkbenchBlockEntity::new,
            GalacticraftBlocks.NASA_WORKBENCH
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SkeletonBossSpawnerBlockEntity>> SKELETON_BOSS_SPAWNER = REGISTRY.registerBlockEntity(
            "skeleton_boss_spawner",
            SkeletonBossSpawnerBlockEntity::new,
            Set.of()
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TerraformerBlockEntity>> TERRAFORMER = REGISTRY.registerBlockEntity(
            GalacticraftBlockEntityIds.TERRAFORMER,
            TerraformerBlockEntity::new,
            GalacticraftBlocks.TERRAFORMER
    );

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        AbstractSolarPanelBlockEntity.registerCapabilities(BASIC_SOLAR_PANEL.get(), event);
        AbstractSolarPanelBlockEntity.registerCapabilities(ADVANCED_SOLAR_PANEL.get(), event);
        CircuitFabricatorBlockEntity.registerCapabilities(event);
        CoalGeneratorBlockEntity.registerCapabilities(event);
        ColoredPipeBlockEntity.registerCapabilities(event);
        CompressorBlockEntity.registerItemCapabilities(event);
        DungeonChestBlockEntity.registerCapabilities(event);
        ElectricCompressorBlockEntity.registerCapabilities(event);
        EmergencyPostBlockEntity.registerCapability(event);
        AbstractElectricFurnaceBlockEntity.registerCapabilities(event, ELECTRIC_FURNACE.get());
        AbstractElectricFurnaceBlockEntity.registerCapabilities(event, ELECTRIC_ARC_FURNACE.get());
        FluidTankBlockEntity.registerCapability(event);
        MagneticCraftingBlockEntity.registerCapabilities(event);
        ParachestBlockEntity.registerCapabilities(event);
        OxygenCollectorBlockEntity.registerCapabilities(event);
        TerraformerBlockEntity.registerCapabilities(event);
        WireBlockEntity.registerCapabilities(event, WIRE.get());
        WireBlockEntity.registerCapabilities(event, DENSE_WIRE.get());
    }

    public static void init(IEventBus bus) {
        REGISTRY.register(bus);
        bus.addListener(GalacticraftBlockEntityTypes::registerCapabilities);
    }
}
