/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.data.recipes;

import io.kalishak.galacticraftlegacy.advancements.MissingGearTrigger;
import io.kalishak.galacticraftlegacy.advancements.SchematicUnlockedTrigger;
import io.kalishak.galacticraftlegacy.component.SchematicVariant;
import io.kalishak.galacticraftlegacy.data.GalacticraftTags;
import io.kalishak.galacticraftlegacy.data.client.GalacticraftBlockFamilies;
import io.kalishak.galacticraftlegacy.data.recipes.builder.CompressingRecipeBuilder;
import io.kalishak.galacticraftlegacy.data.recipes.builder.ElectricCookingRecipeBuilder;
import io.kalishak.galacticraftlegacy.data.recipes.builder.FabricatingRecipeBuilder;
import io.kalishak.galacticraftlegacy.data.recipes.builder.VehicleCraftingRecipeBuilder;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.registry.BuiltinSchematicVariants;
import io.kalishak.galacticraftlegacy.world.item.GalacticraftItems;
import io.kalishak.galacticraftlegacy.world.item.crafting.FabricatingBookCategory;
import io.kalishak.galacticraftlegacy.world.item.crafting.ingredient.ContainsFluidIngredient;
import io.kalishak.galacticraftlegacy.world.item.crafting.recipe.rocket.VehicleCraftingDataRecipes;
import io.kalishak.galacticraftlegacy.world.level.material.fluid.GalacticraftFluids;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.predicates.DistancePredicate;
import net.minecraft.advancements.predicates.GameTypePredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.predicates.entity.PlayerPredicate;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.DistanceTrigger;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.*;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.UnaryOperator;

@SuppressWarnings("all")
public class GalacticraftRecipeProvider extends RecipeProvider {
    private static final List<ItemLike> ALUMINUM_SMELTABLE = List.of(
            GalacticraftItems.RAW_ALUMINUM,
            GalacticraftItems.ALUMINUM_ORE,
            GalacticraftItems.DEEPSLATE_ALUMINUM_ORE,
            GalacticraftItems.VENUS_ALUMINUM_ORE
    );
    private static final List<ItemLike> COPPER_SMELTABLE = List.of(
            GalacticraftItems.MOON_COPPER_ORE,
            GalacticraftItems.MARS_COPPER_ORE,
            GalacticraftItems.VENUS_COPPER_ORE
    );
    private static final List<ItemLike> DESH_SMELTABLE = List.of(
            GalacticraftItems.RAW_DESH
    );
    private static final List<ItemLike> IRON_SMELTABLE = List.of(
            GalacticraftItems.MARS_IRON_ORE,
            GalacticraftItems.IRON_SHARD
    );
    private static final List<ItemLike> LEAD_SMELTABLE = List.of(
            GalacticraftItems.RAW_LEAD,
            GalacticraftItems.VENUS_LEAD_ORE
    );
    private static final List<ItemLike> METEORIC_IRON_SMELTABLE = List.of(
            GalacticraftItems.RAW_METEORIC_IRON
    );
    private static final List<ItemLike> SILICON_SMELTABLE = List.of(
            GalacticraftItems.SILICON_ORE,
            GalacticraftItems.DEEPSLATE_SILICON_ORE,
            GalacticraftItems.VENUS_SILICON_ORE
    );
    private static final List<ItemLike> TIN_SMELTABLE = List.of(
            GalacticraftItems.RAW_TIN,
            GalacticraftItems.TIN_ORE,
            GalacticraftItems.DEEPSLATE_TIN_ORE,
            GalacticraftItems.MOON_TIN_ORE,
            GalacticraftItems.VENUS_TIN_ORE
    );
    private static final List<ItemLike> TITANIUM_SMELTABLE = List.of(
            GalacticraftItems.RAW_TITANIUM,
            GalacticraftItems.TITANIUM_SHARD
    );

