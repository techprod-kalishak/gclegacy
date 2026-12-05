/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.oxygen;

import io.kalishak.galacticraftlegacy.transfer.ResourcefulHelper;
import io.kalishak.galacticraftlegacy.transfer.node.FluidNodeNetwork;
import io.kalishak.galacticraftlegacy.transfer.node.object.OxygenConsumer;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.AbstractFluidMachineBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.material.fluid.GalacticraftFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

@SuppressWarnings("unused")
public abstract class AbstractOxygenBlockEntity extends AbstractFluidMachineBlockEntity {
    protected int lastOxygenAmount;

    protected AbstractOxygenBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    public static <M extends AbstractOxygenBlockEntity> void registerEnergyFluidItemCapability(BlockEntityType<M> blockEntity, RegisterCapabilitiesEvent event) {
        registerItemCapability(blockEntity, event);
        registerEnergyCapability(blockEntity, event);
        event.registerBlockEntity(
                Capabilities.Fluid.BLOCK,
                blockEntity,
                (machine, _) -> machine.tanks
        );
    }

    protected static void oxygenServerTick(ServerLevel level, BlockPos worldPosition, BlockState blockState, AbstractOxygenBlockEntity entity, @Nullable Transaction tx) {
        if (entity.isOxygenConsumer()) {
            try (Transaction childTx = Transaction.open(tx)) {
                int snapshot = entity.tanks.getAmountAsInt(0);

                if (entity.tanks.extract(0, FluidResource.of(GalacticraftFluids.OXYGEN), entity.getProperties().getFluidExtractionRate(), childTx) > 0) {
                    entity.lastOxygenAmount = snapshot;
                    childTx.commit();
                }
            }
        }
    }

    protected static boolean produce(ServerLevel level, BlockPos worldPosition, AbstractOxygenBlockEntity entity, Direction side, @Nullable Transaction tx) {
        if (!entity.isOxygenConsumer()) {
            BlockEntity targetEntity = level.getBlockEntity(worldPosition.relative(side));
            FluidNodeNetwork network = FluidNodeNetwork.fromBlockEntity(targetEntity, side);

            if (network != null) {
                int requestedAmount = network.getRequest();

                if (requestedAmount > 0) {
                    try (Transaction childTx = Transaction.open(tx)) {
                        int moveAmount = Math.min(entity.getProperties().getFluidExtractionRate(), requestedAmount);
                        int inserted = network.insert(FluidResource.of(GalacticraftFluids.OXYGEN), moveAmount, false, childTx);

                        if (inserted > 0) {
                            int extractedFrom = entity.tanks.extract(FluidResource.of(GalacticraftFluids.OXYGEN), moveAmount, childTx);

                            if (inserted == extractedFrom) {
                                childTx.commit();
                                return true;
                            }
                        }
                    }
                }
            } else if (targetEntity instanceof OxygenConsumer oxygenConsumer) {
                int requestedAmount = oxygenConsumer.getRequest(side.getOpposite());
                ResourceHandler<FluidResource> targetResourceHandler = ResourcefulHelper.getResourceHandler(Capabilities.Fluid.BLOCK, FluidResource.EMPTY, targetEntity, side.getOpposite());

                if (requestedAmount > 0) {
                    try (Transaction childTx = Transaction.open(tx)) {
                        int moveAmount = Math.min(entity.getProperties().getFluidExtractionRate(), requestedAmount);
                        int inserted = targetResourceHandler.insert(FluidResource.of(GalacticraftFluids.OXYGEN), moveAmount, childTx);

                        if (inserted > 0) {
                            int extractedFrom = entity.tanks.extract(FluidResource.of(GalacticraftFluids.OXYGEN), moveAmount, childTx);

                            if (inserted == extractedFrom) {
                                childTx.commit();
                                return true;
                            }
                        }
                    }
                }

            }
        }

        return false;
    }

    public int getScaledOxygenLevel(int scale) {
        return (int) Math.floor(this.tanks.getAmountAsInt(0) * (float) scale / (getTankCapacity() - getProperties().getFluidExtractionRate()));
    }

    public abstract boolean isOxygenConsumer();

    public int getClampedOxygenLevel(int scale) {
        return Math.clamp((int) Math.floor((double) this.tanks.getAmountAsInt(0) / getTankCapacity() * scale), 0, scale);
    }
}
