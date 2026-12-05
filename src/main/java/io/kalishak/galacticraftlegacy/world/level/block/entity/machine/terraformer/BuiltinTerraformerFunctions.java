package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer;

import io.kalishak.galacticraftlegacy.data.GalacticraftTags;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.registry.GalacticraftRegistries;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function.DirectTerraforming;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function.HydroTerraforming;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function.PlantTerraforming;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function.TerraformingFunction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.references.BlockItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

import java.util.Optional;

public class BuiltinTerraformerFunctions {
    public static final ResourceKey<TerraformingFunction> GRASS_REPLACED_SURFACE = key("direct/grass_replaced_surface");
    public static final ResourceKey<TerraformingFunction> SMALL_POOL = key("hydro/water");
    public static final ResourceKey<TerraformingFunction> PLANT_BERRY_BUSH = key("planting/berry_bush");
    public static final ResourceKey<TerraformingFunction> PLANT_OAK_SAPLING = key("planting/oak_sapling");
    public static final ResourceKey<TerraformingFunction> PLANT_BIRCH_SAPLING = key("planting/birch_sapling");
    public static final ResourceKey<TerraformingFunction> PLANT_SPRUCE_SAPLING = key("planting/spruce_sapling");

    public static void bootstrap(BootstrapContext<TerraformingFunction> context) {
        HolderGetter<Block> blocks = context.lookup(Registries.BLOCK);
        HolderGetter<Item> items = context.lookup(Registries.ITEM);

        context.register(
                GRASS_REPLACED_SURFACE,
                new DirectTerraforming(
                        blocks.getOrThrow(GalacticraftTags.Blocks.TERRAFORMS_TO_GRASS),
                        items.getOrThrow(Tags.Items.SEEDS_WHEAT),
                        250,
                        WeightedList.<BlockState>builder()
                                .add(Blocks.DIRT.defaultBlockState(), 4)
                                .add(Blocks.GRASS_BLOCK.defaultBlockState(), 1)
                                .build()
                )
        );
        context.register(
                SMALL_POOL,
                new HydroTerraforming(
                        blocks.getOrThrow(GalacticraftTags.Blocks.TERRAFORMS_TO_WATER),
                        1000
                )
        );
        context.register(
                PLANT_BERRY_BUSH,
                new PlantTerraforming(
                        blocks.getOrThrow(BlockTags.SUPPORTS_VEGETATION),
                        items.getOrThrow(BlockItemIds.SWEET_BERRY_CROP.item()),
                        50,
                        false,
                        0.05F,
                        Optional.of(Blocks.SWEET_BERRY_BUSH.defaultBlockState())
                )
        );
        registerSapling(blocks, items.getOrThrow(BlockItemIds.OAK_SAPLING.item()), context, PLANT_OAK_SAPLING);
        registerSapling(blocks, items.getOrThrow(BlockItemIds.BIRCH_SAPLING.item()), context, PLANT_BIRCH_SAPLING);
        registerSapling(blocks, items.getOrThrow(BlockItemIds.SPRUCE_SAPLING.item()), context, PLANT_SPRUCE_SAPLING);
    }

    private static ResourceKey<TerraformingFunction> key(String name) {
        return Constants.key(GalacticraftRegistries.Keys.TERRAFORM_FUNCTION, name);
    }

    private static void registerSapling(HolderGetter<Block> blocks, Holder<Item> item, BootstrapContext<TerraformingFunction> context, ResourceKey<TerraformingFunction> key) {
        context.register(
                key,
                new PlantTerraforming(
                        blocks.getOrThrow(BlockTags.SUPPORTS_VEGETATION),
                        item,
                        50,
                        false,
                        0.05F,
                        Optional.empty()
                )
        );
    }
}
