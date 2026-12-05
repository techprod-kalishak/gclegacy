/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.jspecify.annotations.Nullable;

public class TerraformableBlock extends Block implements EarthTurnableBlock {
    public TerraformableBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(TERRAFORMABLE, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TERRAFORMABLE);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(TERRAFORMABLE, false);
    }

    @Override
    public @Nullable BlockState getTerraformedBlock(BlockGetter level, BlockPos blockPos, RandomSource random) {
        if (EarthTurnableBlock.adjacentToOrNearWater(level, blockPos)) {
            return Blocks.GRASS_BLOCK.defaultBlockState();
        }

        return Blocks.DIRT.defaultBlockState();
    }
}
