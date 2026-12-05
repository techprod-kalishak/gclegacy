/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.level.block;

import io.kalishak.galacticraftlegacy.data.datamap.GalacticraftDataMaps;
import io.kalishak.galacticraftlegacy.data.datamap.Terraformable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jspecify.annotations.Nullable;

public interface EarthTurnableBlock {
    BooleanProperty TERRAFORMABLE = BooleanProperty.create("terraformable");

    @Nullable BlockState getTerraformedBlock(BlockGetter level, BlockPos blockPos, RandomSource random);

    static boolean adjacentToOrNearWater(BlockGetter level, BlockPos blockPos) {
        for (Direction face : Direction.values()) {
            BlockState nextTo = level.getBlockState(blockPos.relative(face));

            if (nextTo.getBlock() instanceof SimpleWaterloggedBlock) {
                return nextTo.getValue(BlockStateProperties.WATERLOGGED);
            } else if (level.getFluidState(blockPos).is(FluidTags.WATER)) {
                return true;
            }
        }

        return false;
    }

    static @Nullable BlockState getTerraformedBlock(BlockGetter level, BlockPos blockPos, BlockState blockState, RandomSource random) {
        if (blockState.getBlock() instanceof EarthTurnableBlock earthTurnableBlock) {
            return blockState.getValue(EarthTurnableBlock.TERRAFORMABLE) ? earthTurnableBlock.getTerraformedBlock(level, blockPos, random) : null;
        }

        Terraformable terraformable = blockState.typeHolder().getData(GalacticraftDataMaps.TERRAFORMABLE);

        if (terraformable == null) {
            return null;
        }

        return terraformable.terraformedState();
    }
}
