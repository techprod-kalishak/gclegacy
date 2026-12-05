/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.oxygen;

import io.kalishak.galacticraftlegacy.galaxies.celestial.CelestialBodyInstance;
import io.kalishak.galacticraftlegacy.world.inventory.machine.OxygenCollectorMenu;
import io.kalishak.galacticraftlegacy.world.level.block.entity.GalacticraftBlockEntityTypes;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.AbstractFluidMachineBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.MachineInstance;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.electric.AbstractMachineBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.material.fluid.GalacticraftFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.NonNull;

public class OxygenCollectorBlockEntity extends AbstractOxygenBlockEntity {
    public static float OXYGEN_PER_PLANT = 0.75F;
    private static final MachineInstance.Properties PROPERTIES =  MachineInstance.Properties.of()
            .inventorySize(1)
            .batterySlotIndex(0)
            .tankCapacity(16000)
            .fluidTransferRate(100);
    public int lastOxygenCollected;
    private boolean noAtmosphericOxygen;
    private boolean isInitialised;
    private boolean producedLastTick;

    public OxygenCollectorBlockEntity(BlockPos pos, BlockState blockState) {
        super(GalacticraftBlockEntityTypes.OXYGEN_COLLECTOR.get(), pos, blockState);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        AbstractMachineBlockEntity.registerItemCapability(GalacticraftBlockEntityTypes.OXYGEN_COLLECTOR.get(), event);
        AbstractMachineBlockEntity.registerEnergyCapability(GalacticraftBlockEntityTypes.OXYGEN_COLLECTOR.get(), event);
        AbstractFluidMachineBlockEntity.registerFluidCapability(GalacticraftBlockEntityTypes.OXYGEN_COLLECTOR.get(), event);
    }

    public static void serverTick(ServerLevel level, BlockPos worldPosition, BlockState ignored, OxygenCollectorBlockEntity blockEntity) {
        AbstractMachineBlockEntity.extractBattery(blockEntity);
        produce(level, worldPosition, blockEntity, Direction.EAST, null);

        blockEntity.producedLastTick = blockEntity.tanks.getAmountAsInt(0) < blockEntity.getTankCapacity();

        if (blockEntity.producedLastTick && level.getRandom().nextInt(10) == 0) {
            if (blockEntity.hasEnergyToOperate()) {
                float nearbyLeaves = 0;

                if (!blockEntity.isInitialised) {
                    blockEntity.noAtmosphericOxygen = CelestialBodyInstance.getFromLevel(level).hasNoOxygen();
                    blockEntity.isInitialised = true;
                }

                if (blockEntity.noAtmosphericOxygen) {
                    int minY = worldPosition.getY() - 5;
                    int maxY = worldPosition.getY() + 5;

                    if (minY < 0) {
                        minY = 0;
                    }

                    if (maxY >= level.getHeight()) {
                        maxY = level.getHeight() - 1;
                    }

                    for (int x = worldPosition.getX() - 5; x <= worldPosition.getX() + 5; x++) {
                        for (int z = worldPosition.getZ() - 5; z <= worldPosition.getZ() + 5; z++) {
                            for (int y = minY; y <= maxY; y++) {
                                BlockPos pos = new BlockPos(x, y, z);
                                BlockState state = level.getBlockState(pos);

                                if (state.is(BlockTags.LEAVES) || state.is(BlockTags.CROPS)) {
                                    nearbyLeaves += OXYGEN_PER_PLANT;
                                }
                            }
                        }
                    }
                } else {
                    nearbyLeaves = 9.3F * 10.0F;
                }

                blockEntity.lastOxygenCollected = (int) Math.floor(nearbyLeaves / 10.0F);

                try (Transaction transaction = Transaction.open(null)) {
                    if (blockEntity.tanks.insert(FluidResource.of(GalacticraftFluids.OXYGEN), blockEntity.lastOxygenCollected, transaction) > 0) {
                        if (blockEntity.capacitor.extract(300, transaction) > 0) {
                            transaction.commit();
                        }
                    }
                }

            } else {
                blockEntity.lastOxygenCollected = 0;
            }
        }
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory) {
        return new OxygenCollectorMenu(containerId, inventory, this);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("NoAtmosphericOxygen", this.noAtmosphericOxygen);
        output.putBoolean("IsInitialised", this.isInitialised);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        this.noAtmosphericOxygen = input.getBooleanOr("NoAtmosphericOxygen", false);
        this.isInitialised = input.getBooleanOr("IsInitialised", false);
    }

    @Override
    public boolean isOxygenConsumer() {
        return false;
    }

    @Override
    public MachineInstance.Properties getProperties() {
        return PROPERTIES;
    }
}
