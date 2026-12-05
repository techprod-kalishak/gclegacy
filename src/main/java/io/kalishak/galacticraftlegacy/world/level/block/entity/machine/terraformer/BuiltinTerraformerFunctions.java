package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer;

import io.kalishak.galacticraftlegacy.data.GalacticraftTags;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.registry.GalacticraftRegistries;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function.DirectTerraforming;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function.HydroTerraforming;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function.PlantTerraforming;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function.TerraformingFunction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

public class BuiltinTerraformerFunctions {
    public static final ResourceKey<TerraformingFunction> GRASS_REPLACED_SURFACE = key("direct/grass_replaced_surface");
    public static final ResourceKey<TerraformingFunction> SMALL_POOL = key("hydro/water");
    public static final ResourceKey<TerraformingFunction> PLANT_BERRY_BUSH = key("planting/berry_bush");
    public static final ResourceKey<TerraformingFunction> PLANT_OAK_SAPLING = key("planting/oak_sapling");
    public static final ResourceKey<TerraformingFunction> PLANT_BIRCH_SAPLING = key("planting/birch_sapling");
    public static final ResourceKey<TerraformingFunction> PLANT_SPRUCE_SAPLING = key("planting/spruce_sapling");

    public static void bootstrap(BootstrapContext<TerraformingFunction> context) {
        HolderGetter<Block> blocks = context.lookup(Registries.BLOCK);

        context.register(
                GRASS_REPLACED_SURFACE,
                new DirectTerraforming(
                        blocks.getOrThrow(GalacticraftTags.Blocks.TERRAFORMS_TO_GRASS),
                        new ItemStack(Items.WHEAT_SEEDS),
                        new FluidStack(Fluids.WATER, 250),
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
                        new FluidStack(Fluids.WATER, 1000)
                )
        );
        context.register(
                PLANT_BERRY_BUSH,
                new PlantTerraforming(
                        blocks.getOrThrow(BlockTags.SUPPORTS_VEGETATION),
                        new ItemStack(Items.SWEET_BERRIES),
                        new FluidStack(Fluids.WATER, 50),
                        false,
                        0.05F,
                        Blocks.SWEET_BERRY_BUSH.defaultBlockState()
                )
        );
        registerSapling(blocks, context, PLANT_OAK_SAPLING, Blocks.OAK_SAPLING);
        registerSapling(blocks, context, PLANT_BIRCH_SAPLING, Blocks.BIRCH_SAPLING);
        registerSapling(blocks, context, PLANT_SPRUCE_SAPLING, Blocks.SPRUCE_SAPLING);
    }

    private static ResourceKey<TerraformingFunction> key(String name) {
        return Constants.key(GalacticraftRegistries.Keys.TERRAFORM_FUNCTION, name);
    }

    private static void registerSapling(HolderGetter<Block> blocks, BootstrapContext<TerraformingFunction> context, ResourceKey<TerraformingFunction> key, Block sapling) {
        context.register(
                key,
                new PlantTerraforming(
                        blocks.getOrThrow(BlockTags.SUPPORTS_VEGETATION),
                        new ItemStack(sapling),
                        new FluidStack(Fluids.WATER, 50),
                        false,
                        0.05F,
                        sapling.defaultBlockState()
                )
        );
    }
}
