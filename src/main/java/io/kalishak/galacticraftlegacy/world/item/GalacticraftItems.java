/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.item;

import io.kalishak.galacticraftlegacy.Galacticraft;
import io.kalishak.galacticraftlegacy.component.GalacticraftDataComponents;
import io.kalishak.galacticraftlegacy.component.flag.BuiltinFlagMaterials;
import io.kalishak.galacticraftlegacy.component.flag.FlagData;
import io.kalishak.galacticraftlegacy.component.flag.FlagMaterial;
import io.kalishak.galacticraftlegacy.data.GalacticraftTags;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.references.GalacticraftComponents;
import io.kalishak.galacticraftlegacy.references.GalacticraftItemIds;
import io.kalishak.galacticraftlegacy.registry.BuiltinSchematicVariants;
import io.kalishak.galacticraftlegacy.registry.deferred.DeferredItemRegister;
import io.kalishak.galacticraftlegacy.transfer.capability.energy.InfiniteLimitedEnergyHandler;
import io.kalishak.galacticraftlegacy.transfer.capability.fluid.ConditionalItemAccessFluidHandler;
import io.kalishak.galacticraftlegacy.transfer.capability.fluid.ItemAccessFluidTank;
import io.kalishak.galacticraftlegacy.world.entity.GalacticraftEntityTypes;
import io.kalishak.galacticraftlegacy.world.entity.GearEquipmentSlot;
import io.kalishak.galacticraftlegacy.world.entity.GearEquipmentSlotGroup;
import io.kalishak.galacticraftlegacy.world.entity.ai.attributes.GalacticraftAttributes;
import io.kalishak.galacticraftlegacy.world.item.component.*;
import io.kalishak.galacticraftlegacy.world.item.equipment.GalacticraftArmorMaterials;
import io.kalishak.galacticraftlegacy.world.item.equipment.trim.GalacticraftTrimMaterials;
import io.kalishak.galacticraftlegacy.world.item.gear.FluidTankItem;
import io.kalishak.galacticraftlegacy.world.item.gear.GearItem;
import io.kalishak.galacticraftlegacy.world.item.gear.OxygenTankItem;
import io.kalishak.galacticraftlegacy.world.item.gear.ShieldControllerItem;
import io.kalishak.galacticraftlegacy.world.level.block.GalacticraftBlocks;
import io.kalishak.galacticraftlegacy.world.level.material.fluid.GalacticraftFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.WeatheringCopperCollection;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.transfer.InfiniteResourceHandler;
import net.neoforged.neoforge.transfer.energy.InfiniteEnergyHandler;
import net.neoforged.neoforge.transfer.energy.ItemAccessEnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

import java.util.List;
import java.util.Optional;

