/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.attachment;

import io.kalishak.galacticraftlegacy.Galacticraft;
import io.kalishak.galacticraftlegacy.attachment.entity.AdvancedMovement;
import io.kalishak.galacticraftlegacy.attachment.entity.EntityGearInventory;
import io.kalishak.galacticraftlegacy.attachment.entity.PlayerSpaceData;
import io.kalishak.galacticraftlegacy.component.SchematicVariant;
import io.kalishak.galacticraftlegacy.component.flag.BuiltinFlagMaterials;
import io.kalishak.galacticraftlegacy.component.flag.FlagData;
import io.kalishak.galacticraftlegacy.registry.BuiltinSchematicVariants;
import io.kalishak.galacticraftlegacy.world.item.component.HotContent;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.status.MachineStatus;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class GalacticraftAttachments {
    private static final DeferredRegister<AttachmentType<?>> REGISTRY = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Galacticraft.MODID);

    //Block
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<HotContent>> HOT_CONTENT = REGISTRY.register(
            "hot_content",
            () -> AttachmentType.builder(() -> HotContent.DEFAULT)
                    .serialize(HotContent.MAP_CODEC)
                    .sync(HotContent.STREAM_CODEC)
                    .build()
    );
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<MachineStatus>> MACHINE_STATUS = REGISTRY.register(
            "machine_status",
            () -> AttachmentType.builder(() -> MachineStatus.IDLE)
                    .serialize(MachineStatus.MAP_CODEC)
                    .sync(MachineStatus.STREAM_CODEC)
                    .build()
    );
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> SYNC_ENERGY_STORAGE = REGISTRY.register(
            "sync_energy",
            () -> AttachmentType.builder(() -> 0)
                    .sync(ByteBufCodecs.INT)
                    .build()
    );
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<FluidStack>> SYNC_SINGLE_FLUID = REGISTRY.register(
            "sync_single_fluid",
            () -> AttachmentType.builder(() -> FluidStack.EMPTY)
                    .sync(FluidStack.OPTIONAL_STREAM_CODEC)
                    .build()
    );
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<NonNullList<FluidStack>>> SYNC_FLUIDS = REGISTRY.register(
            "sync_fluids",
            () -> AttachmentType.builder(() -> NonNullList.withSize(1, FluidStack.EMPTY))
                    .sync(FluidStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.collection(size -> NonNullList.withSize(size, FluidStack.EMPTY))))
                    .build()
    );

    //Entity
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<AdvancedMovement>> ADVANCED_MOVEMENT = REGISTRY.register(
            "advanced_movement",
            () -> AttachmentType.builder(AdvancedMovement::new)
                    .serialize(AdvancedMovement.MAP_CODEC)
                    .sync(AdvancedMovement.STREAM_CODEC)
                    .build()
    );
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<FlagData>> FLAG_DATA = REGISTRY.register(
            "flag_data",
            () -> AttachmentType.builder(attachmentHolder -> {
                if (attachmentHolder instanceof Entity entity) {
                    return FlagData.withMaterial(entity.registryAccess().getOrThrow(BuiltinFlagMaterials.GREEN));
                }

                else return FlagData.EMPTY;
            })
                    .serialize(FlagData.MAP_CODEC)
                    .sync(FlagData.STREAM_CODEC)
                    .build()
    );
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Holder<SchematicVariant>>> DATA_SCHEMATIC = REGISTRY.register(
            "data_schematic",
            () -> AttachmentType.builder(attachmentHolder -> {
                if (attachmentHolder instanceof Entity entity) {
                    return entity.registryAccess().getOrThrow(BuiltinSchematicVariants.TIER_2_ROCKET).getDelegate();
                }

                throw new IllegalArgumentException(attachmentHolder.getClass() + " should not store the schematic data!");
            })
                    .serialize(SchematicVariant.MAP_CODEC)
                    .sync(SchematicVariant.STREAM_CODEC)
                    .build()
    );
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PlayerSpaceData>> PLAYER_SPACE_DATA = REGISTRY.register(
            "player_space_data",
            () -> AttachmentType.builder(PlayerSpaceData::new)
                    .serialize(PlayerSpaceData.MAP_CODEC)
                    .sync(PlayerSpaceData.STREAM_CODEC)
                    .copyOnDeath()
                    .copyHandler(PlayerSpaceData::copyOnDeath).build()
    );
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<EntityGearInventory>> ENTITY_GEAR_INVENTORY = REGISTRY.register(
            "entity_gear_inventory",
            () -> AttachmentType.builder(EntityGearInventory::new)
                    .serialize(EntityGearInventory.MAP_CODEC, EntityGearInventory::shouldSave)
                    .sync(EntityGearInventory.STREAM_CODEC)
                    .build()
    );

    public static void init(IEventBus eventBus) {
        REGISTRY.register(eventBus);
    }
}
