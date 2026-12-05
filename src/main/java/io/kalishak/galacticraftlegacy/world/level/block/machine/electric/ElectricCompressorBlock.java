/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.level.block.machine.electric;

import io.kalishak.galacticraftlegacy.attachment.GalacticraftAttachments;
import io.kalishak.galacticraftlegacy.world.level.block.entity.GalacticraftBlockEntityTypes;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.AlloyCompressor;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.electric.ElectricCompressorBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.block.machine.CompressorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import org.jspecify.annotations.Nullable;

public class ElectricCompressorBlock extends CompressorBlock {
    public ElectricCompressorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new ElectricCompressorBlockEntity(blockPos, blockState);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);

            if (blockEntity instanceof AlloyCompressor compressor) {
                player.openMenu(compressor, data -> {
                    data.writeBlockPos(pos);

                    EnergyHandler energyHandler = level.getCapability(Capabilities.Energy.BLOCK, pos, blockEntity.getBlockState(), blockEntity, null);
                    if (energyHandler != null) {
                        blockEntity.setData(GalacticraftAttachments.SYNC_ENERGY_STORAGE, energyHandler.getAmountAsInt());
                    }
                });
            }
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
        return level instanceof ServerLevel serverLevel
                ? createTickerHelper(type, GalacticraftBlockEntityTypes.ELECTRIC_COMPRESSOR.get(), (_, pos, state, blockEntity) -> ElectricCompressorBlockEntity.serverTick(serverLevel, pos, state, blockEntity))
                : null;
    }
}