public final class GalacticraftItems {
    private static final DeferredItemRegister REGISTRY = new DeferredItemRegister(Galacticraft.MODID);
    public static final DeferredItem<BatteryItem> BATTERY = REGISTRY.registerItem(
            GalacticraftItemIds.BATTERY,
            BatteryItem::new,
            properties -> properties.stacksTo(1)
    );
    public static final DeferredItem<Item> INFINITE_BATTERY = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.INFINITE_BATTERY,
            properties -> properties
                    .stacksTo(1)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
    );
    public static final DeferredItem<Item> FREQUENCY_MODULE = REGISTRY.registerItem(
            GalacticraftItemIds.FREQUENCY_MODULE,
            GearItem::new,
            () -> GearItem.simpleGear(GearEquipmentSlot.FREQUENCY_MODULE)
                    .component(
                            GalacticraftDataComponents.ITEM_DESCRIPTION,
                            new ItemDescription(
                                    GalacticraftComponents.FREQUENCY_MODULE_DESC.asString(),
                                    0,
                                    Optional.of(Style.EMPTY.applyFormat(ChatFormatting.AQUA)),
                                    true
                            )
                    )
    );
    public static final DeferredItem<Item> THERMAL_CLOTH = REGISTRY.registerSimpleItem(GalacticraftItemIds.THERMAL_CLOTH);
    public static final DeferredItem<Item> ISOTHERMAL_FABRIC = REGISTRY.registerSimpleItem(GalacticraftItemIds.ISOTHERMAL_FABRIC);
    public static final DeferredItem<GearItem> THERMAL_PADDING_HELM = REGISTRY.registerItem(
            GalacticraftItemIds.THERMAL_CAP,
            GearItem::new,
            () -> GearItem.thermalPiece(GearEquipmentSlot.THERMAL_HEAD, GearEquipmentAssets.THERMAL, -0.25F)
    );
    public static final DeferredItem<GearItem> THERMAL_PADDING_CHESTPIECE = REGISTRY.registerItem(
            GalacticraftItemIds.THERMAL_SHIRT,
            GearItem::new,
            () -> GearItem.thermalPiece(GearEquipmentSlot.THERMAL_CHEST, GearEquipmentAssets.THERMAL, -0.25F)
    );
    public static final DeferredItem<GearItem> THERMAL_PADDING_LEGGINGS = REGISTRY.registerItem(
            GalacticraftItemIds.THERMAL_LEGGINGS,
            GearItem::new,
            () -> GearItem.thermalPiece(GearEquipmentSlot.THERMAL_LEGS, GearEquipmentAssets.THERMAL, -0.25F)
    );
    public static final DeferredItem<GearItem> THERMAL_PADDING_BOOTS = REGISTRY.registerItem(
            GalacticraftItemIds.THERMAL_SOCKS,
            GearItem::new,
            () -> GearItem.thermalPiece(GearEquipmentSlot.THERMAL_FEET, GearEquipmentAssets.THERMAL, -0.25F)
    );
    public static final DeferredItem<GearItem> ISOTHERMAL_HELM = REGISTRY.registerItem(
            GalacticraftItemIds.ISOTHERMAL_CAP,
            GearItem::new,
            () -> GearItem.thermalPiece(GearEquipmentSlot.THERMAL_HEAD, GearEquipmentAssets.ISOTHERMAL, 0.25F)
    );
    public static final DeferredItem<GearItem> ISOTHERMAL_CHESTPIECE = REGISTRY.registerItem(
            GalacticraftItemIds.ISOTHERMAL_SHIRT,
            GearItem::new,
            () -> GearItem.thermalPiece(GearEquipmentSlot.THERMAL_CHEST, GearEquipmentAssets.ISOTHERMAL, 0.25F)
    );
    public static final DeferredItem<GearItem> ISOTHERMAL_LEGGINGS = REGISTRY.registerItem(
            GalacticraftItemIds.ISOTHERMAL_LEGGINGS,
            GearItem::new,
            () -> GearItem.thermalPiece(GearEquipmentSlot.THERMAL_LEGS, GearEquipmentAssets.ISOTHERMAL, 0.25F)
    );
    public static final DeferredItem<GearItem> ISOTHERMAL_BOOTS = REGISTRY.registerItem(
            GalacticraftItemIds.ISOTHERMAL_SOCKS,
            GearItem::new,
            () -> GearItem.thermalPiece(GearEquipmentSlot.THERMAL_FEET, GearEquipmentAssets.ISOTHERMAL, 0.25F)
    );
    public static final DeferredItem<GearItem> LIGHT_TANK = REGISTRY.registerItem(
            GalacticraftItemIds.LIGHT_OXYGEN_TANK,
            OxygenTankItem::new,
            () -> GearItem.tankProperties(GearEquipmentAssets.LIGHT_TANK)
    );
    public static final DeferredItem<GearItem> MEDIUM_TANK = REGISTRY.registerItem(
            GalacticraftItemIds.MEDIUM_OXYGEN_TANK,
            OxygenTankItem::new,
            () -> GearItem.tankProperties(GearEquipmentAssets.MEDIUM_TANK)
    );
    public static final DeferredItem<GearItem> HEAVY_TANK = REGISTRY.registerItem(
            GalacticraftItemIds.HEAVY_OXYGEN_TANK,
            OxygenTankItem::new,
            () -> GearItem.tankProperties(GearEquipmentAssets.HEAVY_TANK)
    );
    public static final DeferredItem<GearItem> INFINITE_OXYGEN_TANK = REGISTRY.registerItem(
            GalacticraftItemIds.INFINITE_OXYGEN_TANK,
            GearItem::new,
            () -> GearItem.tankProperties(GearEquipmentAssets.HEAVY_TANK)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
    );
    public static final DeferredItem<GearItem> OXYGEN_MASK = REGISTRY.registerItem(
            GalacticraftItemIds.OXYGEN_MASK,
            GearItem::new,
            () -> GearItem.simpleGear(GearEquipmentSlot.MASK)
    );
    public static final DeferredItem<GearItem> OXYGEN_GEAR = REGISTRY.registerItem(
            GalacticraftItemIds.OXYGEN_GEAR,
            GearItem::new,
            () -> GearItem.simpleGear(GearEquipmentSlot.GEAR)
    );
    public static final DeferredItem<Item> WRENCH = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.WRENCH,
            properties -> properties.durability(256)
    );
    public static final ColorCollection<DeferredItem<GearItem>> PARACHUTE = REGISTRY.registerColoredItems(
            GalacticraftItemIds.PARACHUTE,
            GearItem::new,
            GearItem::parachute
    );
    public static final DeferredItem<GearItem> PROTO_SHIELD_CONTROLLER = REGISTRY.registerItem(
            GalacticraftItemIds.PROTO_SHIELD_CONTROLLER,
            ShieldControllerItem::new,
            () -> GearItem.simpleGear(GearEquipmentSlot.SHIELD)
                    .stacksTo(1)
                    .component(
                            GalacticraftDataComponents.GEAR_ATTRIBUTE_MODIFIERS,
                            GearAttributeModifiers.builder()
                                    .add(
                                            GalacticraftAttributes.CORROSION_PROTECTION,
                                            new AttributeModifier(
                                                    Constants.id("corrosion_protection"),
                                                    1.0D,
                                                    AttributeModifier.Operation.ADD_VALUE
                                            ),
                                            GearEquipmentSlotGroup.GEAR
                                    )
                                    .build()
                    )
                    .component(GalacticraftDataComponents.SHIELD_CONTROLLER, new ProtoShieldControllerData(300))
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .component(GalacticraftDataComponents.ITEM_DESCRIPTION, new ItemDescription(Constants.id("shield_controller").toLanguageKey("item", "desc")))
    );
    public static final DeferredItem<GearItem> SHIELD_CONTROLLER = REGISTRY.registerItemWithDescription(
            GalacticraftItemIds.SHIELD_CONTROLLER,
            GearItem::new,
            () -> GearItem.simpleGear(GearEquipmentSlot.SHIELD)
                    .component(
                            GalacticraftDataComponents.GEAR_ATTRIBUTE_MODIFIERS,
                            GearAttributeModifiers.builder()
                                    .add(
                                            GalacticraftAttributes.CORROSION_PROTECTION,
                                            new AttributeModifier(
                                                    Constants.id("corrosion_protection"),
                                                    1.0D,
                                                    AttributeModifier.Operation.ADD_VALUE
                                            ),
                                            GearEquipmentSlotGroup.GEAR
                                    )
                                    .build()
                    )
    );
    public static final DeferredItem<Item> SENSOR_LENS = REGISTRY.registerSimpleItem(GalacticraftItemIds.SENSOR_LENS);
    public static final DeferredItem<Item> SENSOR_GLASSES = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.SENSOR_GLASSES,
            properties -> properties
                    .stacksTo(1)
                    .component(
                            DataComponents.EQUIPPABLE,
                            Equippable.builder(EquipmentSlot.HEAD)
                                    .setAllowedEntities(EntityTypes.PLAYER)
                                    .setAsset(GearEquipmentAssets.SENSOR_GLASSES).build()
                    )
    );
    public static final DeferredItem<StructureFinderItem> DUNGEON_LOCATOR = REGISTRY.registerItem(
            GalacticraftItemIds.DUNGEON_LOCATOR,
            StructureFinderItem::new,
            properties -> properties.stacksTo(1)
    );
    public static final DeferredItem<Item> FRAGMENTED_CARBON = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.FRAGMENTED_CARBON,
            properties -> properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE)
    );
    public static final ColorCollection<DeferredItem<Item>> SLIMELING_BAGS = REGISTRY.registerColoredItems(
            GalacticraftItemIds.SLIMELING_BAGS,
            Item::new,
            dyeColor -> {
                HolderGetter<EntityType<?>> entityGetter = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.ENTITY_TYPE);
                return new Item.Properties()
                        .attributes(ItemAttributeModifiers.builder()
                                .add(
                                        Attributes.FOLLOW_RANGE,
                                        new AttributeModifier(Constants.id("slimeling_follow_range"), 10.0D, AttributeModifier.Operation.ADD_VALUE),
                                        EquipmentSlotGroup.BODY
                                )
                                .build()
                        )
                        .component(
                                DataComponents.EQUIPPABLE,
                                Equippable.builder(EquipmentSlot.BODY)
                                        .setEquipSound(SoundEvents.HARNESS_EQUIP)
                                        .setAsset(GearEquipmentAssets.SLIMELING_BAGS.pick(dyeColor))
                                        .setAllowedEntities(entityGetter.getOrThrow(GalacticraftTags.EntityTypes.CAN_EQUIP_SLIMELING_BAG))
                                        .setDamageOnHurt(false)
                                        .setCanBeSheared(true)
                                        .setShearingSound(SoundEvents.LLAMA_CARPET_UNEQUIP)
                                        .build()
                        )
                        .stacksTo(1);
            }
    );
    public static final DeferredItem<Item> FLUID_MANIPULATOR = REGISTRY.registerSimpleItem(GalacticraftItemIds.FLUID_MANIPULATOR);
    public static final DeferredItem<Item> IRON_SHARD = REGISTRY.registerSimpleItem(GalacticraftItemIds.IRON_SHARD);
    public static final DeferredItem<Item> TITANIUM_SHARD = REGISTRY.registerSimpleItem(GalacticraftItemIds.TITANIUM_SHARD);
    public static final DeferredItem<Item> BEAM_CORE = REGISTRY.registerSimpleItem(GalacticraftItemIds.BEAM_CORE);
    public static final DeferredItem<Item> TITANIUM_DUST = REGISTRY.registerSimpleItem(GalacticraftItemIds.TITANIUM_DUST);
    public static final DeferredItem<Item> ATMOSPHERIC_VALVE = REGISTRY.registerSimpleItem(GalacticraftItemIds.ATMOSPHERIC_VALVE);
    public static final DeferredItem<Item> ALUMINUM_INGOT = REGISTRY.registerSimpleItem(GalacticraftItemIds.ALUMINUM_INGOT);
    public static final DeferredItem<Item> RAW_ALUMINUM = REGISTRY.registerSimpleItem(GalacticraftItemIds.RAW_ALUMINUM);
    public static final DeferredItem<Item> RAW_METEORIC_IRON = REGISTRY.registerSimpleItem(GalacticraftItemIds.RAW_METEORIC_IRON);
    public static final DeferredItem<Item> METEORIC_IRON_INGOT = REGISTRY.registerSimpleItem(GalacticraftItemIds.METEORIC_IRON_INGOT);
    public static final DeferredItem<Item> TIN_INGOT = REGISTRY.registerSimpleItem(GalacticraftItemIds.TIN_INGOT);
    public static final DeferredItem<Item> RAW_TIN = REGISTRY.registerSimpleItem(GalacticraftItemIds.RAW_TIN);
    public static final DeferredItem<Item> RAW_SILICON = REGISTRY.registerSimpleItem(GalacticraftItemIds.RAW_SILICON);
    public static final DeferredItem<Item> SAPPHIRE = REGISTRY.registerSimpleItemWithDescription(GalacticraftItemIds.SAPPHIRE, properties -> properties.rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> BASIC_WAFER = REGISTRY.registerSimpleItem(GalacticraftItemIds.BASIC_WAFER);
    public static final DeferredItem<Item> ADVANCED_WAFER = REGISTRY.registerSimpleItem(GalacticraftItemIds.ADVANCED_WAFER);
    public static final DeferredItem<Item> SOLAR_WAFER = REGISTRY.registerSimpleItem(GalacticraftItemIds.SOLAR_WAFER);
    public static final DeferredItem<Item> SINGLE_SOLAR_MODULE = REGISTRY.registerSimpleItem(GalacticraftItemIds.SINGLE_SOLAR_MODULE);
    public static final DeferredItem<Item> FULL_SOLAR_PANEL = REGISTRY.registerSimpleItem(GalacticraftItemIds.FULL_SOLAR_PANEL);
    public static final DeferredItem<Item> OXYGEN_VENT = REGISTRY.registerSimpleItem(GalacticraftItemIds.OXYGEN_VENT);
    public static final DeferredItem<Item> OXYGEN_FAN = REGISTRY.registerSimpleItem(GalacticraftItemIds.OXYGEN_FAN);
    public static final DeferredItem<Item> OXYGEN_CONCENTRATOR = REGISTRY.registerSimpleItem(GalacticraftItemIds.OXYGEN_CONCENTRATOR);
    public static final DeferredItem<Item> THERMAL_CONTROLLER = REGISTRY.registerSimpleItem(GalacticraftItemIds.THERMAL_CONTROLLER);
    public static final DeferredItem<Item> CANVAS = REGISTRY.registerSimpleItem(GalacticraftItemIds.CANVAS);
    public static final DeferredItem<Item> FLAG = REGISTRY.registerItem(
            GalacticraftItemIds.FLAG,
            FlagItem::new, properties -> properties
                    .stacksTo(1)
                    .delayedComponent(GalacticraftDataComponents.FLAG_DATA.get(), provider -> {
                        Holder<FlagMaterial> flagMaterialHolder = provider.getOrThrow(BuiltinFlagMaterials.GREEN);

                        return FlagData.withMaterial(flagMaterialHolder);
                    })
    );
    public static final DeferredItem<Item> PRE_LAUNCH_CHECKLIST = REGISTRY.registerItem(
            GalacticraftItemIds.PRE_LAUNCH_CHECKLIST,
            PreLaunchChecklistItem::new,
            properties -> properties.stacksTo(1)
    );
    public static final DeferredItem<SchematicItem> SCHEMATIC = REGISTRY.registerItem(
            GalacticraftItemIds.NASA_WORKBENCH_SCHEMATIC,
            SchematicItem::new,
            properties -> properties
                    .stacksTo(1)
                    .delayedHolderComponent(GalacticraftDataComponents.SCHEMATIC.get(), BuiltinSchematicVariants.TIER_2_ROCKET)
    );
    public static final DeferredItem<FluidTankItem> FLUID_CANISTER = REGISTRY.registerItem(
            GalacticraftItemIds.FLUID_CANISTER,
            FluidTankItem::new,
            () -> new Item.Properties()
                    .stacksTo(1)
                    .component(GalacticraftDataComponents.FLUID_TANK, SimpleFluidContent.EMPTY)
                    .craftRemainder(new ItemStackTemplate(GalacticraftItems.FLUID_CANISTER))
    );
    public static final DeferredItem<BucketItem> OIL_BUCKET = REGISTRY.registerItem(
            GalacticraftItemIds.OIL_BUCKET,
            properties -> new BucketItem(GalacticraftFluids.OIL.get(), properties)
    );
    public static final DeferredItem<BucketItem> FUEL_BUCKET = REGISTRY.registerItem(
            GalacticraftItemIds.FUEL_BUCKET,
            properties -> new BucketItem(GalacticraftFluids.FUEL.get(), properties)
    );
    public static final DeferredItem<BucketItem> BACTERIAL_SLUDGE_BUCKET = REGISTRY.registerItem(
            GalacticraftItemIds.BACTERIAL_SLUDGE_BUCKET,
            properties -> new BucketItem(GalacticraftFluids.BACTERIAL_SLUDGE.get(), properties)
    );
    public static final DeferredItem<BucketItem> SULFURIC_ACID_BUCKET = REGISTRY.registerItem(
            GalacticraftItemIds.SULFURIC_ACID_BUCKET,
            properties -> new BucketItem(GalacticraftFluids.SULFURIC_ACID.get(), properties)
    );

    public static final DeferredItem<Item> RAW_STEEL = REGISTRY.registerSimpleItem(GalacticraftItemIds.RAW_STEEL);
    public static final DeferredItem<Item> STEEL_INGOT = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.STEEL_INGOT,
            properties -> properties.trimMaterial(GalacticraftTrimMaterials.STEEL)
    );
    public static final DeferredItem<Item> STEEL_NUGGET = REGISTRY.registerSimpleItem(GalacticraftItemIds.STEEL_NUGGET);
    //STEEL ARMOR & TOOL SET
    public static final DeferredItem<Item> STEEL_HELMET = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.STEEL_HELMET,
            properties -> properties.humanoidArmor(GalacticraftArmorMaterials.STEEL, ArmorType.HELMET)
    );
    public static final DeferredItem<Item> STEEL_CHESTPLATE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.STEEL_CHESTPLATE,
            properties -> properties.humanoidArmor(GalacticraftArmorMaterials.STEEL, ArmorType.CHESTPLATE)
    );
    public static final DeferredItem<Item> STEEL_LEGGINGS = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.STEEL_LEGGINGS,
            properties -> properties.humanoidArmor(GalacticraftArmorMaterials.STEEL, ArmorType.LEGGINGS)
    );
    public static final DeferredItem<Item> STEEL_BOOTS = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.STEEL_BOOTS,
            properties -> properties.humanoidArmor(GalacticraftArmorMaterials.STEEL, ArmorType.BOOTS)
    );
    public static final DeferredItem<Item> STEEL_HORSE_ARMOR = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.STEEL_HORSE_ARMOR,
            properties -> properties.horseArmor(GalacticraftArmorMaterials.STEEL)
    );
    public static final DeferredItem<Item> STEEL_NAUTILUS_ARMOR = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.STEEL_NAUTILUS_ARMOR,
            properties -> properties.nautilusArmor(GalacticraftArmorMaterials.STEEL)
    );
    public static final DeferredItem<Item> STEEL_SWORD = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.STEEL_SWORD,
            properties -> properties.sword(GalacticraftToolMaterials.STEEL, 3.0F, -2.4F)
    );
    public static final DeferredItem<Item> STEEL_SPEAR = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.STEEL_SPEAR,
            properties -> properties.spear(GalacticraftToolMaterials.STEEL, 0.85F, 1.05F, 0.8F, 2.0F, 6.5F, 4.5F, 4.4F, 9.5F, 3.9F)
    );
    public static final DeferredItem<Item> STEEL_SHOVEL = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.STEEL_SHOVEL,
            properties -> properties.shovel(GalacticraftToolMaterials.STEEL, 3.0F, -2.4F)
    );
    public static final DeferredItem<Item> STEEL_PICKAXE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.STEEL_PICKAXE,
            properties -> properties.pickaxe(GalacticraftToolMaterials.STEEL, 1.0F, -2.8F)
    );
    public static final DeferredItem<Item> STEEL_AXE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.STEEL_AXE,
            properties -> properties.axe(GalacticraftToolMaterials.STEEL, 3.0F, -3.0F)
    );
    public static final DeferredItem<Item> STEEL_HOE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.STEEL_HOE,
            properties -> properties.hoe(GalacticraftToolMaterials.STEEL, -4.0F, 0.0F)
    );

    public static final DeferredItem<Item> RAW_DESH = REGISTRY.registerSimpleItem(GalacticraftItemIds.RAW_DESH);
    public static final DeferredItem<Item> DESH_INGOT = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DESH_INGOT,
            properties -> properties.trimMaterial(GalacticraftTrimMaterials.DESH)
    );
    public static final DeferredItem<Item> DESH_NUGGET = REGISTRY.registerSimpleItem(GalacticraftItemIds.DESH_NUGGET);
    //DESH ARMOR & TOOL SET
    public static final DeferredItem<Item> DESH_HELMET = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DESH_HELMET,
            properties -> properties.humanoidArmor(GalacticraftArmorMaterials.DESH, ArmorType.HELMET)
    );
    public static final DeferredItem<Item> DESH_CHESTPLATE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DESH_CHESTPLATE,
            properties -> properties.humanoidArmor(GalacticraftArmorMaterials.DESH, ArmorType.CHESTPLATE)
    );
    public static final DeferredItem<Item> DESH_LEGGINGS = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DESH_LEGGINGS,
            properties -> properties.humanoidArmor(GalacticraftArmorMaterials.DESH, ArmorType.LEGGINGS)
    );
    public static final DeferredItem<Item> DESH_BOOTS = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DESH_BOOTS,
            properties -> properties.humanoidArmor(GalacticraftArmorMaterials.DESH, ArmorType.BOOTS)
    );
    public static final DeferredItem<Item> DESH_SWORD = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DESH_SWORD,
            properties -> properties.sword(GalacticraftToolMaterials.DESH, 3.0F, -2.4F)
    );
    public static final DeferredItem<Item> DESH_SPEAR = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DESH_SPEAR,
            properties -> properties.spear(GalacticraftToolMaterials.DESH, 1.15F, 0.95F, 0.7F, 2.7F, 8.5F, 4.6F, 5.5F, 10.0F, 4.8F)
    );
    public static final DeferredItem<Item> DESH_SHOVEL = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DESH_SHOVEL,
            properties -> properties.shovel(GalacticraftToolMaterials.DESH, 3.0F, -2.4F)
    );
    public static final DeferredItem<Item> DESH_PICKAXE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DESH_PICKAXE,
            properties -> properties.pickaxe(GalacticraftToolMaterials.DESH, 1.0F, -2.8F)
    );
    public static final DeferredItem<Item> STICKY_DESH_PICKAXE = REGISTRY.registerSimpleItemWithDescription(
            GalacticraftItemIds.STICKY_DESH_PICKAXE,
            properties -> properties.pickaxe(GalacticraftToolMaterials.DESH, 1.0F, -2.8F)
    );
    public static final DeferredItem<Item> DESH_AXE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DESH_AXE,
            properties -> properties.axe(GalacticraftToolMaterials.DESH, 3.0F, -3.0F)
    );
    public static final DeferredItem<Item> DESH_HOE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DESH_HOE,
            properties -> properties.hoe(GalacticraftToolMaterials.DESH, -4.0F, 0.0F)
    );
    public static final DeferredItem<Item> DESH_STICK = REGISTRY.registerSimpleItem(GalacticraftItemIds.DESH_STICK);

    public static final DeferredItem<Item> RAW_TITANIUM = REGISTRY.registerSimpleItem(GalacticraftItemIds.RAW_TITANIUM);
    public static final DeferredItem<Item> TITANIUM_INGOT = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.TITANIUM_INGOT,
            properties -> properties.trimMaterial(GalacticraftTrimMaterials.TITANIUM)
    );
    public static final DeferredItem<Item> TITANIUM_NUGGET = REGISTRY.registerSimpleItem(GalacticraftItemIds.TITANIUM_NUGGET);

    //TITANIUM ARMOR & TOOL SET
    public static final DeferredItem<Item> TITANIUM_HELMET = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.TITANIUM_HELMET,
            properties -> properties.humanoidArmor(GalacticraftArmorMaterials.TITANIUM, ArmorType.HELMET)
    );
    public static final DeferredItem<Item> TITANIUM_CHESTPLATE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.TITANIUM_CHESTPLATE,
            properties -> properties.humanoidArmor(GalacticraftArmorMaterials.TITANIUM, ArmorType.CHESTPLATE)
    );
    public static final DeferredItem<Item> TITANIUM_LEGGINGS = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.TITANIUM_LEGGINGS,
            properties -> properties.humanoidArmor(GalacticraftArmorMaterials.TITANIUM, ArmorType.LEGGINGS)
    );
    public static final DeferredItem<Item> TITANIUM_BOOTS = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.TITANIUM_BOOTS,
            properties -> properties.humanoidArmor(GalacticraftArmorMaterials.TITANIUM, ArmorType.BOOTS)
    );
    public static final DeferredItem<Item> TITANIUM_SWORD = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.TITANIUM_SWORD,
            properties -> properties.sword(GalacticraftToolMaterials.TITANIUM, 3.0F, -2.4F)
    );
    public static final DeferredItem<Item> TITANIUM_SPEAR = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.TITANIUM_SPEAR,
            properties -> properties.spear(GalacticraftToolMaterials.TITANIUM, 0.85F, 1.25F, 0.4F, 3.5F, 8.7F, 8.5F, 5.2F, 14.0F, 5.0F)
    );
    public static final DeferredItem<Item> TITANIUM_SHOVEL = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.TITANIUM_SHOVEL,
            properties -> properties.shovel(GalacticraftToolMaterials.TITANIUM, 3.0F, -2.4F)
    );
    public static final DeferredItem<Item> TITANIUM_PICKAXE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.TITANIUM_PICKAXE,
            properties -> properties.pickaxe(GalacticraftToolMaterials.TITANIUM, 1.0F, -2.8F)
    );
    public static final DeferredItem<Item> TITANIUM_AXE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.TITANIUM_AXE,
            properties -> properties.axe(GalacticraftToolMaterials.TITANIUM, 3.0F, -3.0F)
    );
    public static final DeferredItem<Item> TITANIUM_HOE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.TITANIUM_HOE,
            properties -> properties.hoe(GalacticraftToolMaterials.TITANIUM, -4.0F, 0.0F)
    );
    public static final DeferredItem<VolcanicPickaxeItem> VOLCANIC_PICKAXE = REGISTRY.registerItemWithDescription(
            GalacticraftItemIds.VOLCANIC_PICKAXE,
            VolcanicPickaxeItem::new,
            properties -> properties.pickaxe(GalacticraftToolMaterials.VOLCANIC, 1.0F, -2.8F)
    );
    public static final DeferredItem<Item> RAW_LEAD = REGISTRY.registerSimpleItem(GalacticraftItemIds.RAW_LEAD);
    public static final DeferredItem<Item> LEAD_INGOT = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.LEAD_INGOT,
            properties -> properties.trimMaterial(GalacticraftTrimMaterials.LEAD)
    );
    public static final DeferredItem<Item> CHEESE_CHUNK = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.CHEESE_CHUNK,
            properties -> properties
                    .trimMaterial(GalacticraftTrimMaterials.CHEESE)
                    .food(GalacticraftFoods.CHEESE)
    );
    public static final DeferredItem<Item> CHEESE_SLICE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.CHEESE_SLICE,
            properties -> properties.food(GalacticraftFoods.CHEESE)
    );
    public static final DeferredItem<Item> BURGER_BUN = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.BURGER_BUN,
            properties -> properties.food(GalacticraftFoods.BURGER_BUN)
    );
    public static final DeferredItem<Item> RAW_GROUND_BEEF = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.RAW_GROUND_BEEF,
            properties -> properties.food(GalacticraftFoods.RAW_BEEF_PATTY)
    );
    public static final DeferredItem<Item> BEEF_PATTY = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.BEEF_PATTY,
            properties -> properties.food(GalacticraftFoods.BEEF_PATTY)
    );
    public static final DeferredItem<Item> CHEESEBURGER = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.CHEESEBURGER,
            properties -> properties
                    .food(GalacticraftFoods.CHEESEBURGER)
                    .component(GalacticraftDataComponents.ITEM_DESCRIPTION, new ItemDescription("item.galacticraftlegacy.cheeseburger.desc", 0, Optional.of(Style.EMPTY.withColor(TextColor.GREEN)), true))
    );
    public static final DeferredItem<Item> MOON_DUNGEON_KEY = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.MOON_DUNGEON_KEY,
            properties -> properties.stacksTo(1).component(GalacticraftDataComponents.KEY_LOCK, KeyLock.preGenTier(FeatureTier.TIER_1))
    );
    public static final DeferredItem<Item> MARS_DUNGEON_KEY = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.MARS_DUNGEON_KEY,
            properties -> properties.stacksTo(1).component(GalacticraftDataComponents.KEY_LOCK, KeyLock.preGenTier(FeatureTier.TIER_2))
    );
    public static final DeferredItem<Item> VENUS_DUNGEON_KEY = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.VENUS_DUNGEON_KEY,
            properties -> properties.stacksTo(1).component(GalacticraftDataComponents.KEY_LOCK, KeyLock.preGenTier(FeatureTier.TIER_3))
    );
    public static final DeferredItem<Item> TIN_CANISTER = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.TIN_CANISTER
    );
    public static final DeferredItem<Item> COPPER_CANISTER = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.COPPER_CANISTER
    );
    public static final DeferredItem<Item> DEHYDRATED_APPLE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DEHYDRATED_APPLE,
            () -> CannedFood.createProperties(GalacticraftFoods.DEHYDRATED_APPLE)
    );
    public static final DeferredItem<Item> DEHYDRATED_CARROT = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DEHYDRATED_CARROT,
            () -> CannedFood.createProperties(GalacticraftFoods.DEHYDRATED_CARROT)
    );
    public static final DeferredItem<Item> DEHYDRATED_MELON = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DEHYDRATED_MELON,
            () -> CannedFood.createProperties(GalacticraftFoods.DEHYDRATED_MELON)
    );
    public static final DeferredItem<Item> DEHYDRATED_PUMPKIN = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DEHYDRATED_PUMPKIN,
            () -> CannedFood.createProperties(GalacticraftFoods.DEHYDRATED_PUMPKIN)
    );
    public static final DeferredItem<Item> DEHYDRATED_POTATO = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DEHYDRATED_POTATO,
            () -> CannedFood.createProperties(GalacticraftFoods.DEHYDRATED_POTATO)
    );
    public static final DeferredItem<Item> DEHYDRATED_BEETROOT = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.DEHYDRATED_BEETROOT,
            () -> CannedFood.createProperties(GalacticraftFoods.DEHYDRATED_BEET)
    );
    public static final DeferredItem<Item> CANNED_BEEF = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.CANNED_BEEF,
            () -> CannedFood.createProperties(GalacticraftFoods.CANNED_BEEF)
    );
    public static final DeferredItem<Item> STEEL_POLE = REGISTRY.registerSimpleItem(GalacticraftItemIds.STEEL_POLE);
    public static final DeferredItem<Item> COMPRESSED_ALUMINUM = REGISTRY.registerSimpleItem(GalacticraftItemIds.COMPRESSED_ALUMINUM);
    public static final DeferredItem<Item> COMPRESSED_BRONZE = REGISTRY.registerSimpleItem(GalacticraftItemIds.COMPRESSED_BRONZE);
    public static final DeferredItem<Item> COMPRESSED_COPPER = REGISTRY.registerSimpleItem(GalacticraftItemIds.COMPRESSED_COPPER);
    public static final DeferredItem<Item> COMPRESSED_DESH = REGISTRY.registerSimpleItem(GalacticraftItemIds.COMPRESSED_DESH);
    public static final DeferredItem<Item> COMPRESSED_IRON = REGISTRY.registerSimpleItem(GalacticraftItemIds.COMPRESSED_IRON);
    public static final DeferredItem<Item> COMPRESSED_METEORIC_IRON = REGISTRY.registerSimpleItem(GalacticraftItemIds.COMPRESSED_METEORIC_IRON);
    public static final DeferredItem<Item> COMPRESSED_TIN = REGISTRY.registerSimpleItem(GalacticraftItemIds.COMPRESSED_TIN);
    public static final DeferredItem<Item> COMPRESSED_TITANIUM = REGISTRY.registerSimpleItem(GalacticraftItemIds.COMPRESSED_TITANIUM);
    public static final DeferredItem<Item> COMPRESSED_STEEL = REGISTRY.registerSimpleItem(GalacticraftItemIds.COMPRESSED_STEEL);
    public static final DeferredItem<Item> HEAVY_DUTY_PLATE = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.HEAVY_DUTY_PLATE,
            properties -> properties
                    .component(
                            GalacticraftDataComponents.ROCKET_PART,
                            new VehiclePart(
                                    VehicleComponentType.PLATE,
                                    List.of(FeatureTier.TIER_1)
                            )
                    )
    );
    public static final DeferredItem<Item> HEAVY_DUTY_PLATE_TIER_2 = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.T2_HEAVY_DUTY_PLATE,
            properties -> properties
                    .component(
                            GalacticraftDataComponents.ROCKET_PART,
                            new VehiclePart(
                                    VehicleComponentType.PLATE,
                                    List.of(FeatureTier.TIER_2)
                            )
                    )
    );
    public static final DeferredItem<Item> HEAVY_DUTY_PLATE_TIER_3 = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.T3_HEAVY_DUTY_PLATE,
            properties -> properties
                    .component(
                            GalacticraftDataComponents.ROCKET_PART,
                            new VehiclePart(
                                    VehicleComponentType.PLATE,
                                    List.of(FeatureTier.TIER_3)
                            )
                    )
    );
    public static final DeferredItem<SpaceEmergencyKitItem> SPACE_EMERGENCY_KIT = REGISTRY.registerItemWithDescription(
            GalacticraftItemIds.EMERGENCY_KIT,
            SpaceEmergencyKitItem::new,
            properties -> properties.stacksTo(1)
    );
    public static final DeferredItem<SpawnEggItem> EVOLVED_CREEPER_SPAWN_EGG = REGISTRY.registerItem(
            GalacticraftItemIds.EVOLVED_CREEPER_SPAWN_EGG,
            SpawnEggItem::new,
            () -> new Item.Properties().spawnEgg(GalacticraftEntityTypes.EVOLVED_CREEPER.get())
    );
    public static final DeferredItem<SpawnEggItem> EVOLVED_ENDERMAN_SPAWN_EGG = REGISTRY.registerItem(
            GalacticraftItemIds.EVOLVED_ENDERMAN_SPAWN_EGG,
            SpawnEggItem::new,
            () -> new Item.Properties().spawnEgg(GalacticraftEntityTypes.EVOLVED_ENDERMAN.get())
    );
    public static final DeferredItem<SpawnEggItem> EVOLVED_SKELETON_SPAWN_EGG = REGISTRY.registerItem(
            GalacticraftItemIds.EVOLVED_SKELETON_SPAWN_EGG,
            SpawnEggItem::new,
            () -> new Item.Properties().spawnEgg(GalacticraftEntityTypes.EVOLVED_SKELETON.get())
    );
    public static final DeferredItem<SpawnEggItem> EVOLVED_ZOMBIE_SPAWN_EGG = REGISTRY.registerItem(
            GalacticraftItemIds.EVOLVED_ZOMBIE_SPAWN_EGG,
            SpawnEggItem::new,
            () -> new Item.Properties().spawnEgg(GalacticraftEntityTypes.EVOLVED_ZOMBIE.get())
    );
    public static final DeferredItem<SpawnEggItem> EVOLVED_WITCH_SPAWN_EGG = REGISTRY.registerItem(
            GalacticraftItemIds.EVOLVED_WITCH_SPAWN_EGG,
            SpawnEggItem::new,
            () -> new Item.Properties().spawnEgg(GalacticraftEntityTypes.EVOLVED_WITCH.get())
    );
    public static final DeferredItem<SpawnEggItem> ALIEN_VILLAGER_SPAWN_EGG = REGISTRY.registerItem(
            GalacticraftItemIds.ALIEN_VILLAGER_SPAWN_EGG,
            SpawnEggItem::new,
            () -> new Item.Properties().spawnEgg(GalacticraftEntityTypes.ALIEN_VILLAGER.get())
    );
    public static final DeferredItem<SpawnEggItem> EVOLVED_SPIDER_SPAWN_EGG = REGISTRY.registerItem(
            GalacticraftItemIds.EVOLVED_SPIDER_SPAWN_EGG,
            SpawnEggItem::new,
            () -> new Item.Properties().spawnEgg(GalacticraftEntityTypes.EVOLVED_SPIDER.get())
    );
    public static final DeferredItem<SpawnEggItem> SKELETON_BOSS_SPAWN_EGG = REGISTRY.registerItem(
            GalacticraftItemIds.SKELETON_BOSS_SPAWN_EGG,
            SpawnEggItem::new,
            () -> new Item.Properties().spawnEgg(GalacticraftEntityTypes.SKELETON_BOSS.get())
    );
    public static final DeferredItem<ThrowableMeteorItem> THROWABLE_METEOR_CHUNK = REGISTRY.registerItem(
            GalacticraftItemIds.THROWABLE_METEOR_CHUNK,
            ThrowableMeteorItem::new
    );
    public static final DeferredItem<Item> ROCKET_NOSE_CONE = REGISTRY.registerSimpleItem(GalacticraftItemIds.ROCKET_NOSE_CONE);
    public static final DeferredItem<Item> ROCKET_FINS = REGISTRY.registerSimpleItem(GalacticraftItemIds.ROCKET_FINS);
    public static final DeferredItem<Item> ROCKET_ENGINE = REGISTRY.registerSimpleItem(GalacticraftItemIds.ROCKET_ENGINE, properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> ROCKET_BOOSTER = REGISTRY.registerSimpleItem(GalacticraftItemIds.ROCKET_BOOSTER, properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> HEAVY_NOSE_CONE = REGISTRY.registerSimpleItem(GalacticraftItemIds.HEAVY_NOSE_CONE);
    public static final DeferredItem<Item> HEAVY_ROCKET_FINS = REGISTRY.registerSimpleItem(GalacticraftItemIds.HEAVY_ROCKET_FINS);
    public static final DeferredItem<Item> HEAVY_ROCKET_ENGINE = REGISTRY.registerSimpleItem(GalacticraftItemIds.HEAVY_ROCKET_ENGINE, properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BUGGY_SEAT = REGISTRY.registerSimpleItem(GalacticraftItemIds.BUGGY_SEAT, properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BUGGY_WHEEL = REGISTRY.registerSimpleItem(GalacticraftItemIds.BUGGY_WHEEL, properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BUGGY_STORAGE_BOX = REGISTRY.registerSimpleItem(GalacticraftItemIds.BUGGY_STORAGE_BOX, properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> ORION_DRIVE = REGISTRY.registerSimpleItem(GalacticraftItemIds.ORION_DRIVE);
    public static final DeferredItem<Item> RADIOISOTOPE_CORE = REGISTRY.registerSimpleItem(GalacticraftItemIds.RADIOISOTOPE_CORE);
    public static final DeferredItem<Item> SOLAR_DUST = REGISTRY.registerSimpleItem(GalacticraftItemIds.SOLAR_DUST);
    public static final DeferredItem<Item> SOLAR_ARRAY_PANEL = REGISTRY.registerSimpleItem(GalacticraftItemIds.SOLAR_ARRAY_PANEL);
    public static final DeferredItem<Item> SOLAR_ARRAY_WAFER = REGISTRY.registerSimpleItem(GalacticraftItemIds.SOLAR_ARRAY_WAFER);
    public static final DeferredItem<Item> ATOMIC_BATTERY = REGISTRY.registerSimpleItem(
            GalacticraftItemIds.ATOMIC_BATTERY,
            properties -> properties.stacksTo(1)
                    .component(
                            GalacticraftDataComponents.ADVANCED_ITEM_DESCRIPTION,
                            new AdvancedItemDescription(
                                    List.of(
                                            GalacticraftComponents.INFINITE.translated(),
                                            GalacticraftComponents.ATOMIC_BATTERY_DESCRIPTION.translated()
                                    )
                            )
                    )
    );

    public static final DeferredItem<VehicleItem> TIER_1_ROCKET = REGISTRY.registerItem(
            GalacticraftItemIds.TIER_1_ROCKET,
            properties -> new VehicleItem(GalacticraftEntityTypes.TIER_1_ROCKET::value, GalacticraftBlocks.LANDING_PAD, properties),
            properties -> properties.attributes(ItemAttributeModifiers.builder()
                    .add(
                            Attributes.MOVEMENT_SPEED,
                            new AttributeModifier(Constants.id("weighting_rocket"), -0.035D, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.HAND
                    )
                    .build()
            )
    );
    public static final DeferredItem<VehicleItem> BUGGY = REGISTRY.registerItem(
            GalacticraftItemIds.BUGGY,
            properties -> new VehicleItem(GalacticraftEntityTypes.BUGGY::value, GalacticraftBlocks.FUELING_PAD, properties)
    );
    public static final DeferredItem<VehicleItem> TIER_2_ROCKET = REGISTRY.registerItem(
            GalacticraftItemIds.TIER_2_ROCKET,
            properties -> new VehicleItem(GalacticraftEntityTypes.TIER_2_ROCKET::value, GalacticraftBlocks.LANDING_PAD, properties),
            properties -> properties.attributes(ItemAttributeModifiers.builder()
                    .add(
                            Attributes.MOVEMENT_SPEED,
                            new AttributeModifier(Constants.id("weighting_rocket"), -0.035D, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.HAND
                    )
                    .build()
            )
    );
    public static final DeferredItem<VehicleItem> CARGO_ROCKET = REGISTRY.registerItem(
            GalacticraftItemIds.CARGO_ROCKET,
            properties -> new VehicleItem(GalacticraftEntityTypes.CARGO_ROCKET::value, GalacticraftBlocks.LANDING_PAD, properties),
            properties -> properties.attributes(ItemAttributeModifiers.builder()
                    .add(
                            Attributes.MOVEMENT_SPEED,
                            new AttributeModifier(Constants.id("weighting_rocket"), -0.040D, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.HAND
                    )
                    .build()
            )
    );
    public static final DeferredItem<VehicleItem> TIER_3_ROCKET = REGISTRY.registerItem(
            GalacticraftItemIds.TIER_3_ROCKET,
            properties -> new VehicleItem(GalacticraftEntityTypes.TIER_3_ROCKET::value, GalacticraftBlocks.LANDING_PAD, properties),
            properties -> properties.attributes(ItemAttributeModifiers.builder()
                    .add(
                            Attributes.MOVEMENT_SPEED,
                            new AttributeModifier(Constants.id("weighting_rocket"), -0.045D, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.HAND
                    )
                    .build()
            )
    );
    public static final DeferredItem<VehicleItem> ASTRO_MINER = REGISTRY.registerItem(
            GalacticraftItemIds.ASTRO_MINER,
            properties -> new VehicleItem(GalacticraftEntityTypes.ASTRO_MINER::value, GalacticraftBlocks.ASTRO_MINER_BASE, properties)
    );

    public static final DeferredItem<BlockItem> ALUMINUM_WIRE = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.ALUMINUM_WIRE);
    public static final DeferredItem<BlockItem> HEAVY_ALUMINUM_WIRE = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.HEAVY_ALUMINUM_WIRE);
    public static final ColorCollection<DeferredItem<BlockItem>> FLUID_PIPE = REGISTRY.registerBlockItemColorCollection(
            GalacticraftBlocks.FLUID_PIPE,
            BlockItem::new,
            _ -> new Item.Properties()
    );
    public static final DeferredItem<BlockItem> GRATING = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.GRATING);
    public static final DeferredItem<BlockItem> FLUID_TANK_BLOCK = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.FLUID_TANK);
    public static final DeferredItem<BlockItem> SEALED_REDSTONE_WIRE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.SEALED_REDSTONE_WIRE);
    public static final DeferredItem<BlockItem> SEALED_REPEATER = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.SEALED_REPEATER);
    public static final DeferredItem<BlockItem> SEALED_COMPARATOR = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.SEALED_COMPARATOR);
    public static final DeferredItem<BlockItem> OXYGEN_DETECTOR = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.OXYGEN_DETECTOR);
    public static final DeferredItem<BlockItem> CHEESE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.CHEESE);
    public static final DeferredItem<BlockItem> COAL_GENERATOR = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.COAL_GENERATOR);
    public static final DeferredItem<BlockItem> CIRCUIT_FABRICATOR = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.CIRCUIT_FABRICATOR);
    public static final DeferredItem<BlockItem> COMPRESSOR = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.COMPRESSOR);
    public static final DeferredItem<BlockItem> ELECTRIC_COMPRESSOR = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.ELECTRIC_COMPRESSOR);
    public static final DeferredItem<BlockItem> ADVANCED_COMPRESSOR = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.ADVANCED_COMPRESSOR);
    public static final DeferredItem<BlockItem> ELECTRIC_FURNACE = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.ELECTRIC_FURNACE);
    public static final DeferredItem<BlockItem> ELECTRIC_ARC_FURNACE = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.ELECTRIC_ARC_FURNACE);
    public static final DeferredItem<BlockItem> BASIC_SOLAR_PANEL = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.BASIC_SOLAR_PANEL);
    public static final DeferredItem<BlockItem> ADVANCED_SOLAR_PANEL = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.ADVANCED_SOLAR_PANEL);
    public static final DeferredItem<BlockItem> OXYGEN_COLLECTOR = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.OXYGEN_COLLECTOR);
    public static final DeferredItem<BlockItem> MOON_DIRT = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MOON_DIRT);
    public static final DeferredItem<BlockItem> MOON_TURF = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MOON_TURF);
    public static final DeferredItem<BlockItem> MOON_ROCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MOON_ROCK);
    public static final DeferredItem<BlockItem> MOON_ROCK_SLAB = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MOON_ROCK_SLAB);
    public static final DeferredItem<BlockItem> MOON_ROCK_STAIRS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MOON_ROCK_STAIRS);
    public static final DeferredItem<BlockItem> MOON_ROCK_WALL = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MOON_ROCK_WALL);
    public static final DeferredItem<BlockItem> MOON_CHEESE_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MOON_CHEESE_ORE);
    public static final DeferredItem<BlockItem> MOON_COPPER_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MOON_COPPER_ORE);
    public static final DeferredItem<BlockItem> MOON_TIN_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MOON_TIN_ORE);
    public static final DeferredItem<BlockItem> MOON_SAPPHIRE_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MOON_SAPPHIRE_ORE);
    public static final DeferredItem<BlockItem> MOON_BRICKS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MOON_BRICKS);
    public static final DeferredItem<BlockItem> MOON_BRICK_STAIRS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MOON_BRICK_STAIRS);
    public static final DeferredItem<BlockItem> MOON_BRICK_SLAB = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MOON_BRICK_SLAB);
    public static final DeferredItem<BlockItem> MOON_BRICK_WALL = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MOON_BRICK_WALL);
    public static final DeferredItem<BlockItem> RAW_METEORIC_IRON_BLOCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.RAW_METEORIC_IRON_BLOCK);
    public static final DeferredItem<BlockItem> METEORIC_IRON_BLOCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.METEORIC_IRON_BLOCK);
    public static final DeferredItem<BlockItem> ALUMINUM_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.ALUMINUM_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_ALUMINUM_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.DEEPSLATE_ALUMINUM_ORE);
    public static final DeferredItem<BlockItem> RAW_ALUMINUM_BLOCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.RAW_ALUMINUM_BLOCK);
    public static final DeferredItem<BlockItem> ALUMINUM_BLOCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.ALUMINUM_BLOCK);
    public static final DeferredItem<BlockItem> TIN_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.TIN_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_TIN_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.DEEPSLATE_TIN_ORE);
    public static final DeferredItem<BlockItem> RAW_TIN_BLOCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.RAW_TIN_BLOCK);
    public static final DeferredItem<BlockItem> TIN_BLOCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.TIN_BLOCK);
    public static final DeferredItem<BlockItem> SILICON_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.SILICON_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_SILICON_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.DEEPSLATE_SILICON_ORE);
    public static final DeferredItem<BlockItem> RAW_SILICON_BLOCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.RAW_SILICON_BLOCK);
    public static final DeferredItem<StandingAndWallBlockItem> UNLIT_TORCH = REGISTRY.registerBlockItem(
            GalacticraftBlocks.UNLIT_TORCH,
            (standingBlock, properties) -> new StandingAndWallBlockItem(
                    standingBlock,
                    GalacticraftBlocks.UNLIT_WALL_TORCH.get(),
                    Direction.DOWN,
                    properties
            )
    );
    public static final DeferredItem<StandingAndWallBlockItem> UNLIT_COPPER_TORCH = REGISTRY.registerBlockItem(
            GalacticraftBlocks.UNLIT_COPPER_TORCH,
            (standingBlock, properties) -> new StandingAndWallBlockItem(
                    standingBlock,
                    GalacticraftBlocks.UNLIT_COPPER_WALL_TORCH.get(),
                    Direction.DOWN,
                    properties
            )
    );
    public static final DeferredItem<BlockItem> UNLIT_LANTERN = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.UNLIT_LANTERN);
    public static final WeatheringCopperCollection<DeferredItem<BlockItem>> UNLIT_COPPER_LANTERN = REGISTRY.registerWeatheringCopperItems(GalacticraftBlocks.UNLIT_COPPER_LANTERN);
    public static final DeferredItem<BlockItem> MAGNETIC_CRAFTING_TABLE = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.MAGNETIC_CRAFTING_TABLE);
    public static final DeferredItem<BlockItem> TERRAFORMER = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.TERRAFORMER);
    public static final DeferredItem<BlockItem> ASTEROID_ROCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.ASTEROID_ROCK);
    public static final DeferredItem<BlockItem> ASTEROID_ROCK_SLAB = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.ASTEROID_ROCK_SLAB);
    public static final DeferredItem<BlockItem> ASTEROID_ROCK_STAIRS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.ASTEROID_ROCK_STAIRS);
    public static final DeferredItem<BlockItem> ASTEROID_ROCK_WALL = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.ASTEROID_ROCK_WALL);
    public static final DeferredItem<BlockItem> ASTEROID_ALUMINUM_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.ASTEROID_ALUMINUM_ORE);
    public static final DeferredItem<FallenMeteorItem> FALLEN_METEOR = REGISTRY.registerBlockItemWithDescription(
            GalacticraftBlocks.FALLEN_METEOR,
            FallenMeteorItem::new,
            () -> new Item.Properties().stacksTo(1)
    );
    public static final DeferredItem<BlockItem> VENUS_SOFT_ROCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_SOFT_ROCK);
    public static final DeferredItem<BlockItem> VENUS_SOFT_ROCK_STAIRS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_SOFT_ROCK_STAIRS);
    public static final DeferredItem<BlockItem> VENUS_SOFT_ROCK_SLAB = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_SOFT_ROCK_SLAB);
    public static final DeferredItem<BlockItem> VENUS_SOFT_ROCK_WALL = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_SOFT_ROCK_WALL);
    public static final DeferredItem<BlockItem> VENUS_HARD_ROCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_HARD_ROCK);
    public static final DeferredItem<BlockItem> VENUS_VOLCANIC_ROCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_VOLCANIC_ROCK);
    public static final DeferredItem<BlockItem> SCORCHED_VENUS_ROCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.SCORCHED_VENUS_ROCK);
    public static final DeferredItem<BlockItem> VENUS_DUNGEON_BRICKS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_DUNGEON_BRICKS);
    public static final DeferredItem<BlockItem> VENUS_DUNGEON_BRICK_STAIRS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_DUNGEON_BRICK_STAIRS);
    public static final DeferredItem<BlockItem> VENUS_DUNGEON_BRICK_SLAB = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_DUNGEON_BRICK_SLAB);
    public static final DeferredItem<BlockItem> VENUS_DUNGEON_BRICK_WALL = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_DUNGEON_BRICK_WALL);
    public static final DeferredItem<BlockItem> DEEP_VENUS_DUNGEON_BRICKS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.DEEP_VENUS_DUNGEON_BRICKS);
    public static final DeferredItem<BlockItem> DEEP_VENUS_DUNGEON_BRICK_STAIRS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.DEEP_VENUS_DUNGEON_BRICK_STAIRS);
    public static final DeferredItem<BlockItem> DEEP_VENUS_DUNGEON_BRICK_SLAB = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.DEEP_VENUS_DUNGEON_BRICK_SLAB);
    public static final DeferredItem<BlockItem> DEEP_VENUS_DUNGEON_BRICK_WALL = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.DEEP_VENUS_DUNGEON_BRICK_WALL);
    public static final DeferredItem<BlockItem> VENUS_ALUMINUM_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_ALUMINUM_ORE);
    public static final DeferredItem<BlockItem> VENUS_COPPER_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_COPPER_ORE);
    public static final DeferredItem<BlockItem> VENUS_QUARTZ_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_QUARTZ_ORE);
    public static final DeferredItem<BlockItem> VENUS_SILICON_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_SILICON_ORE);
    public static final DeferredItem<BlockItem> VENUS_SOLAR_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_SOLAR_ORE);
    public static final DeferredItem<BlockItem> VENUS_TIN_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_TIN_ORE);
    public static final DeferredItem<BlockItem> VENUS_LEAD_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.VENUS_LEAD_ORE);
    public static final DeferredItem<BlockItem> TIN_DECORATION_BLOCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.TIN_DECORATION_BLOCK);
    public static final DeferredItem<BlockItem> TIN_DECORATION_SLAB = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.TIN_DECORATION_SLAB);
    public static final DeferredItem<BlockItem> TIN_DECORATION_STAIRS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.TIN_DECORATION_STAIRS);
    public static final DeferredItem<BlockItem> TIN_DECORATION_WALL = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.TIN_DECORATION_WALL);
    public static final DeferredItem<BlockItem> TIN_WALL_DECORATION_BLOCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.TIN_WALL_DECORATION_BLOCK);
    public static final DeferredItem<BlockItem> TIN_WALL_DECORATION_SLAB = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.TIN_WALL_DECORATION_SLAB);
    public static final DeferredItem<BlockItem> TIN_WALL_DECORATION_STAIRS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.TIN_WALL_DECORATION_STAIRS);
    public static final DeferredItem<BlockItem> NASA_WORKBENCH = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.NASA_WORKBENCH);
    public static final DeferredItem<BlockItem> COMPACT_NASA_WORKBENCH = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.COMPACT_NASA_WORKBENCH);
    public static final DeferredItem<BlockItem> LANDING_PAD = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.LANDING_PAD);
    public static final DeferredItem<BlockItem> FUELING_PAD = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.FUELING_PAD);
    public static final ColorCollection<DeferredItem<BlockItem>> COLORED_TINTED_GLASS_PANE = REGISTRY.registerBlockItemColorCollection(GalacticraftBlocks.COLORED_TINTED_GLASS_PANE, BlockItem::new, _ -> new Item.Properties());
    public static final DeferredItem<BlockItem> TINTED_GLASS_PANE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.TINTED_GLASS_PANE);
    public static final DeferredItem<BlockItem> EMERGENCY_POST = REGISTRY.registerSimpleBlockItemWithDescription(GalacticraftBlocks.EMERGENCY_POST);
    public static final DeferredItem<BlockItem> MARS_STONE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_STONE);
    public static final DeferredItem<BlockItem> MARS_REGOLITH = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_REGOLITH);
    public static final DeferredItem<BlockItem> MARS_FINE_REGOLITH = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_FINE_REGOLITH);
    public static final DeferredItem<BlockItem> MARS_STONE_SLAB = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_STONE_SLAB);
    public static final DeferredItem<BlockItem> MARS_STONE_STAIRS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_STONE_STAIRS);
    public static final DeferredItem<BlockItem> MARS_STONE_PRESSURE_PLATE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_STONE_PRESSURE_PLATE);
    public static final DeferredItem<BlockItem> MARS_STONE_BUTTON = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_STONE_BUTTON);
    public static final DeferredItem<BlockItem> MARS_COBBLESTONE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_COBBLESTONE);
    public static final DeferredItem<BlockItem> MARS_COBBLESTONE_SLAB = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_COBBLESTONE_SLAB);
    public static final DeferredItem<BlockItem> MARS_COBBLESTONE_STAIRS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_COBBLESTONE_STAIRS);
    public static final DeferredItem<BlockItem> MARS_COBBLESTONE_WALL = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_COBBLESTONE_WALL);
    public static final DeferredItem<BlockItem> MARS_BRICKS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_BRICKS);
    public static final DeferredItem<BlockItem> MARS_BRICK_SLAB = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_BRICK_SLAB);
    public static final DeferredItem<BlockItem> MARS_BRICK_STAIRS = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_BRICK_STAIRS);
    public static final DeferredItem<BlockItem> MARS_BRICK_WALL = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_BRICK_WALL);
    public static final DeferredItem<BlockItem> MARS_COPPER_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_COPPER_ORE);
    public static final DeferredItem<BlockItem> MARS_TIN_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_TIN_ORE);
    public static final DeferredItem<BlockItem> MARS_DESH_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_DESH_ORE);
    public static final DeferredItem<BlockItem> MARS_IRON_ORE = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.MARS_IRON_ORE);
    public static final DeferredItem<BlockItem> RAW_DESH_BLOCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.RAW_DESH_BLOCK);
    public static final DeferredItem<BlockItem> DESH_BLOCK = REGISTRY.registerSimpleBlockItem(GalacticraftBlocks.DESH_BLOCK);

    public static void init(IEventBus bus) {
        REGISTRY.register(bus);
        bus.addListener(GalacticraftItems::registerItemCapabilities);
    }

    private static void registerItemCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(
                Capabilities.Energy.ITEM,
                (_, cxt) -> new ItemAccessEnergyHandler(cxt, GalacticraftDataComponents.STORED_ENERGY.get(), 15000, 25),
                BATTERY
        );
        event.registerItem(
                Capabilities.Energy.ITEM,
                (_, _) -> InfiniteEnergyHandler.INSTANCE,
                INFINITE_BATTERY
        );
        event.registerItem(
                Capabilities.Energy.ITEM,
                (_, _) -> new InfiniteLimitedEnergyHandler(7),
                ATOMIC_BATTERY
        );
        event.registerItem(
                Capabilities.Fluid.ITEM,
                (_, cxt) -> new ItemAccessFluidTank(cxt, GalacticraftDataComponents.FLUID_TANK.get(), 900, resource -> resource.is(GalacticraftFluids.OXYGEN)),
                LIGHT_TANK
        );
        event.registerItem(
                Capabilities.Fluid.ITEM,
                (_, cxt) -> new ItemAccessFluidTank(cxt, GalacticraftDataComponents.FLUID_TANK.get(), 1800, resource -> resource.is(GalacticraftFluids.OXYGEN)),
                MEDIUM_TANK
        );
        event.registerItem(
                Capabilities.Fluid.ITEM,
                (_, cxt) -> new ItemAccessFluidTank(cxt, GalacticraftDataComponents.FLUID_TANK.get(), 2700, resource -> resource.is(GalacticraftFluids.OXYGEN)),
                HEAVY_TANK
        );
        event.registerItem(
                Capabilities.Fluid.ITEM,
                (_, _) -> new InfiniteResourceHandler<>(FluidResource.of(GalacticraftFluids.OXYGEN)),
                INFINITE_OXYGEN_TANK
        );
        event.registerItem(
                Capabilities.Fluid.ITEM,
                (_, cxt) -> new ConditionalItemAccessFluidHandler(cxt, GalacticraftDataComponents.FLUID_TANK.get(), 8000, GalacticraftTags.Fluids.CAN_BE_IN_CANISTER),
                FLUID_CANISTER
        );
    }
}
