/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.level.block.machine.electric;

import io.kalishak.galacticraftlegacy.attachment.GalacticraftAttachments;
import io.kalishak.galacticraftlegacy.component.GalacticraftDataComponents;
import io.kalishak.galacticraftlegacy.transfer.ResourcefulHelper;
import io.kalishak.galacticraftlegacy.world.item.component.FluidTankContents;
import io.kalishak.galacticraftlegacy.world.level.block.entity.wire.network.NetworkType;
import io.kalishak.galacticraftlegacy.world.level.block.machine.RotatedByToolBlock;
import io.kalishak.galacticraftlegacy.world.level.block.wire.ConnectingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.NonNull;

import javax.annotation.ParametersAreNonnullByDefault;

@SuppressWarnings("deprecation")
@ParametersAreNonnullByDefault
public abstract class AbstractMachineBlock extends BaseEntityBlock implements ConnectingBlock, RotatedByToolBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    protected AbstractMachineBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected @NonNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);

            if (blockEntity instanceof MenuProvider menuProvider) {
                player.openMenu(menuProvider, data -> onMenuOpened(blockEntity, level, pos, state, data));
            }
        }

        return InteractionResult.SUCCESS;
    }

    protected void onMenuOpened(BlockEntity entity, Level level, BlockPos pos, BlockState state, RegistryFriendlyByteBuf data) {
        data.writeBlockPos(pos);

        EnergyHandler energyHandler = level.getCapability(Capabilities.Energy.BLOCK, pos, state, entity, null);
        if (energyHandler != null) {
            entity.setData(GalacticraftAttachments.SYNC_ENERGY_STORAGE, energyHandler.getAmountAsInt());
        }
    }

    @Override
    protected @NonNull InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        return rotateWithWrench(stack, state, level, pos, player, hand);
    }

    @Override
    public @NonNull ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, Player player) {
        ItemStack returned = super.getCloneItemStack(level, pos, state, includeData, player);

        if (includeData) {
            BlockEntity blockEntity = level.getBlockEntity(pos);

            EnergyHandler energyHandler = player.level().getCapability(Capabilities.Energy.BLOCK, pos, state, blockEntity, null);

            if (energyHandler != null) {
                returned.set(GalacticraftDataComponents.STORED_ENERGY, energyHandler.getAmountAsInt());
            }

            ResourceHandler<FluidResource> fluidHandler = player.level().getCapability(Capabilities.Fluid.BLOCK, pos, state, blockEntity, null);
            if (fluidHandler != null) {
                returned.set(GalacticraftDataComponents.FLUID_TANK_CONTENTS, FluidTankContents.fromHandler(fluidHandler));
            }
        }

        return returned;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return ResourcefulHelper.getRedstoneSignalFromBlockEntity(level, pos, state, direction);
    }

    @Override
    protected @NonNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected @NonNull BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public @NonNull NetworkType getNetworkType(Direction direction) {
        return direction == Direction.EAST ? NetworkType.POWER : NetworkType.NONE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}
