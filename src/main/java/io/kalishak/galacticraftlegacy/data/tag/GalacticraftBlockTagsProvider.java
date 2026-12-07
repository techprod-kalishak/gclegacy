/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.data.tag;

import io.kalishak.galacticraftlegacy.Galacticraft;
import io.kalishak.galacticraftlegacy.data.GalacticraftTags;
import io.kalishak.galacticraftlegacy.references.GalacticraftBlockIds;
import io.kalishak.galacticraftlegacy.references.GalacticraftBlockItemIds;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BlockItemTagAppender;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.references.BlockIds;
import net.minecraft.references.BlockItemId;
import net.minecraft.references.BlockItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class GalacticraftBlockTagsProvider extends BlockTagsProvider {

    public GalacticraftBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Galacticraft.MODID);
    }

    protected BlockItemTagAppender<Block> tag(BlockItemTagId tagId) {
        return new BlockItemTagAppender<>(super.tag(tagId.block())) {
            @Override
            protected @NonNull ResourceKey<Block> convertElement(@NonNull BlockItemId element) {
                return element.block();
            }
        };
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider provider) {
        tag(GalacticraftTags.Blocks.INFINIBURN_OPEN_SPACE)
                .add(GalacticraftBlockIds.EMPTY_AIR);
        tag(GalacticraftTags.Blocks.INFINIBURN_VENUS)
                .add(GalacticraftBlockItemIds.VENUS_SOFT_ROCK.block());
        tag(GalacticraftTags.Blocks.METEOR_BLOCK_REPLACEABLE)
                .add(GalacticraftBlockItemIds.ASTEROID_ROCK.block())
                .add(GalacticraftBlockItemIds.ASTEROID_ALUMINUM_ORE.block());
        tag(GalacticraftTags.BlockItems.BASE_STONE_ASTEROID)
                .add(GalacticraftBlockItemIds.ASTEROID_ROCK.block());
        tag(GalacticraftTags.BlockItems.BASE_STONE_MOON)
                .add(GalacticraftBlockItemIds.MOON_ROCK);
        tag(GalacticraftTags.BlockItems.BASE_STONE_MARS)
                .add(GalacticraftBlockItemIds.MARS_STONE.block());
        BlockItemTagAppender<Block> pipes = tag(GalacticraftTags.BlockItems.FLUID_PIPES);
        GalacticraftBlockItemIds.FLUID_PIPE.forEach(pipes::add);
        tag(GalacticraftTags.BlockItems.MOON_CARVER_REPLACEABLES)
                .addTag(GalacticraftTags.BlockItems.BASE_STONE_MOON.block())
                .add(GalacticraftBlockItemIds.MOON_DIRT);
        tag(GalacticraftTags.Blocks.BREATHABLE_AIR)
                .add(BlockIds.VOID_AIR)
                .add(BlockIds.CAVE_AIR)
                .add(GalacticraftBlockIds.OXYGEN_AIR);
        tag(BlockTags.ENDERMAN_HOLDABLE)
                .add(GalacticraftBlockItemIds.MOON_DIRT.block())
                .add(GalacticraftBlockItemIds.MOON_TURF.block())
                .add(GalacticraftBlockItemIds.MARS_REGOLITH.block())
                .add(GalacticraftBlockItemIds.MARS_FINE_REGOLITH.block())
                .add(GalacticraftBlockItemIds.ASTEROID_ROCK.block())
                .add(GalacticraftBlockItemIds.VENUS_SOFT_ROCK.block());
        TagAppender<Block> tintedGlasses = tag(GalacticraftTags.Blocks.CONNECTS_TO_TINTED_GLASS_PANES)
                .addTag(BlockTags.WALLS)
                .addTag(Tags.BlockItems.GLASS_PANES.block())
                .addTag(Tags.BlockItems.BARS.block());
        GalacticraftBlockItemIds.COLORED_TINTED_GLASS_PANE.forEach(id -> tintedGlasses.add(id.block()));
        tag(GalacticraftTags.Blocks.CRUDE_OIL_POOL_REPLACEABLE)
                .addTag(BlockTags.BASE_STONE_OVERWORLD)
                .addTag(BlockTags.SAND)
                .add(BlockItemIds.SANDSTONE.block());
        BlockItemTagAppender<Block> lanternTag = tag(BlockItemTags.LANTERNS)
                .add(GalacticraftBlockItemIds.UNLIT_LANTERN);
        GalacticraftBlockItemIds.UNLIT_COPPER_LANTERN.forEach(lanternTag::add);
        tag(GalacticraftTags.BlockItems.MACHINE)
                .addTag(GalacticraftTags.BlockItems.MACHINE_BASIC.block())
                .addTag(GalacticraftTags.BlockItems.MACHINE_ADVANCED.block());
        tag(GalacticraftTags.BlockItems.MACHINE_BASIC)
                .add(GalacticraftBlockItemIds.COAL_GENERATOR)
                .add(GalacticraftBlockItemIds.ELECTRIC_FURNACE)
                .add(GalacticraftBlockItemIds.OXYGEN_DETECTOR)
                .add(GalacticraftBlockItemIds.CIRCUIT_FABRICATOR)
                .add(GalacticraftBlockItemIds.COMPRESSOR)
                .add(GalacticraftBlockItemIds.OXYGEN_COLLECTOR);
        tag(GalacticraftTags.BlockItems.MACHINE_ADVANCED)
                .add(GalacticraftBlockItemIds.ELECTRIC_COMPRESSOR)
                .add(GalacticraftBlockItemIds.ELECTRIC_ARC_FURNACE);
        tag(GalacticraftTags.BlockItems.NASA_WORKBENCHES)
                .add(GalacticraftBlockItemIds.NASA_WORKBENCH.block())
                .add(GalacticraftBlockItemIds.COMPACT_NASA_WORKBENCH.block());
        tag(BlockTags.NEEDS_STONE_TOOL)
                .add(GalacticraftBlockItemIds.COAL_GENERATOR.block())
                .add(GalacticraftBlockItemIds.CIRCUIT_FABRICATOR.block())
                .add(GalacticraftBlockItemIds.COMPRESSOR.block())
                .add(GalacticraftBlockItemIds.ELECTRIC_COMPRESSOR.block())
                .add(GalacticraftBlockItemIds.OXYGEN_DETECTOR.block())
                .add(GalacticraftBlockItemIds.ELECTRIC_FURNACE.block())
                .add(GalacticraftBlockItemIds.ELECTRIC_ARC_FURNACE.block())
                .add(GalacticraftBlockItemIds.MOON_COPPER_ORE.block())
                .add(GalacticraftBlockItemIds.MOON_CHEESE_ORE.block())
                .add(GalacticraftBlockItemIds.TIN_ORE.block())
                .add(GalacticraftBlockItemIds.DEEPSLATE_TIN_ORE.block())
                .add(GalacticraftBlockItemIds.MOON_TIN_ORE.block())
                .add(GalacticraftBlockItemIds.MARS_COPPER_ORE.block())
                .add(GalacticraftBlockItemIds.MARS_TIN_ORE.block())
                .add(GalacticraftBlockItemIds.MARS_IRON_ORE.block())
                .add(GalacticraftBlockItemIds.VENUS_COPPER_ORE.block())
                .add(GalacticraftBlockItemIds.VENUS_TIN_ORE.block());
        tag(BlockTags.NEEDS_IRON_TOOL)
                .add(GalacticraftBlockItemIds.ASTEROID_ALUMINUM_ORE.block())
                .add(GalacticraftBlockItemIds.ALUMINUM_ORE.block())
                .add(GalacticraftBlockItemIds.DEEPSLATE_ALUMINUM_ORE.block())
                .add(GalacticraftBlockItemIds.SILICON_ORE.block())
                .add(GalacticraftBlockItemIds.DEEPSLATE_SILICON_ORE.block())
                .add(GalacticraftBlockItemIds.MOON_SAPPHIRE_ORE.block())
                .add(GalacticraftBlockItemIds.FALLEN_METEOR.block())
                .add(GalacticraftBlockItemIds.RAW_METEORIC_IRON_BLOCK.block())
                .add(GalacticraftBlockItemIds.METEORIC_IRON_BLOCK.block())
                .add(GalacticraftBlockItemIds.MARS_DESH_ORE.block())
                .add(GalacticraftBlockItemIds.RAW_DESH_BLOCK.block())
                .add(GalacticraftBlockItemIds.DESH_BLOCK.block())
                .add(GalacticraftBlockItemIds.VENUS_ALUMINUM_ORE.block())
                .add(GalacticraftBlockItemIds.VENUS_SILICON_ORE.block())
                .add(GalacticraftBlockItemIds.VENUS_SOLAR_ORE.block());
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .addTag(GalacticraftTags.BlockItems.MACHINE.block())
                .add(GalacticraftBlockItemIds.MOON_ROCK.block())
                .add(GalacticraftBlockItemIds.MOON_ROCK_SLAB.block())
                .add(GalacticraftBlockItemIds.MOON_ROCK_STAIRS.block())
                .add(GalacticraftBlockItemIds.MOON_ROCK_WALL.block())
                .add(GalacticraftBlockItemIds.MOON_COPPER_ORE.block())
                .add(GalacticraftBlockItemIds.MOON_CHEESE_ORE.block())
                .add(GalacticraftBlockItemIds.MOON_TIN_ORE.block())
                .add(GalacticraftBlockItemIds.MOON_SAPPHIRE_ORE.block())
                .add(GalacticraftBlockItemIds.MOON_DUNGEON_BRICKS.block())
                .add(GalacticraftBlockItemIds.MOON_DUNGEON_BRICK_SLAB.block())
                .add(GalacticraftBlockItemIds.MOON_DUNGEON_BRICK_STAIRS.block())
                .add(GalacticraftBlockItemIds.MOON_DUNGEON_BRICK_WALL.block())
                .add(GalacticraftBlockItemIds.ALUMINUM_ORE.block())
                .add(GalacticraftBlockItemIds.DEEPSLATE_ALUMINUM_ORE.block())
                .add(GalacticraftBlockItemIds.ASTEROID_ALUMINUM_ORE.block())
                .add(GalacticraftBlockItemIds.TIN_ORE.block())
                .add(GalacticraftBlockItemIds.DEEPSLATE_TIN_ORE.block())
                .add(GalacticraftBlockItemIds.SILICON_ORE.block())
                .add(GalacticraftBlockItemIds.DEEPSLATE_SILICON_ORE.block())
                .add(GalacticraftBlockItemIds.OIL_CAULDRON.block())
                .add(GalacticraftBlockItemIds.FUEL_CAULDRON.block())
                .add(GalacticraftBlockItemIds.FALLEN_METEOR.block())
                .add(GalacticraftBlockItemIds.SEALED_REDSTONE_WIRE.block())
                .add(GalacticraftBlockItemIds.SEALED_REPEATER.block())
                .add(GalacticraftBlockItemIds.SEALED_COMPARATOR.block())
                .add(GalacticraftBlockItemIds.TIN_DECORATION_BLOCK.block())
                .add(GalacticraftBlockItemIds.TIN_DECORATION_SLAB.block())
                .add(GalacticraftBlockItemIds.TIN_DECORATION_STAIRS.block())
                .add(GalacticraftBlockItemIds.TIN_DECORATION_WALL.block())
                .add(GalacticraftBlockItemIds.TIN_WALL_DECORATION_BLOCK.block())
                .add(GalacticraftBlockItemIds.TIN_WALL_DECORATION_SLAB.block())
                .add(GalacticraftBlockItemIds.TIN_WALL_DECORATION_STAIRS.block())
                .add(GalacticraftBlockItemIds.MARS_STONE.block())
                .add(GalacticraftBlockItemIds.MARS_STONE_SLAB.block())
                .add(GalacticraftBlockItemIds.MARS_STONE_STAIRS.block())
                .add(GalacticraftBlockItemIds.MARS_STONE_PRESSURE_PLATE.block())
                .add(GalacticraftBlockItemIds.MARS_STONE_BUTTON.block())
                .add(GalacticraftBlockItemIds.MARS_COBBLESTONE.block())
                .add(GalacticraftBlockItemIds.MARS_COBBLESTONE_SLAB.block())
                .add(GalacticraftBlockItemIds.MARS_COBBLESTONE_STAIRS.block())
                .add(GalacticraftBlockItemIds.MARS_COBBLESTONE_WALL.block())
                .add(GalacticraftBlockItemIds.MARS_DUNGEON_BRICKS.block())
                .add(GalacticraftBlockItemIds.MARS_DUNGEON_BRICK_SLAB.block())
                .add(GalacticraftBlockItemIds.MARS_DUNGEON_BRICK_STAIRS.block())
                .add(GalacticraftBlockItemIds.MARS_DUNGEON_BRICK_WALL.block())
                .add(GalacticraftBlockItemIds.MARS_COPPER_ORE.block())
                .add(GalacticraftBlockItemIds.MARS_TIN_ORE.block())
                .add(GalacticraftBlockItemIds.MARS_DESH_ORE.block())
                .add(GalacticraftBlockItemIds.MARS_IRON_ORE.block())
                .add(GalacticraftBlockItemIds.RAW_METEORIC_IRON_BLOCK.block())
                .add(GalacticraftBlockItemIds.METEORIC_IRON_BLOCK.block())
                .add(GalacticraftBlockItemIds.RAW_DESH_BLOCK.block())
                .add(GalacticraftBlockItemIds.DESH_BLOCK.block())
                .add(GalacticraftBlockItemIds.ASTEROID_ROCK.block())
                .add(GalacticraftBlockItemIds.ASTEROID_ROCK_SLAB.block())
                .add(GalacticraftBlockItemIds.ASTEROID_ROCK_STAIRS.block())
                .add(GalacticraftBlockItemIds.ASTEROID_ROCK_WALL.block())
                .add(GalacticraftBlockItemIds.VENUS_SOFT_ROCK.block())
                .add(GalacticraftBlockItemIds.VENUS_SOFT_ROCK_SLAB.block())
                .add(GalacticraftBlockItemIds.VENUS_SOFT_ROCK_STAIRS.block())
                .add(GalacticraftBlockItemIds.VENUS_SOFT_ROCK_WALL.block())
                .add(GalacticraftBlockItemIds.VENUS_HARD_ROCK.block())
                .add(GalacticraftBlockItemIds.VENUS_VOLCANIC_ROCK.block())
                .add(GalacticraftBlockItemIds.SCORCHED_VENUS_ROCK.block())
                .add(GalacticraftBlockItemIds.VENUS_DUNGEON_BRICKS.block())
                .add(GalacticraftBlockItemIds.VENUS_DUNGEON_BRICK_SLAB.block())
                .add(GalacticraftBlockItemIds.VENUS_DUNGEON_BRICK_STAIRS.block())
                .add(GalacticraftBlockItemIds.VENUS_DUNGEON_BRICK_WALL.block())
                .add(GalacticraftBlockItemIds.DEEP_VENUS_DUNGEON_BRICKS.block())
                .add(GalacticraftBlockItemIds.DEEP_VENUS_DUNGEON_BRICK_SLAB.block())
                .add(GalacticraftBlockItemIds.DEEP_VENUS_DUNGEON_BRICK_STAIRS.block())
                .add(GalacticraftBlockItemIds.DEEP_VENUS_DUNGEON_BRICK_WALL.block())
                .add(GalacticraftBlockItemIds.VENUS_ALUMINUM_ORE.block())
                .add(GalacticraftBlockItemIds.VENUS_COPPER_ORE.block())
                .add(GalacticraftBlockItemIds.VENUS_SILICON_ORE.block())
                .add(GalacticraftBlockItemIds.VENUS_QUARTZ_ORE.block())
                .add(GalacticraftBlockItemIds.VENUS_LEAD_ORE.block())
                .add(GalacticraftBlockItemIds.VENUS_SOLAR_ORE.block());
        tag(GalacticraftTags.BlockItems.ORES_ALUMINUM)
                .add(GalacticraftBlockItemIds.ALUMINUM_ORE)
                .add(GalacticraftBlockItemIds.DEEPSLATE_ALUMINUM_ORE)
                .add(GalacticraftBlockItemIds.ASTEROID_ALUMINUM_ORE)
                .add(GalacticraftBlockItemIds.VENUS_ALUMINUM_ORE);
        tag(GalacticraftTags.BlockItems.ORES_CHEESE)
                .add(GalacticraftBlockItemIds.MOON_CHEESE_ORE);
        tag(GalacticraftTags.BlockItems.ORES_SAPPHIRE)
                .add(GalacticraftBlockItemIds.MOON_SAPPHIRE_ORE);
        tag(GalacticraftTags.BlockItems.ORES_SILICON)
                .add(GalacticraftBlockItemIds.SILICON_ORE)
                .add(GalacticraftBlockItemIds.DEEPSLATE_SILICON_ORE)
                .add(GalacticraftBlockItemIds.VENUS_SILICON_ORE);
        tag(GalacticraftTags.BlockItems.ORES_ILMENITE)
                .addOptional(GalacticraftBlockItemIds.ASTEROID_TITANIUM_ORE.block());
        tag(GalacticraftTags.BlockItems.ORES_LEAD)
                .add(GalacticraftBlockItemIds.VENUS_LEAD_ORE);
        tag(GalacticraftTags.BlockItems.ORES_SOLAR)
                .add(GalacticraftBlockItemIds.VENUS_SOLAR_ORE);
        tag(GalacticraftTags.BlockItems.ORES_TIN)
                .add(GalacticraftBlockItemIds.TIN_ORE)
                .add(GalacticraftBlockItemIds.DEEPSLATE_TIN_ORE)
                .add(GalacticraftBlockItemIds.MOON_TIN_ORE)
                .add(GalacticraftBlockItemIds.MARS_TIN_ORE)
                .add(GalacticraftBlockItemIds.VENUS_TIN_ORE);
        tag(GalacticraftTags.BlockItems.ORES_DESH)
                .add(GalacticraftBlockItemIds.MARS_DESH_ORE);
        tag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_ALUMINUM)
                .add(GalacticraftBlockItemIds.ALUMINUM_BLOCK);
        tag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_RAW_ALUMINUM)
                .add(GalacticraftBlockItemIds.RAW_ALUMINUM_BLOCK);
        tag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_DESH)
                .add(GalacticraftBlockItemIds.DESH_BLOCK);
        tag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_RAW_DESH)
                .add(GalacticraftBlockItemIds.RAW_DESH_BLOCK);
        tag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_METEORIC_IRON)
                .add(GalacticraftBlockItemIds.METEORIC_IRON_BLOCK);
        tag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_RAW_METEORIC_IRON)
                .add(GalacticraftBlockItemIds.RAW_METEORIC_IRON_BLOCK);
        tag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_TIN)
                .add(GalacticraftBlockItemIds.TIN_BLOCK);
        tag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_RAW_TIN)
                .add(GalacticraftBlockItemIds.RAW_TIN_BLOCK);
        tag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_RAW_SILICON)
                .add(GalacticraftBlockItemIds.RAW_SILICON_BLOCK);
        tag(Tags.BlockItems.ORES)
                .addTag(GalacticraftTags.BlockItems.ORES_ALUMINUM.block())
                .addTag(GalacticraftTags.BlockItems.ORES_CHEESE.block())
                .addTag(GalacticraftTags.BlockItems.ORES_DESH.block())
                .addTag(GalacticraftTags.BlockItems.ORES_ILMENITE.block())
                .addTag(GalacticraftTags.BlockItems.ORES_LEAD.block())
                .addTag(GalacticraftTags.BlockItems.ORES_SAPPHIRE.block())
                .addTag(GalacticraftTags.BlockItems.ORES_SILICON.block())
                .addTag(GalacticraftTags.BlockItems.ORES_TIN.block())
                .addTag(GalacticraftTags.BlockItems.ORES_SOLAR.block());
        tag(Tags.BlockItems.ORES_COPPER)
                .add(GalacticraftBlockItemIds.MOON_COPPER_ORE.block())
                .add(GalacticraftBlockItemIds.MARS_COPPER_ORE.block())
                .add(GalacticraftBlockItemIds.VENUS_COPPER_ORE.block());
        tag(Tags.BlockItems.ORES_IRON)
                .add(GalacticraftBlockItemIds.MARS_IRON_ORE.block());

        tag(GalacticraftTags.Blocks.SEALABLE)
                .addTag(Tags.BlockItems.GLASS_PANES.block());
        tag(GalacticraftTags.BlockItems.SENSOR_GLASSES_DETECTABLE)
                .addTag(Tags.BlockItems.ORES.block())
                .addTag(Tags.BlockItems.STORAGE_BLOCKS_RAW_COPPER.block())
                .addTag(Tags.BlockItems.STORAGE_BLOCKS_RAW_GOLD.block())
                .addTag(Tags.BlockItems.STORAGE_BLOCKS_RAW_IRON.block());
        tag(GalacticraftTags.Blocks.SEALABLE_FROM_BOTTOM)
                .add(BlockItemIds.DIRT_PATH.block())
                .add(BlockItemIds.FARMLAND.block())
                .add(BlockItemIds.ENCHANTING_TABLE.block())
                .add(BlockItemIds.STONECUTTER.block());
        tag(BlockItemTags.SLABS)
                .add(GalacticraftBlockItemIds.MOON_ROCK_SLAB)
                .add(GalacticraftBlockItemIds.MOON_DUNGEON_BRICK_SLAB)
                .add(GalacticraftBlockItemIds.ASTEROID_ROCK_SLAB)
                .add(GalacticraftBlockItemIds.TIN_DECORATION_SLAB)
                .add(GalacticraftBlockItemIds.TIN_WALL_DECORATION_SLAB)
                .add(GalacticraftBlockItemIds.MARS_STONE_SLAB)
                .add(GalacticraftBlockItemIds.MARS_COBBLESTONE_SLAB)
                .add(GalacticraftBlockItemIds.MARS_DUNGEON_BRICK_SLAB)
                .add(GalacticraftBlockItemIds.VENUS_SOFT_ROCK_SLAB)
                .add(GalacticraftBlockItemIds.VENUS_DUNGEON_BRICK_SLAB)
                .add(GalacticraftBlockItemIds.DEEP_VENUS_DUNGEON_BRICK_SLAB);
        tag(BlockItemTags.STAIRS)
                .add(GalacticraftBlockItemIds.MOON_ROCK_STAIRS)
                .add(GalacticraftBlockItemIds.MOON_DUNGEON_BRICK_STAIRS)
                .add(GalacticraftBlockItemIds.ASTEROID_ROCK_STAIRS)
                .add(GalacticraftBlockItemIds.TIN_DECORATION_STAIRS)
                .add(GalacticraftBlockItemIds.TIN_WALL_DECORATION_STAIRS)
                .add(GalacticraftBlockItemIds.MARS_STONE_STAIRS)
                .add(GalacticraftBlockItemIds.MARS_COBBLESTONE_STAIRS)
                .add(GalacticraftBlockItemIds.MARS_DUNGEON_BRICK_STAIRS)
                .add(GalacticraftBlockItemIds.VENUS_SOFT_ROCK_STAIRS)
                .add(GalacticraftBlockItemIds.VENUS_DUNGEON_BRICK_STAIRS)
                .add(GalacticraftBlockItemIds.DEEP_VENUS_DUNGEON_BRICK_STAIRS);
        tag(BlockTags.STONE_BUTTONS)
                .add(GalacticraftBlockItemIds.MARS_STONE_BUTTON.block());
        tag(BlockTags.STONE_PRESSURE_PLATES)
                .add(GalacticraftBlockItemIds.MARS_STONE_PRESSURE_PLATE.block());
        tag(Tags.BlockItems.STORAGE_BLOCKS)
                .addTag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_ALUMINUM.block())
                .addTag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_RAW_ALUMINUM.block())
                .addTag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_RAW_METEORIC_IRON.block())
                .addTag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_METEORIC_IRON.block())
                .addTag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_TIN.block())
                .addTag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_RAW_TIN.block())
                .addTag(GalacticraftTags.BlockItems.STORAGE_BLOCKS_RAW_SILICON.block());
        tag(BlockItemTags.WALLS)
                .add(GalacticraftBlockItemIds.MOON_ROCK_WALL)
                .add(GalacticraftBlockItemIds.MOON_DUNGEON_BRICK_WALL)
                .add(GalacticraftBlockItemIds.ASTEROID_ROCK_WALL)
                .add(GalacticraftBlockItemIds.TIN_DECORATION_WALL)
                .add(GalacticraftBlockItemIds.MARS_COBBLESTONE_WALL)
                .add(GalacticraftBlockItemIds.VENUS_SOFT_ROCK_WALL)
                .add(GalacticraftBlockItemIds.VENUS_DUNGEON_BRICK_WALL)
                .add(GalacticraftBlockItemIds.DEEP_VENUS_DUNGEON_BRICK_WALL);
        tag(GalacticraftTags.BlockItems.LIT_TORCHES_STANDING)
                .add(BlockItemIds.TORCH)
                .add(BlockItemIds.SOUL_TORCH)
                .add(BlockItemIds.COPPER_TORCH);
        tag(GalacticraftTags.Blocks.LIT_TORCHES_WALL)
                .add(BlockIds.WALL_TORCH)
                .add(BlockIds.SOUL_WALL_TORCH)
                .add(BlockIds.COPPER_WALL_TORCH);
        tag(GalacticraftTags.BlockItems.LIT_TORCHES)
                .addTag(GalacticraftTags.BlockItems.LIT_TORCHES_STANDING.block())
                .addTag(GalacticraftTags.Blocks.LIT_TORCHES_WALL);
        tag(GalacticraftTags.Blocks.TERRAFORMS_TO_GRASS)
                .addTag(GalacticraftTags.BlockItems.BASE_STONE_MOON.block())
                .addTag(GalacticraftTags.BlockItems.BASE_STONE_MARS.block());
        tag(GalacticraftTags.Blocks.TERRAFORMS_TO_WATER)
                .add(GalacticraftBlockItemIds.MOON_DIRT.block())
                .add(GalacticraftBlockItemIds.MOON_TURF.block())
                .add(GalacticraftBlockItemIds.MARS_REGOLITH.block())
                .add(GalacticraftBlockItemIds.MARS_FINE_REGOLITH.block());
    }

}