    public GalacticraftRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }

    @Override
    protected void buildRecipes() {
        buildCraftingRecipes();
        buildCookingRecipes();
        buildFabricatorRecipes();
        buildCompressorRecipes();
        buildHeatingOnlyRecipes();
        buildVehicleCrafting();
    }

    private void buildVehicleCrafting() {
        HolderSet<Item> heavyDutyPlates = this.items.getOrThrow(GalacticraftTags.Items.PLATES_HEAVY_DUTY);

        VehicleCraftingRecipeBuilder.rocket(VehicleCraftingDataRecipes.TIER_1_ROCKET, GalacticraftItems.TIER_1_ROCKET)
                .unlockedBy(getHasName(GalacticraftItems.NASA_WORKBENCH), has(GalacticraftItems.NASA_WORKBENCH))
                .withIngredient(GalacticraftItems.ROCKET_NOSE_CONE)
                .withIngredients(heavyDutyPlates, 8)
                .withIngredients(GalacticraftItems.ROCKET_FINS, 2)
                .withIngredient(GalacticraftItems.ROCKET_ENGINE)
                .withIngredients(GalacticraftItems.ROCKET_FINS, 2)
                .save(this.output);
        VehicleCraftingRecipeBuilder.rocket(VehicleCraftingDataRecipes.MOON_BUGGY, GalacticraftItems.BUGGY)
                .hasSchematic(BuiltinSchematicVariants.MOON_BUGGY)
                .withIngredients(heavyDutyPlates, 5)
                .withIngredient(GalacticraftItems.BUGGY_SEAT)
                .withIngredients(heavyDutyPlates, 6)
                .withIngredients(GalacticraftItems.BUGGY_WHEEL, 4)
                .save(this.output);
        VehicleCraftingRecipeBuilder.rocket(VehicleCraftingDataRecipes.TIER_2_ROCKET, GalacticraftItems.TIER_2_ROCKET)
                .hasSchematic(BuiltinSchematicVariants.TIER_2_ROCKET)
                .withIngredient(GalacticraftItems.ROCKET_NOSE_CONE)
                .withIngredients(this.items.getOrThrow(GalacticraftTags.Items.PLATES_HEAVY_DUTY_2), 10)
                .withIngredient(GalacticraftItems.ROCKET_BOOSTER)
                .withIngredients(GalacticraftItems.ROCKET_FINS, 2)
                .withIngredient(GalacticraftItems.ROCKET_ENGINE)
                .withIngredient(GalacticraftItems.ROCKET_BOOSTER)
                .withIngredients(GalacticraftItems.ROCKET_FINS, 2)
                .save(this.output);
        VehicleCraftingRecipeBuilder.rocket(VehicleCraftingDataRecipes.CARGO_ROCKET, GalacticraftItems.CARGO_ROCKET)
                .hasSchematic(BuiltinSchematicVariants.CARGO_ROCKET)
                .withIngredient(GalacticraftItems.ROCKET_NOSE_CONE)
                .withIngredients(heavyDutyPlates, 11)
                .withIngredients(GalacticraftItems.ROCKET_FINS, 2)
                .withIngredient(GalacticraftItems.ROCKET_ENGINE)
                .withIngredients(GalacticraftItems.ROCKET_FINS, 2)
                .save(this.output);
        VehicleCraftingRecipeBuilder.rocket(VehicleCraftingDataRecipes.TIER_3_ROCKET, GalacticraftItems.TIER_3_ROCKET)
                .hasSchematic(BuiltinSchematicVariants.TIER_3_ROCKET)
                .withIngredient(GalacticraftItems.HEAVY_NOSE_CONE)
                .withIngredients(this.items.getOrThrow(GalacticraftTags.Items.PLATES_HEAVY_DUTY_3), 10)
                .withIngredient(GalacticraftItems.ROCKET_BOOSTER)
                .withIngredients(GalacticraftItems.HEAVY_ROCKET_FINS, 2)
                .withIngredient(GalacticraftItems.HEAVY_ROCKET_ENGINE)
                .withIngredient(GalacticraftItems.ROCKET_BOOSTER)
                .withIngredients(GalacticraftItems.HEAVY_ROCKET_FINS, 2)
                .save(this.output);
        VehicleCraftingRecipeBuilder.rocket(VehicleCraftingDataRecipes.ASTRO_MINER, GalacticraftItems.ASTRO_MINER)
                .hasSchematic(BuiltinSchematicVariants.ASTRO_MINER)
                .withIngredient(heavyDutyPlates)
                .withIngredient(GalacticraftItems.ORION_DRIVE)
                .withIngredient(heavyDutyPlates)
                .withIngredient(GalacticraftItems.ORION_DRIVE)
                .withIngredient(heavyDutyPlates)
                .withIngredient(GalacticraftItems.ORION_DRIVE)
                .withIngredient(GalacticraftItems.ADVANCED_WAFER)
                .withIngredients(this.items.getOrThrow(Tags.BlockItems.CHESTS.item()), 2)
                .withIngredient(GalacticraftItems.ORION_DRIVE)
                .withIngredient(GalacticraftItems.ORION_DRIVE)
                .withIngredient(heavyDutyPlates)
                .withIngredient(GalacticraftItems.ORION_DRIVE)
                .withIngredient(this.items.getOrThrow(GalacticraftTags.Items.PLATES_ALUMINUM))
                .withIngredient(GalacticraftItems.STEEL_POLE)
                .withIngredient(GalacticraftItems.ADVANCED_WAFER)
                .save(this.output);
    }

    private void buildCraftingRecipes() {
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.NASA_WORKBENCH)
                .define('L', Items.LEVER)
                .define('T', Items.REDSTONE_TORCH)
                .define('A', GalacticraftItems.ADVANCED_WAFER)
                .define('S', GalacticraftTags.Items.PLATES_STEEL)
                .define('C', Items.CRAFTING_TABLE)
                .pattern("SCS")
                .pattern("LAL")
                .pattern("STS")
                .unlockedBy(getHasName(GalacticraftItems.ADVANCED_WAFER), has(GalacticraftItems.ADVANCED_WAFER))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.TOOLS, GalacticraftItems.WRENCH)
                .define('S', GalacticraftTags.Items.PLATES_STEEL)
                .define('B', GalacticraftTags.Items.PLATES_BRONZE)
                .pattern("  S")
                .pattern(" B ")
                .pattern("B  ")
                .unlockedBy(getHasName(GalacticraftItems.COMPRESSOR), has(GalacticraftItems.COMPRESSOR))
                .save(this.output);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.SINGLE_SOLAR_MODULE, 2)
                .define('G', Tags.BlockItems.GLASS_BLOCKS.item())
                .define('S', GalacticraftItems.SOLAR_WAFER)
                .define('A', GalacticraftItems.ALUMINUM_WIRE)
                .pattern("GGG")
                .pattern("SSS")
                .pattern("AAA")
                .unlockedBy(getHasName(GalacticraftItems.SOLAR_WAFER), has(GalacticraftItems.SOLAR_WAFER))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.FULL_SOLAR_PANEL)
                .define('G', Tags.BlockItems.GLASS_BLOCKS.item())
                .define('S', GalacticraftItems.SINGLE_SOLAR_MODULE)
                .define('A', GalacticraftItems.ALUMINUM_WIRE)
                .pattern("GGG")
                .pattern("SSS")
                .pattern("AAA")
                .unlockedBy(getHasName(GalacticraftItems.SINGLE_SOLAR_MODULE), has(GalacticraftItems.SINGLE_SOLAR_MODULE))
                .save(this.output);
        foodCanister(GalacticraftItems.CANNED_BEEF, Items.BEEF);
        foodCanister(GalacticraftItems.DEHYDRATED_APPLE, Items.APPLE);
        foodCanister(GalacticraftItems.DEHYDRATED_BEETROOT, Items.BEETROOT);
        foodCanister(GalacticraftItems.DEHYDRATED_CARROT, Items.CARROT);
        foodCanister(GalacticraftItems.DEHYDRATED_MELON, Items.MELON_SLICE);
        foodCanister(GalacticraftItems.DEHYDRATED_POTATO, Items.POTATO);
        foodCanister(GalacticraftItems.DEHYDRATED_PUMPKIN, Items.PUMPKIN_SEEDS);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.TOOLS, GalacticraftItems.FREQUENCY_MODULE)
                .define('P', Items.REPEATER)
                .define('W', GalacticraftItems.BASIC_WAFER)
                .define('A', GalacticraftTags.Items.PLATES_ALUMINUM)
                .define('I', GalacticraftTags.Items.PLATES_IRON)
                .define('R', Items.REDSTONE)
                .pattern(" A ")
                .pattern("IPI")
                .pattern("RWR")
                .unlockedBy("was_in_space", MissingGearTrigger.TriggerInstance.cannotHear(this.output.lookup(Registries.BIOME)))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.THERMAL_CONTROLLER)
                .define('V', GalacticraftItems.OXYGEN_VENT)
                .define('R', Items.REDSTONE)
                .define('S', GalacticraftTags.Items.PLATES_STEEL)
                .define('B', GalacticraftTags.Items.PLATES_BRONZE)
                .define('W', GalacticraftItems.BASIC_WAFER)
                .pattern("RVR")
                .pattern("BSB")
                .pattern("BWB")
                .unlockedBy(getHasName(GalacticraftItems.BASIC_WAFER), has(GalacticraftItems.BASIC_WAFER))
                .unlockedBy(getHasName(GalacticraftItems.OXYGEN_VENT), has(GalacticraftItems.OXYGEN_VENT))
                .save(this.output);
        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, GalacticraftItems.OXYGEN_VENT)
                .requires(Ingredient.of(this.items.getOrThrow(GalacticraftTags.Items.PLATES_TIN)), 3)
                .requires(GalacticraftTags.Items.PLATES_STEEL)
                .unlockedBy(getHasName(GalacticraftItems.COMPRESSED_TIN), has(GalacticraftItems.COMPRESSED_TIN))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.OXYGEN_FAN)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('W', GalacticraftItems.BASIC_WAFER)
                .define('S', GalacticraftTags.Items.PLATES_STEEL)
                .pattern("S S")
                .pattern(" W ")
                .pattern("SRS")
                .unlockedBy(getHasName(GalacticraftItems.BASIC_WAFER), has(GalacticraftItems.BASIC_WAFER))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.OXYGEN_CONCENTRATOR)
                .define('T', GalacticraftTags.Items.PLATES_TIN)
                .define('F', GalacticraftItems.OXYGEN_FAN)
                .define('S', GalacticraftTags.Items.PLATES_STEEL)
                .define('C', GalacticraftItems.TIN_CANISTER)
                .pattern("STS")
                .pattern("TCT")
                .pattern("SFS")
                .unlockedBy(getHasName(GalacticraftItems.OXYGEN_FAN), has(GalacticraftItems.OXYGEN_FAN))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.BUGGY_WHEEL)
                .define('L', Items.LEATHER)
                .define('S', GalacticraftTags.Items.PLATES_STEEL)
                .pattern(" L ")
                .pattern("LSL")
                .pattern(" L ")
                .unlockedBy("has_moon_buggy", hasUnlockedSchematic(BuiltinSchematicVariants.MOON_BUGGY))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.BUGGY_SEAT)
                .define('I', GalacticraftTags.Items.PLATES_IRON)
                .define('S', GalacticraftTags.Items.PLATES_STEEL)
                .pattern("  S")
                .pattern(" IS")
                .pattern("SSS")
                .unlockedBy("has_moon_buggy", hasUnlockedSchematic(BuiltinSchematicVariants.MOON_BUGGY))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.BUGGY_STORAGE_BOX)
                .define('I', GalacticraftTags.Items.PLATES_IRON)
                .define('S', GalacticraftTags.Items.PLATES_STEEL)
                .define('C', Tags.BlockItems.CHESTS.item())
                .pattern("SSS")
                .pattern("ICI")
                .pattern("SSS")
                .unlockedBy("has_moon_buggy", hasUnlockedSchematic(BuiltinSchematicVariants.MOON_BUGGY))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.CANVAS)
                .define('S', Items.STICK)
                .define('T', Items.STRING)
                .pattern(" TS")
                .pattern("TTT")
                .pattern("ST ")
                .unlockedBy(getHasName(Items.STRING), has(Items.STRING))
                .unlockedBy(getHasName(Items.STICK), has(Items.STICK))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.DECORATIONS, GalacticraftItems.COMPACT_NASA_WORKBENCH)
                .define('#', GalacticraftItems.NASA_WORKBENCH)
                .pattern("#")
                .unlockedBy(getHasName(GalacticraftItems.NASA_WORKBENCH), has(GalacticraftItems.NASA_WORKBENCH))
                .save(this.output);

        toolSet(Items.STICK,
                GalacticraftItems.COMPRESSED_STEEL,
                GalacticraftTags.Items.PLATES_STEEL,
                GalacticraftItems.STEEL_SWORD,
                GalacticraftItems.STEEL_SPEAR,
                GalacticraftItems.STEEL_SHOVEL,
                GalacticraftItems.STEEL_PICKAXE,
                GalacticraftItems.STEEL_AXE,
                GalacticraftItems.STEEL_HOE
        );
        armorSet(GalacticraftItems.COMPRESSED_STEEL,
                GalacticraftTags.Items.PLATES_STEEL,
                GalacticraftItems.STEEL_HELMET,
                GalacticraftItems.STEEL_CHESTPLATE,
                GalacticraftItems.STEEL_LEGGINGS,
                GalacticraftItems.STEEL_BOOTS
        );
        nineBlockStorageRecipes(
                RecipeCategory.MISC,
                GalacticraftItems.STEEL_NUGGET,
                RecipeCategory.MISC,
                GalacticraftItems.STEEL_INGOT,
                getItemId(GalacticraftItems.STEEL_NUGGET) + "_from_steel_ingot",
                null,
                getItemId(GalacticraftItems.STEEL_INGOT) + "_from_steel_nugget",
                null
        );

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.DESH_STICK)
                .define('#', GalacticraftItems.DESH_INGOT)
                .pattern("#")
                .pattern("#")
                .unlockedBy(getHasName(GalacticraftItems.DESH_INGOT), has(GalacticraftItems.DESH_INGOT))
                .save(this.output);
        toolSet(GalacticraftItems.DESH_STICK,
                GalacticraftItems.DESH_INGOT,
                GalacticraftTags.Items.INGOTS_DESH,
                GalacticraftItems.DESH_SWORD,
                GalacticraftItems.DESH_SPEAR,
                GalacticraftItems.DESH_SHOVEL,
                GalacticraftItems.DESH_PICKAXE,
                GalacticraftItems.DESH_AXE,
                GalacticraftItems.DESH_HOE
        );
        armorSet(GalacticraftItems.DESH_INGOT,
                GalacticraftTags.Items.INGOTS_DESH,
                GalacticraftItems.DESH_HELMET,
                GalacticraftItems.DESH_CHESTPLATE,
                GalacticraftItems.DESH_LEGGINGS,
                GalacticraftItems.DESH_BOOTS
        );
        nineBlockStorageRecipes(
                RecipeCategory.MISC,
                GalacticraftItems.DESH_NUGGET,
                RecipeCategory.MISC,
                GalacticraftItems.DESH_INGOT,
                getItemId(GalacticraftItems.DESH_NUGGET) + "_from_desh_ingot",
                null,
                getItemId(GalacticraftItems.DESH_INGOT) + "_from_desh_nugget",
                null
        );
        toolSet(Items.IRON_INGOT,
                GalacticraftItems.TITANIUM_INGOT,
                GalacticraftTags.Items.INGOTS_TITANIUM,
                GalacticraftItems.TITANIUM_SWORD,
                GalacticraftItems.TITANIUM_SPEAR,
                GalacticraftItems.TITANIUM_SHOVEL,
                GalacticraftItems.TITANIUM_PICKAXE,
                GalacticraftItems.TITANIUM_AXE,
                GalacticraftItems.TITANIUM_HOE
        );
        armorSet(GalacticraftItems.TITANIUM_INGOT,
                GalacticraftTags.Items.INGOTS_TITANIUM,
                GalacticraftItems.TITANIUM_HELMET,
                GalacticraftItems.TITANIUM_CHESTPLATE,
                GalacticraftItems.TITANIUM_LEGGINGS,
                GalacticraftItems.TITANIUM_BOOTS
        );
        nineBlockStorageRecipes(
                RecipeCategory.MISC,
                GalacticraftItems.TITANIUM_NUGGET,
                RecipeCategory.MISC,
                GalacticraftItems.TITANIUM_INGOT,
                getItemId(GalacticraftItems.TITANIUM_NUGGET) + "_from_titanium_ingot",
                null,
                getItemId(GalacticraftItems.TITANIUM_INGOT) + "_from_titanium_nugget",
                null
        );
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.DECORATIONS, GalacticraftItems.MAGNETIC_CRAFTING_TABLE)
                .define('#', Items.CRAFTING_TABLE)
                .define('I', GalacticraftTags.Items.PLATES_IRON)
                .pattern("I")
                .pattern("#")
                .unlockedBy(getHasName(Items.CRAFTING_TABLE), has(Items.CRAFTING_TABLE))
                .unlockedBy(getHasName(GalacticraftItems.COMPRESSED_IRON), has(GalacticraftTags.Items.PLATES_IRON))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.THERMAL_CLOTH)
                .define('W', ItemTags.WOOL)
                .define('R', Items.REDSTONE)
                .pattern(" W ")
                .pattern("WRW")
                .pattern(" W ")
                .unlockedBy("has_wool", has(ItemTags.WOOL))
                .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.THERMAL_PADDING_HELM)
                .define('#', GalacticraftItems.THERMAL_CLOTH)
                .pattern("###")
                .pattern("# #")
                .unlockedBy(getHasName(GalacticraftItems.THERMAL_CLOTH), has(GalacticraftItems.THERMAL_CLOTH))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.THERMAL_PADDING_CHESTPIECE)
                .define('#', GalacticraftItems.THERMAL_CLOTH)
                .pattern("# #")
                .pattern("###")
                .pattern("###")
                .unlockedBy(getHasName(GalacticraftItems.THERMAL_CLOTH), has(GalacticraftItems.THERMAL_CLOTH))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.THERMAL_PADDING_LEGGINGS)
                .define('#', GalacticraftItems.THERMAL_CLOTH)
                .pattern("###")
                .pattern("# #")
                .pattern("# #")
                .unlockedBy(getHasName(GalacticraftItems.THERMAL_CLOTH), has(GalacticraftItems.THERMAL_CLOTH))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.THERMAL_PADDING_BOOTS)
                .define('#', GalacticraftItems.THERMAL_CLOTH)
                .pattern("# #")
                .pattern("# #")
                .unlockedBy(getHasName(GalacticraftItems.THERMAL_CLOTH), has(GalacticraftItems.THERMAL_CLOTH))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.TIN_CANISTER, 2)
                .define('#', GalacticraftTags.Items.INGOTS_TIN)
                .pattern("# #")
                .pattern("# #")
                .pattern("###")
                .unlockedBy(getHasName(GalacticraftItems.TIN_INGOT), has(GalacticraftTags.Items.INGOTS_TIN))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.COPPER_CANISTER, 2)
                .define('#', Tags.Items.INGOTS_COPPER)
                .pattern("# #")
                .pattern("# #")
                .pattern("###")
                .unlockedBy(getHasName(Items.COPPER_INGOT), has(Tags.Items.INGOTS_COPPER))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.STEEL_POLE, 3)
                .define('#', GalacticraftTags.Items.PLATES_STEEL)
                .pattern("#")
                .pattern("#")
                .pattern("#")
                .unlockedBy(getHasName(GalacticraftItems.COMPRESSED_STEEL), has(GalacticraftTags.Items.PLATES_STEEL))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.PARACHUTE.white())
                .define('C', GalacticraftItems.CANVAS)
                .define('S', Items.STRING)
                .pattern("CCC")
                .pattern("S S")
                .pattern(" S ")
                .unlockedBy("discovered_gravity", discoveredGravityTrigger())
                .unlockedBy("has_tier1_rocket", has(GalacticraftItems.TIER_1_ROCKET))
                .save(this.output);
        colorItemWithDye(Items.DYE.asList(), GalacticraftItems.PARACHUTE.map(DeferredItem::asItem).asList(), "dye_parachute", RecipeCategory.TOOLS);
        GalacticraftBlockFamilies.getFamilies().forEach(blockFamily -> generateRecipes(blockFamily, FeatureFlags.DEFAULT_FLAGS));
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.SENSOR_LENS)
                .define('G', Tags.BlockItems.GLASS_PANES.item())
                .define('M', GalacticraftTags.Items.PLATES_METEORIC_IRON)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .pattern("RGR")
                .pattern("GMG")
                .pattern("RGR")
                .unlockedBy(getHasName(GalacticraftItems.COMPRESSED_METEORIC_IRON), has(GalacticraftTags.Items.PLATES_METEORIC_IRON))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.SENSOR_GLASSES)
                .define('D', Tags.Items.GEMS_DIAMOND)
                .define('L', GalacticraftItems.SENSOR_LENS)
                .define('S', Tags.Items.STRINGS)
                .define('M', GalacticraftTags.Items.INGOTS_IRIDIUM)
                .pattern("SDS")
                .pattern("S S")
                .pattern("LML")
                .unlockedBy(getHasName(GalacticraftItems.SENSOR_LENS), has(GalacticraftItems.SENSOR_LENS))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.OXYGEN_MASK)
                .define('G', Tags.BlockItems.GLASS_PANES.item())
                .define('H', Items.IRON_HELMET)
                .pattern("GGG")
                .pattern("GHG")
                .pattern("GGG")
                .unlockedBy(getHasName(Items.GLASS_PANE), has(Tags.BlockItems.GLASS_PANES.item()))
                .unlockedBy(getHasName(Items.IRON_HELMET), has(Items.IRON_HELMET))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.OXYGEN_GEAR)
                .define('F', GalacticraftTags.BlockItems.FLUID_PIPES.item())
                .define('O', GalacticraftItems.OXYGEN_CONCENTRATOR)
                .pattern(" F ")
                .pattern("FOF")
                .pattern("F F")
                .unlockedBy(getHasName(GalacticraftItems.FLUID_PIPE.white()), has(GalacticraftTags.BlockItems.FLUID_PIPES.item()))
                .unlockedBy(getHasName(GalacticraftItems.OXYGEN_CONCENTRATOR), has(GalacticraftItems.OXYGEN_CONCENTRATOR))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.LIGHT_TANK)
                .define('S', Items.WOOL.lime())
                .define('T', GalacticraftItems.TIN_CANISTER)
                .define('C', GalacticraftTags.Items.PLATES_COPPER)
                .pattern("S")
                .pattern("T")
                .pattern("C")
                .unlockedBy(getHasName(GalacticraftItems.TIN_CANISTER), has(GalacticraftItems.TIN_CANISTER))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.MEDIUM_TANK)
                .define('S', Items.WOOL.orange())
                .define('T', GalacticraftItems.TIN_CANISTER)
                .define('C', GalacticraftTags.Items.PLATES_TIN)
                .pattern("SS")
                .pattern("TT")
                .pattern("CC")
                .unlockedBy(getHasName(GalacticraftItems.TIN_CANISTER), has(GalacticraftItems.TIN_CANISTER))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.HEAVY_TANK)
                .define('S', Items.WOOL.red())
                .define('T', GalacticraftItems.TIN_CANISTER)
                .define('C', GalacticraftTags.Items.PLATES_STEEL)
                .pattern("SSS")
                .pattern("TTT")
                .pattern("CCC")
                .unlockedBy(getHasName(GalacticraftItems.TIN_CANISTER), has(GalacticraftItems.TIN_CANISTER))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.FLUID_CANISTER)
                .define('T', GalacticraftTags.Items.PLATES_TIN)
                .define('S', GalacticraftTags.Items.PLATES_STEEL)
                .define('G', Tags.BlockItems.GLASS_BLOCKS.item())
                .define('C', GalacticraftItems.TIN_CANISTER)
                .pattern("TST")
                .pattern("TGT")
                .pattern("TCT")
                .unlockedBy(getHasName(GalacticraftItems.TIN_CANISTER), has(GalacticraftItems.TIN_CANISTER))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.ROCKET_ENGINE)
                .define('V', Items.STONE_BUTTON)
                .define('W', GalacticraftItems.TIN_CANISTER)
                .define('X', GalacticraftTags.Items.PLATES_HEAVY_DUTY)
                .define('Y', Items.FLINT_AND_STEEL)
                .define('Z', GalacticraftItems.OXYGEN_VENT)
                .pattern(" YV")
                .pattern("XWX")
                .pattern("XZX")
                .unlockedBy(getHasName(GalacticraftItems.NASA_WORKBENCH), has(GalacticraftTags.BlockItems.NASA_WORKBENCHES.item()))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.ROCKET_BOOSTER)
                .define('V', GalacticraftItems.OXYGEN_VENT)
                .define('W', new ContainsFluidIngredient(GalacticraftItems.FLUID_CANISTER, GalacticraftFluids.FUEL, 8000).toVanilla())
                .define('X', GalacticraftTags.Items.PLATES_HEAVY_DUTY)
                .define('Y', Items.WOOL.yellow())
                .define('Z', GalacticraftTags.Items.PLATES_METEORIC_IRON)
                .pattern("ZYZ")
                .pattern("ZWZ")
                .pattern("XVX")
                .unlockedBy("has_tier2_rocket", hasUnlockedSchematic(BuiltinSchematicVariants.TIER_2_ROCKET))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.ROCKET_NOSE_CONE)
                .define('X', GalacticraftTags.Items.PLATES_HEAVY_DUTY)
                .define('Y', Items.REDSTONE_TORCH)
                .pattern(" Y ")
                .pattern(" X ")
                .pattern("X X")
                .unlockedBy(getHasName(GalacticraftItems.NASA_WORKBENCH), has(GalacticraftTags.BlockItems.NASA_WORKBENCHES.item()))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.ROCKET_FINS)
                .define('X', GalacticraftTags.Items.PLATES_HEAVY_DUTY)
                .define('Y', GalacticraftTags.Items.PLATES_STEEL)
                .pattern(" Y ")
                .pattern("XYX")
                .pattern("X X")
                .unlockedBy(getHasName(GalacticraftItems.NASA_WORKBENCH), has(GalacticraftTags.BlockItems.NASA_WORKBENCHES.item()))
                .save(this.output);
        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.FOOD, GalacticraftItems.CHEESE_SLICE, 6)
                .requires(GalacticraftItems.CHEESE)
                .unlockedBy(getHasName(GalacticraftItems.CHEESE), has(GalacticraftItems.CHEESE))
                .save(this.output);
        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.FOOD, GalacticraftItems.BURGER_BUN, 2)
                .requires(Items.WHEAT, 2)
                .requires(ItemTags.EGGS)
                .requires(Tags.Items.BUCKETS_MILK)
                .unlockedBy(getHasName(Items.WHEAT), has(Items.WHEAT))
                .save(this.output);
        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.FOOD, GalacticraftItems.RAW_GROUND_BEEF, 2)
                .requires(Items.BEEF)
                .unlockedBy(getHasName(Items.BEEF), has(Items.BEEF))
                .save(this.output);
        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.FOOD, GalacticraftItems.CHEESEBURGER)
                .requires(GalacticraftItems.CHEESE_SLICE)
                .requires(GalacticraftItems.BURGER_BUN)
                .requires(GalacticraftItems.BEEF_PATTY)
                .unlockedBy(getHasName(GalacticraftItems.CHEESE_CHUNK), has(GalacticraftItems.CHEESE_CHUNK))
                .unlockedBy(getHasName(Items.WHEAT), has(Items.WHEAT))
                .unlockedBy(getHasName(Items.BEEF), has(Items.BEEF))
                .save(this.output);
        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, GalacticraftItems.FRAGMENTED_CARBON, 8)
                .requires(Items.COAL)
                .unlockedBy(getHasName(Items.COAL), has(Items.COAL))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.FLUID_MANIPULATOR)
                .define('S', Tags.Items.SLIME_BALLS)
                .define('W', GalacticraftItems.ADVANCED_WAFER)
                .define('X', GalacticraftItems.OXYGEN_FAN)
                .define('M', GalacticraftTags.Items.INGOTS_IRIDIUM)
                .pattern("MXM")
                .pattern("SWS")
                .pattern("MXM")
                .unlockedBy(getHasName(GalacticraftItems.OXYGEN_FAN), has(GalacticraftItems.OXYGEN_FAN)) // change to liquid synthesizer
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.ORION_DRIVE)
                .define('A', Tags.BlockItems.ORES_DIAMOND.item())
                .define('B', Tags.BlockItems.ORES_LAPIS.item())
                .define('C', Tags.BlockItems.ORES_GOLD.item())
                .define('D', Tags.BlockItems.ORES_REDSTONE.item())
                .define('E', Tags.BlockItems.ORES_COAL.item())
                .define('F', GalacticraftTags.BlockItems.ORES_CHEESE.item())
                .define('G', GalacticraftTags.BlockItems.ORES_DESH.item())
                .define('H', GalacticraftTags.BlockItems.ORES_ILMENITE.item())
                .define('O', GalacticraftItems.BEAM_CORE)
                .pattern("ABC")
                .pattern("DEF")
                .pattern("GHO")
                .unlockedBy(getHasName(GalacticraftItems.BEAM_CORE), has(GalacticraftItems.BEAM_CORE))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.BEAM_CORE)
                .define('X', Tags.Items.DUSTS_REDSTONE)
                .define('Y', GalacticraftTags.Items.PLATES_IRON)
                .define('Z', Tags.BlockItems.GLASS_PANES.item())
                .pattern("XYX")
                .pattern("YZY")
                .pattern("XYX")
                .unlockedBy("has_astro_miner", hasUnlockedSchematic(BuiltinSchematicVariants.ASTRO_MINER))
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.ATMOSPHERIC_VALVE)
                .define('X', GalacticraftTags.Items.INGOTS_DESH)
                .define('Y', GalacticraftItems.OXYGEN_VENT)
                .pattern("XYX")
                .pattern(" X ")
                .unlockedBy(getHasName(GalacticraftItems.OXYGEN_VENT), has(GalacticraftItems.OXYGEN_VENT)) //change to liquifier
                .save(this.output);
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, GalacticraftItems.ATOMIC_BATTERY)
                .define('X', GalacticraftTags.Items.INGOTS_LEAD)
                .define('Y', GalacticraftItems.RADIOISOTOPE_CORE)
                .pattern("XXX")
                .pattern("XYX")
                .pattern("XXX")
                .unlockedBy(getHasName(GalacticraftItems.RADIOISOTOPE_CORE), has(GalacticraftItems.RADIOISOTOPE_CORE))
                .save(this.output);
    }

    private void buildCookingRecipes() {
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(GalacticraftItems.STEEL_SWORD,
                                GalacticraftItems.STEEL_SPEAR,
                                GalacticraftItems.STEEL_SHOVEL,
                                GalacticraftItems.STEEL_PICKAXE,
                                GalacticraftItems.STEEL_AXE,
                                GalacticraftItems.STEEL_HOE,
                                GalacticraftItems.STEEL_HELMET,
                                GalacticraftItems.STEEL_CHESTPLATE,
                                GalacticraftItems.STEEL_LEGGINGS,
                                GalacticraftItems.STEEL_BOOTS,
                                GalacticraftItems.STEEL_HORSE_ARMOR,
                                GalacticraftItems.STEEL_NAUTILUS_ARMOR
                        ), RecipeCategory.TOOLS, CookingBookCategory.MISC, GalacticraftItems.STEEL_NUGGET, 0.1F, 200)
                .unlockedBy(getHasName(GalacticraftItems.STEEL_SWORD), has(GalacticraftItems.STEEL_SWORD))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_SHOVEL), has(GalacticraftItems.STEEL_SHOVEL))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_PICKAXE), has(GalacticraftItems.STEEL_PICKAXE))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_AXE), has(GalacticraftItems.STEEL_AXE))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_HOE), has(GalacticraftItems.STEEL_HOE))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_HELMET), has(GalacticraftItems.STEEL_HELMET))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_CHESTPLATE), has(GalacticraftItems.STEEL_CHESTPLATE))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_LEGGINGS), has(GalacticraftItems.STEEL_LEGGINGS))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_BOOTS), has(GalacticraftItems.STEEL_BOOTS))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_HORSE_ARMOR), has(GalacticraftItems.STEEL_HORSE_ARMOR))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_NAUTILUS_ARMOR), has(GalacticraftItems.STEEL_NAUTILUS_ARMOR))
                .group("steel")
                .save(this.output, Constants.key(Registries.RECIPE, getSmeltingRecipeName(GalacticraftItems.STEEL_NUGGET)));
        SimpleCookingRecipeBuilder.blasting(
                        Ingredient.of(GalacticraftItems.STEEL_SWORD,
                                GalacticraftItems.STEEL_SPEAR,
                                GalacticraftItems.STEEL_SHOVEL,
                                GalacticraftItems.STEEL_PICKAXE,
                                GalacticraftItems.STEEL_AXE,
                                GalacticraftItems.STEEL_HOE,
                                GalacticraftItems.STEEL_HELMET,
                                GalacticraftItems.STEEL_CHESTPLATE,
                                GalacticraftItems.STEEL_LEGGINGS,
                                GalacticraftItems.STEEL_BOOTS,
                                GalacticraftItems.STEEL_HORSE_ARMOR,
                                GalacticraftItems.STEEL_NAUTILUS_ARMOR
                        ), RecipeCategory.TOOLS, CookingBookCategory.MISC, GalacticraftItems.STEEL_NUGGET, 0.1F, 100)
                .unlockedBy(getHasName(GalacticraftItems.STEEL_SWORD), has(GalacticraftItems.STEEL_SWORD))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_SHOVEL), has(GalacticraftItems.STEEL_SHOVEL))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_PICKAXE), has(GalacticraftItems.STEEL_PICKAXE))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_AXE), has(GalacticraftItems.STEEL_AXE))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_HOE), has(GalacticraftItems.STEEL_HOE))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_HELMET), has(GalacticraftItems.STEEL_HELMET))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_CHESTPLATE), has(GalacticraftItems.STEEL_CHESTPLATE))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_LEGGINGS), has(GalacticraftItems.STEEL_LEGGINGS))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_BOOTS), has(GalacticraftItems.STEEL_BOOTS))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_HORSE_ARMOR), has(GalacticraftItems.STEEL_HORSE_ARMOR))
                .unlockedBy(getHasName(GalacticraftItems.STEEL_NAUTILUS_ARMOR), has(GalacticraftItems.STEEL_NAUTILUS_ARMOR))
                .group("steel")
                .save(this.output, Constants.key(Registries.RECIPE, getBlastingRecipeName(GalacticraftItems.STEEL_NUGGET)));
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(GalacticraftItems.DESH_SWORD,
                                GalacticraftItems.DESH_SPEAR,
                                GalacticraftItems.DESH_SHOVEL,
                                GalacticraftItems.DESH_PICKAXE,
                                GalacticraftItems.DESH_AXE,
                                GalacticraftItems.DESH_HOE,
                                GalacticraftItems.DESH_HELMET,
                                GalacticraftItems.DESH_CHESTPLATE,
                                GalacticraftItems.DESH_LEGGINGS,
                                GalacticraftItems.DESH_BOOTS
                        ), RecipeCategory.TOOLS, CookingBookCategory.MISC, GalacticraftItems.DESH_NUGGET, 0.1F, 200)
                .unlockedBy(getHasName(GalacticraftItems.DESH_SWORD), has(GalacticraftItems.DESH_SWORD))
                .unlockedBy(getHasName(GalacticraftItems.DESH_SHOVEL), has(GalacticraftItems.DESH_SHOVEL))
                .unlockedBy(getHasName(GalacticraftItems.DESH_PICKAXE), has(GalacticraftItems.DESH_PICKAXE))
                .unlockedBy(getHasName(GalacticraftItems.DESH_AXE), has(GalacticraftItems.DESH_AXE))
                .unlockedBy(getHasName(GalacticraftItems.DESH_HOE), has(GalacticraftItems.DESH_HOE))
                .unlockedBy(getHasName(GalacticraftItems.DESH_HELMET), has(GalacticraftItems.DESH_HELMET))
                .unlockedBy(getHasName(GalacticraftItems.DESH_CHESTPLATE), has(GalacticraftItems.DESH_CHESTPLATE))
                .unlockedBy(getHasName(GalacticraftItems.DESH_LEGGINGS), has(GalacticraftItems.DESH_LEGGINGS))
                .unlockedBy(getHasName(GalacticraftItems.DESH_BOOTS), has(GalacticraftItems.DESH_BOOTS))
                .group("desh")
                .save(this.output, Constants.key(Registries.RECIPE, getSmeltingRecipeName(GalacticraftItems.DESH_NUGGET)));
        SimpleCookingRecipeBuilder.blasting(
                        Ingredient.of(GalacticraftItems.DESH_SWORD,
                                GalacticraftItems.DESH_SPEAR,
                                GalacticraftItems.DESH_SHOVEL,
                                GalacticraftItems.DESH_PICKAXE,
                                GalacticraftItems.DESH_AXE,
                                GalacticraftItems.DESH_HOE,
                                GalacticraftItems.DESH_HELMET,
                                GalacticraftItems.DESH_CHESTPLATE,
                                GalacticraftItems.DESH_LEGGINGS,
                                GalacticraftItems.DESH_BOOTS
                        ), RecipeCategory.TOOLS, CookingBookCategory.MISC, GalacticraftItems.DESH_NUGGET, 0.1F, 100)
                .unlockedBy(getHasName(GalacticraftItems.DESH_SWORD), has(GalacticraftItems.DESH_SWORD))
                .unlockedBy(getHasName(GalacticraftItems.DESH_SHOVEL), has(GalacticraftItems.DESH_SHOVEL))
                .unlockedBy(getHasName(GalacticraftItems.DESH_PICKAXE), has(GalacticraftItems.DESH_PICKAXE))
                .unlockedBy(getHasName(GalacticraftItems.DESH_AXE), has(GalacticraftItems.DESH_AXE))
                .unlockedBy(getHasName(GalacticraftItems.DESH_HOE), has(GalacticraftItems.DESH_HOE))
                .unlockedBy(getHasName(GalacticraftItems.DESH_HELMET), has(GalacticraftItems.DESH_HELMET))
                .unlockedBy(getHasName(GalacticraftItems.DESH_CHESTPLATE), has(GalacticraftItems.DESH_CHESTPLATE))
                .unlockedBy(getHasName(GalacticraftItems.DESH_LEGGINGS), has(GalacticraftItems.DESH_LEGGINGS))
                .unlockedBy(getHasName(GalacticraftItems.DESH_BOOTS), has(GalacticraftItems.DESH_BOOTS))
                .group("desh")
                .save(this.output, Constants.key(Registries.RECIPE, getBlastingRecipeName(GalacticraftItems.DESH_NUGGET)));
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(GalacticraftItems.TITANIUM_SWORD,
                                GalacticraftItems.TITANIUM_SPEAR,
                                GalacticraftItems.TITANIUM_SHOVEL,
                                GalacticraftItems.TITANIUM_PICKAXE,
                                GalacticraftItems.TITANIUM_AXE,
                                GalacticraftItems.TITANIUM_HOE,
                                GalacticraftItems.TITANIUM_HELMET,
                                GalacticraftItems.TITANIUM_CHESTPLATE,
                                GalacticraftItems.TITANIUM_LEGGINGS,
                                GalacticraftItems.TITANIUM_BOOTS
                        ), RecipeCategory.TOOLS, CookingBookCategory.MISC, GalacticraftItems.TITANIUM_NUGGET, 0.1F, 200)
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_SWORD), has(GalacticraftItems.TITANIUM_SWORD))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_SHOVEL), has(GalacticraftItems.TITANIUM_SHOVEL))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_PICKAXE), has(GalacticraftItems.TITANIUM_PICKAXE))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_AXE), has(GalacticraftItems.TITANIUM_AXE))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_HOE), has(GalacticraftItems.TITANIUM_HOE))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_HELMET), has(GalacticraftItems.TITANIUM_HELMET))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_CHESTPLATE), has(GalacticraftItems.TITANIUM_CHESTPLATE))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_LEGGINGS), has(GalacticraftItems.TITANIUM_LEGGINGS))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_BOOTS), has(GalacticraftItems.TITANIUM_BOOTS))
                .group("steel")
                .save(this.output, Constants.key(Registries.RECIPE, getSmeltingRecipeName(GalacticraftItems.TITANIUM_NUGGET)));
        SimpleCookingRecipeBuilder.blasting(
                        Ingredient.of(GalacticraftItems.TITANIUM_SWORD,
                                GalacticraftItems.TITANIUM_SPEAR,
                                GalacticraftItems.TITANIUM_SHOVEL,
                                GalacticraftItems.TITANIUM_PICKAXE,
                                GalacticraftItems.TITANIUM_AXE,
                                GalacticraftItems.TITANIUM_HOE,
                                GalacticraftItems.TITANIUM_HELMET,
                                GalacticraftItems.TITANIUM_CHESTPLATE,
                                GalacticraftItems.TITANIUM_LEGGINGS,
                                GalacticraftItems.TITANIUM_BOOTS
                        ), RecipeCategory.TOOLS, CookingBookCategory.MISC, GalacticraftItems.TITANIUM_NUGGET, 0.1F, 100)
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_SWORD), has(GalacticraftItems.TITANIUM_SWORD))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_SHOVEL), has(GalacticraftItems.TITANIUM_SHOVEL))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_PICKAXE), has(GalacticraftItems.TITANIUM_PICKAXE))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_AXE), has(GalacticraftItems.TITANIUM_AXE))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_HOE), has(GalacticraftItems.TITANIUM_HOE))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_HELMET), has(GalacticraftItems.TITANIUM_HELMET))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_CHESTPLATE), has(GalacticraftItems.TITANIUM_CHESTPLATE))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_LEGGINGS), has(GalacticraftItems.TITANIUM_LEGGINGS))
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_BOOTS), has(GalacticraftItems.TITANIUM_BOOTS))
                .group("steel")
                .save(this.output, Constants.key(Registries.RECIPE, getBlastingRecipeName(GalacticraftItems.TITANIUM_NUGGET)));
        oreSmelting(ALUMINUM_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.ALUMINUM_INGOT, 0.1F, 200, "aluminum_ingot");
        oreBlasting(ALUMINUM_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.ALUMINUM_INGOT, 0.1F, 100, "aluminum_ingot");
        oreSmelting(DESH_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.DESH_INGOT, 0.1F, 200, "desh_ingot");
        oreBlasting(DESH_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.DESH_INGOT, 0.1F, 100, "desh_ingot");
        oreSmelting(IRON_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, Items.IRON_INGOT, 0.5F, 200, "iron_ingot");
        oreBlasting(IRON_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, Items.IRON_INGOT, 0.5F, 100, "iron_ingot");
        oreSmelting(LEAD_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.LEAD_INGOT, 0.2F, 200, "lead_ingot");
        oreBlasting(LEAD_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.LEAD_INGOT, 0.2F, 100, "lead_ingot");
        oreSmelting(METEORIC_IRON_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.METEORIC_IRON_INGOT, 0.2F, 200, "meteoric_iron_ingot");
        oreBlasting(METEORIC_IRON_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.METEORIC_IRON_INGOT, 0.2F, 100, "meteoric_iron_ingot");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(GalacticraftItems.RAW_STEEL), RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.STEEL_INGOT, 0.1F, 200)
                .unlockedBy(getHasName(GalacticraftItems.RAW_STEEL), has(GalacticraftItems.RAW_STEEL))
                .save(this.output, Constants.key(Registries.RECIPE, getSmeltingRecipeName(GalacticraftItems.STEEL_INGOT)));
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(GalacticraftItems.RAW_STEEL), RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.STEEL_INGOT, 0.1F, 100)
                .unlockedBy(getHasName(GalacticraftItems.RAW_STEEL), has(GalacticraftItems.RAW_STEEL))
                .save(this.output, Constants.key(Registries.RECIPE, getBlastingRecipeName(GalacticraftItems.STEEL_INGOT)));
        oreSmelting(SILICON_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.RAW_SILICON, 0.1F, 200, "raw_silicon");
        oreBlasting(SILICON_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.RAW_SILICON, 0.1F, 100, "raw_silicon");
        oreSmelting(TIN_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.TIN_INGOT, 0.1F, 200, "tin_ingot");
        oreBlasting(TIN_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.TIN_INGOT, 0.1F, 100, "tin_ingot");
        oreSmelting(TITANIUM_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.TITANIUM_INGOT, 0.5F, 200, "titanium_ingot");
        oreBlasting(TITANIUM_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.TITANIUM_INGOT, 0.5F, 100, "titanium_ingot");
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(GalacticraftItems.MOON_SAPPHIRE_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.SAPPHIRE, 0.1F, 200)
                .unlockedBy(getHasName(GalacticraftItems.MOON_SAPPHIRE_ORE), has(GalacticraftItems.MOON_SAPPHIRE_ORE))
                .save(this.output, Constants.key(Registries.RECIPE, getSmeltingRecipeName(GalacticraftItems.SAPPHIRE)));
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(GalacticraftItems.MOON_SAPPHIRE_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, GalacticraftItems.SAPPHIRE, 0.1F, 100)
                .unlockedBy(getHasName(GalacticraftItems.MOON_SAPPHIRE_ORE), has(GalacticraftItems.MOON_SAPPHIRE_ORE))
                .save(this.output, Constants.key(Registries.RECIPE, getBlastingRecipeName(GalacticraftItems.SAPPHIRE)));
        oreSmelting(COPPER_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, Items.COPPER_INGOT, 0.2F, 200, "copper_ingot");
        oreBlasting(COPPER_SMELTABLE, RecipeCategory.MISC, CookingBookCategory.MISC, Items.COPPER_INGOT, 0.2F, 100, "copper_ingot");
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(GalacticraftItems.VENUS_QUARTZ_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, Items.QUARTZ, 0.2F, 200)
                .unlockedBy(getHasName(GalacticraftItems.VENUS_QUARTZ_ORE), has(GalacticraftItems.VENUS_QUARTZ_ORE))
                .save(this.output, Constants.key(Registries.RECIPE, getSmeltingRecipeName(Items.QUARTZ)));
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(GalacticraftItems.VENUS_QUARTZ_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, Items.QUARTZ, 0.2F, 100)
                .unlockedBy(getHasName(GalacticraftItems.VENUS_QUARTZ_ORE), has(GalacticraftItems.VENUS_QUARTZ_ORE))
                .save(this.output, Constants.key(Registries.RECIPE, getBlastingRecipeName(Items.QUARTZ)));

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(GalacticraftItems.RAW_GROUND_BEEF), RecipeCategory.FOOD, CookingBookCategory.FOOD, GalacticraftItems.BEEF_PATTY, 0.1F, 200)
                .unlockedBy(getHasName(GalacticraftItems.RAW_GROUND_BEEF), has(GalacticraftItems.RAW_GROUND_BEEF))
                .save(this.output, Constants.key(Registries.RECIPE, getSmeltingRecipeName(GalacticraftItems.BEEF_PATTY)));
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(GalacticraftItems.RAW_GROUND_BEEF), RecipeCategory.FOOD, GalacticraftItems.BEEF_PATTY, 0.1F, 100)
                .unlockedBy(getHasName(GalacticraftItems.RAW_GROUND_BEEF), has(GalacticraftItems.RAW_GROUND_BEEF))
                .save(this.output, Constants.key(Registries.RECIPE, getItemName(GalacticraftItems.BEEF_PATTY) + "_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(GalacticraftItems.RAW_GROUND_BEEF), RecipeCategory.FOOD, GalacticraftItems.BEEF_PATTY, 0.1F, 100)
                .unlockedBy(getHasName(GalacticraftItems.RAW_GROUND_BEEF), has(GalacticraftItems.RAW_GROUND_BEEF))
                .save(this.output, Constants.key(Registries.RECIPE, getItemName(GalacticraftItems.BEEF_PATTY) + "_from_campfire"));
    }

    private void buildFabricatorRecipes() {
        FabricatingRecipeBuilder.classic(GalacticraftItems.BASIC_WAFER, 3, Ingredient.of(Items.REDSTONE_TORCH), FabricatingBookCategory.BASIC)
                .unlockedBy(getHasName(GalacticraftItems.RAW_SILICON), has(GalacticraftTags.Items.RAW_MATERIALS_SILICON))
                .save(this.output);
        FabricatingRecipeBuilder.classic(GalacticraftItems.ADVANCED_WAFER, 1, Ingredient.of(Items.REPEATER), FabricatingBookCategory.ADVANCED)
                .unlockedBy(getHasName(GalacticraftItems.RAW_SILICON), has(GalacticraftTags.Items.RAW_MATERIALS_SILICON))
                .save(this.output);
        FabricatingRecipeBuilder.classic(GalacticraftItems.SOLAR_WAFER, 9, Ingredient.of(Items.LAPIS_LAZULI), FabricatingBookCategory.BASIC)
                .unlockedBy(getHasName(GalacticraftItems.RAW_SILICON), has(GalacticraftTags.Items.RAW_MATERIALS_SILICON))
                .save(this.output);
        FabricatingRecipeBuilder.classic(GalacticraftItems.SOLAR_ARRAY_WAFER, 4, Ingredient.of(GalacticraftItems.SOLAR_DUST), FabricatingBookCategory.SOLAR)
                .unlockedBy(getHasName(GalacticraftItems.SOLAR_DUST), has(GalacticraftItems.SOLAR_DUST))
                .save(this.output);
    }

    private void buildCompressorRecipes() {
        compressing(GalacticraftItems.COMPRESSED_ALUMINUM, 0.1F, builder -> builder
                .define('#', GalacticraftTags.Items.INGOTS_ALUMINUM)
                .pattern("##")
                .unlockedBy(getHasName(GalacticraftItems.ALUMINUM_INGOT), has(GalacticraftTags.Items.INGOTS_ALUMINUM))
        );
//        compressing(GalacticraftItems.COMPRESSED_BRONZE, 0.1F, builder -> builder
//                .define('#', GalacticraftTags.Items.INGOTS_BRONZE)
//                .pattern("##")
//                .unlockedBy("has_bronze_ingot", has(GalacticraftTags.Items.INGOTS_BRONZE))
//        );
        compressing(GalacticraftItems.COMPRESSED_BRONZE, 2, 0.1F, builder -> builder
                        .define('#', GalacticraftTags.Items.PLATES_COPPER)
                        .define('X', GalacticraftTags.Items.PLATES_TIN)
                        .pattern("#X")
                        .unlockedBy(getHasName(GalacticraftItems.COMPRESSED_COPPER), has(GalacticraftTags.Items.PLATES_COPPER))
                        .unlockedBy(getHasName(GalacticraftItems.COMPRESSED_TIN), has(GalacticraftTags.Items.PLATES_TIN)),
                "_from_alloying"
        );
        compressing(GalacticraftItems.COMPRESSED_COPPER, 0.1F, builder -> builder
                .define('#', Tags.Items.INGOTS_COPPER)
                .pattern("##")
                .unlockedBy(getHasName(Items.COPPER_INGOT), has(Tags.Items.INGOTS_COPPER))
        );
        compressing(GalacticraftItems.COMPRESSED_DESH, 0.1F, builder -> builder
                .define('#', GalacticraftTags.Items.INGOTS_DESH)
                .pattern("##")
                .unlockedBy(getHasName(GalacticraftItems.DESH_INGOT), has(GalacticraftTags.Items.INGOTS_DESH))
        );
        compressing(GalacticraftItems.COMPRESSED_IRON, 0.2F, builder -> builder
                .define('#', Tags.Items.INGOTS_IRON)
                .pattern("##")
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Tags.Items.INGOTS_IRON))
        );
        compressing(GalacticraftItems.COMPRESSED_METEORIC_IRON, 0.3F, builder -> builder
                .define('#', GalacticraftTags.Items.RAW_MATERIALS_IRIDIUM)
                .pattern("##")
                .unlockedBy(getHasName(GalacticraftItems.RAW_METEORIC_IRON), has(GalacticraftTags.Items.RAW_MATERIALS_IRIDIUM))
        );
        compressing(GalacticraftItems.COMPRESSED_TIN, 0.1F, builder -> builder
                .define('#', GalacticraftTags.Items.INGOTS_TIN)
                .pattern("##")
                .unlockedBy(getHasName(GalacticraftItems.TIN_INGOT), has(GalacticraftTags.Items.INGOTS_TIN))
        );
        compressing(GalacticraftItems.COMPRESSED_TITANIUM, 0.3F, builder -> builder
                .define('#', GalacticraftTags.Items.INGOTS_TITANIUM)
                .pattern("##")
                .unlockedBy(getHasName(GalacticraftItems.TITANIUM_INGOT), has(GalacticraftTags.Items.INGOTS_TITANIUM))
        );
        compressing(GalacticraftItems.COMPRESSED_STEEL, 0.1F, builder -> builder
                .define('#', GalacticraftTags.Items.INGOTS_STEEL)
                .pattern("##")
                .unlockedBy(getHasName(GalacticraftItems.STEEL_INGOT), has(GalacticraftTags.Items.INGOTS_STEEL))
        );
        compressing(GalacticraftItems.COMPRESSED_STEEL, 0.1F, builder -> builder
                        .define('#', GalacticraftTags.Items.PLATES_IRON)
                        .define('X', Items.COAL)
                        .pattern("#X")
                        .unlockedBy(getHasName(GalacticraftItems.COMPRESSED_IRON), has(GalacticraftTags.Items.PLATES_IRON))
                        .unlockedBy(getHasName(Items.COAL), has(Items.COAL)),
                "_from_alloying"
        );
        compressing(GalacticraftItems.HEAVY_DUTY_PLATE, 2, 0.3F, builder -> builder
                .define('A', GalacticraftTags.Items.PLATES_ALUMINUM)
                .define('B', GalacticraftTags.Items.PLATES_BRONZE)
                .define('S', GalacticraftTags.Items.PLATES_STEEL)
                .pattern("SAB")
                .pattern("SAB")
                .unlockedBy(getHasName(GalacticraftItems.COMPRESSED_ALUMINUM), has(GalacticraftTags.Items.PLATES_ALUMINUM))
                .unlockedBy(getHasName(GalacticraftItems.COMPRESSED_BRONZE), has(GalacticraftTags.Items.PLATES_BRONZE))
                .unlockedBy(getHasName(GalacticraftItems.COMPRESSED_STEEL), has(GalacticraftTags.Items.PLATES_STEEL))
        );
        compressing(GalacticraftItems.HEAVY_DUTY_PLATE_TIER_2, 1, 0.3F, builder -> builder
                .define('#', GalacticraftTags.Items.PLATES_HEAVY_DUTY)
                .define('M', GalacticraftTags.Items.PLATES_METEORIC_IRON)
                .pattern("#M")
                .unlockedBy(getHasName(GalacticraftItems.HEAVY_DUTY_PLATE), has(GalacticraftTags.Items.PLATES_HEAVY_DUTY))
                .unlockedBy(getHasName(GalacticraftItems.COMPRESSED_METEORIC_IRON), has(GalacticraftTags.Items.PLATES_METEORIC_IRON))
        );
        compressing(GalacticraftItems.HEAVY_DUTY_PLATE_TIER_3, 1, 0.3F, builder -> builder
                .define('#', GalacticraftTags.Items.PLATES_HEAVY_DUTY)
                .define('D', GalacticraftTags.Items.PLATES_DESH)
                .pattern("#D")
                .unlockedBy(getHasName(GalacticraftItems.HEAVY_DUTY_PLATE_TIER_2), has(GalacticraftTags.Items.PLATES_HEAVY_DUTY_2))
                .unlockedBy(getHasName(GalacticraftItems.COMPRESSED_DESH), has(GalacticraftTags.Items.PLATES_DESH))
        );
    }

    private void buildHeatingOnlyRecipes() {
        heating(
                Items.RAW_IRON_BLOCK,
                RecipeCategory.BUILDING_BLOCKS,
                CookingBookCategory.BLOCKS,
                Items.IRON_BLOCK,
                200,
                null
        );
        heating(
                Items.RAW_COPPER_BLOCK,
                RecipeCategory.BUILDING_BLOCKS,
                CookingBookCategory.BLOCKS,
                Items.COPPER_BLOCK.weathering().unaffected(),
                200,
                null
        );
        heating(
                Items.RAW_GOLD_BLOCK,
                RecipeCategory.BUILDING_BLOCKS,
                CookingBookCategory.BLOCKS,
                Items.GOLD_BLOCK,
                200,
                null
        );

        heating(
                GalacticraftItems.RAW_ALUMINUM_BLOCK,
                RecipeCategory.BUILDING_BLOCKS,
                CookingBookCategory.BLOCKS,
                GalacticraftItems.ALUMINUM_BLOCK,
                200,
                null
        );
        heating(
                GalacticraftItems.RAW_TIN_BLOCK,
                RecipeCategory.BUILDING_BLOCKS,
                CookingBookCategory.BLOCKS,
                GalacticraftItems.TIN_BLOCK,
                200,
                null
        );
    }

    protected void foodCanister(ItemLike cannedFood, ItemLike ingredient) {
        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.FOOD, cannedFood)
                .requires(ingredient)
                .requires(ingredient)
                .requires(GalacticraftItems.TIN_CANISTER)
                .unlockedBy(getHasName(GalacticraftItems.TIN_CANISTER), has(GalacticraftItems.TIN_CANISTER))
                .save(this.output);
    }

    protected void compressing(ItemLike result, int count, float experience, UnaryOperator<CompressingRecipeBuilder> commonRecipeBuilder) {
        compressing(result, count, experience, commonRecipeBuilder, "");
    }

    protected void compressing(ItemLike result, float experience, UnaryOperator<CompressingRecipeBuilder> commonRecipeBuilder) {
        compressing(result, 1, experience, commonRecipeBuilder, "");
    }

    protected void compressing(ItemLike result, float experience, UnaryOperator<CompressingRecipeBuilder> commonRecipeBuilder, String suffix) {
        compressing(result, 1, experience, commonRecipeBuilder, suffix);
    }

    protected void compressing(ItemLike result, int count, float experience, UnaryOperator<CompressingRecipeBuilder> commonRecipeBuilder, String suffix) {
        commonRecipeBuilder
                .apply(CompressingRecipeBuilder.classic(this.items, RecipeCategory.MISC, result, count, 200, experience))
                .save(this.output, Constants.key(Registries.RECIPE, getItemName(result) + suffix));
        commonRecipeBuilder
                .apply(CompressingRecipeBuilder.electric(this.items, RecipeCategory.MISC, result, count, 100))
                .save(this.output, Constants.key(Registries.RECIPE, "electric_compressing_" + getItemName(result) + suffix));
    }

    @Override
    protected <T extends AbstractCookingRecipe> void oreCooking(AbstractCookingRecipe.@NonNull Factory<T> recipeFactory, List<ItemLike> smeltables, @NonNull RecipeCategory craftingCategory, @NonNull CookingBookCategory cookingCategory, @NonNull ItemLike result, float experience, int cookingTime, @NonNull String group, @NonNull String fromDesc) {
        for(ItemLike itemlike : smeltables) {
            SimpleCookingRecipeBuilder.generic(Ingredient.of(itemlike), craftingCategory, cookingCategory, result, experience, cookingTime, recipeFactory).group(group).unlockedBy(getHasName(itemlike), this.has(itemlike)).save(this.output, Constants.key(Registries.RECIPE, getItemName(result) + fromDesc + "_" + getItemName(itemlike)));
        }
    }

    protected void heating(ItemLike input, RecipeCategory recipeCategory, CookingBookCategory cookingBookCategory, ItemLike result, int heatingTime, @Nullable String group) {
        UnaryOperator<ElectricCookingRecipeBuilder> toHeat = builder -> builder
                .group(group)
                .unlockedBy(getHasName(input), has(input));
        toHeat.apply(
                ElectricCookingRecipeBuilder.heating(
                        Ingredient.of(input),
                        recipeCategory,
                        cookingBookCategory,
                        result,
                        heatingTime
                )
        ).save(this.output, getHeatingRecipeName(result, input));
        toHeat.apply(
                ElectricCookingRecipeBuilder.arcHeating(
                        Ingredient.of(input),
                        recipeCategory,
                        cookingBookCategory,
                        result,
                        heatingTime
                )
        ).save(this.output, getArcHeatingRecipeName(result, input));
    }

    protected void heating(Ingredient input, RecipeCategory recipeCategory, CookingBookCategory cookingBookCategory, ItemLike result, int heatingTime, @Nullable String group) {
        input.getValues().forEach(itemHolder -> heating(itemHolder.value(), recipeCategory, cookingBookCategory, result, heatingTime, group));
    }

    protected void heating(TagKey<Item> input, RecipeCategory recipeCategory, CookingBookCategory cookingBookCategory, ItemLike result, int heatingTime, @Nullable String group) {
        heating(Ingredient.of(this.items.getOrThrow(input)), recipeCategory, cookingBookCategory, result, heatingTime, group);
    }

    protected void heating(List<ItemLike> input, RecipeCategory recipeCategory, CookingBookCategory cookingBookCategory, ItemLike result, int heatingTime, @Nullable String group) {
        input.forEach(itemHolder -> heating(itemHolder, recipeCategory, cookingBookCategory, result, heatingTime, group));
    }

    public void toolSet(ItemLike rodItem, ItemLike baseItem, TagKey<Item> ingredient, ItemLike sword, ItemLike spear, ItemLike shovel, ItemLike pickaxe, ItemLike axe, ItemLike hoe) {
        shaped(RecipeCategory.COMBAT, sword)
                .define('S', rodItem)
                .define('I', ingredient)
                .pattern("I")
                .pattern("I")
                .pattern("S")
                .unlockedBy(getHasName(baseItem), has(ingredient))
                .save(this.output);
        shaped(RecipeCategory.COMBAT, spear)
                .define('S', rodItem)
                .define('I', ingredient)
                .pattern("  I")
                .pattern(" I ")
                .pattern("S  ")
                .unlockedBy(getHasName(baseItem), has(ingredient))
                .save(this.output);
        shaped(RecipeCategory.TOOLS, shovel)
                .define('S', rodItem)
                .define('I', ingredient)
                .pattern("I")
                .pattern("S")
                .pattern("S")
                .unlockedBy(getHasName(baseItem), has(ingredient))
                .save(this.output);
        shaped(RecipeCategory.TOOLS, pickaxe)
                .define('S', rodItem)
                .define('I', ingredient)
                .pattern("III")
                .pattern(" S ")
                .pattern(" S ")
                .unlockedBy(getHasName(baseItem), has(ingredient))
                .save(this.output);
        shaped(RecipeCategory.TOOLS, axe)
                .define('S', rodItem)
                .define('I', ingredient)
                .pattern("II")
                .pattern("IS")
                .pattern(" S")
                .unlockedBy(getHasName(baseItem), has(ingredient))
                .save(this.output);
        shaped(RecipeCategory.TOOLS, hoe)
                .define('S', rodItem)
                .define('I', ingredient)
                .pattern("II")
                .pattern(" S")
                .pattern(" S")
                .unlockedBy(getHasName(baseItem), has(ingredient))
                .save(this.output);
    }

    public void armorSet(ItemLike baseItem, TagKey<Item> ingredient, ItemLike helmet, ItemLike chestplate, ItemLike leggings, ItemLike boots) {
        shaped(RecipeCategory.COMBAT, helmet)
                .define('I', ingredient)
                .pattern("III")
                .pattern("I I")
                .unlockedBy(getHasName(baseItem), has(ingredient))
                .save(this.output);
        shaped(RecipeCategory.COMBAT, chestplate)
                .define('I', ingredient)
                .pattern("I I")
                .pattern("III")
                .pattern("III")
                .unlockedBy(getHasName(baseItem), has(ingredient))
                .save(this.output);
        shaped(RecipeCategory.TOOLS, leggings)
                .define('I', ingredient)
                .pattern("III")
                .pattern("I I")
                .pattern("I I")
                .unlockedBy(getHasName(baseItem), has(ingredient))
                .save(this.output);
        shaped(RecipeCategory.TOOLS, boots)
                .define('I', ingredient)
                .pattern("I I")
                .pattern("I I")
                .unlockedBy(getHasName(baseItem), has(ingredient))
                .save(this.output);
    }

    private static String conversionName(ItemLike result, String conversionName, ItemLike ingredient) {
        return getItemName(result) + "_from_" + conversionName + "_" + getItemName(ingredient);
    }

    private static ResourceKey<Recipe<?>> getHeatingRecipeName(ItemLike result, ItemLike ingredient) {
        return Constants.key(Registries.RECIPE, conversionName(result, "heating", ingredient));
    }

    private static ResourceKey<Recipe<?>> getArcHeatingRecipeName(ItemLike result, ItemLike ingredient) {
        return Constants.key(Registries.RECIPE, conversionName(result, "arc_heating", ingredient));
    }

    private Criterion<?> discoveredGravityTrigger() {
        return DistanceTrigger.TriggerInstance.fallFromHeight(
                EntityPredicate.Builder.entity().player(PlayerPredicate.Builder.player().setGameType(GameTypePredicate.SURVIVAL_LIKE).build()),
                DistancePredicate.horizontal(MinMaxBounds.Doubles.atLeast(10.0D)),
                LocationPredicate.Builder.inDimension(Level.OVERWORLD)
        );
    }

    private Criterion<?> hasUnlockedSchematic(@NonNull ResourceKey<SchematicVariant> schematicVariant) {
        return SchematicUnlockedTrigger.TriggerInstance.playerUnlockedSchematic(schematicVariant);
    }

    @Override
    protected void nineBlockStorageRecipes(@NonNull RecipeCategory unpackedFormCategory, @NonNull ItemLike unpackedForm, @NonNull RecipeCategory packedFormCategory, @NonNull ItemLike packedForm) {
        nineBlockStorageRecipes(unpackedFormCategory, unpackedForm, packedFormCategory, packedForm, getItemName(packedForm), null, getSimpleRecipeName(unpackedForm), null);
    }

    private static String getItemId(ItemLike item) {
        return BuiltInRegistries.ITEM.getKey(item.asItem()).toString();
    }
}
