/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.neoforged.neoforge.common.Tags;
import org.jspecify.annotations.Nullable;

public class TerraformableRotatedBlock extends TerraformableBlock {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;

    public TerraformableRotatedBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(TERRAFORMABLE, true).setValue(AXIS, Direction.Axis.Y));
    }

    @Override
    public @Nullable BlockState getTerraformedBlock(BlockGetter level, BlockPos blockPos, RandomSource random) {
        return level.getBlockState(blockPos.above()).is(Tags.BlockItems.GLASS_BLOCKS.block()) ? Blocks.DIRT.defaultBlockState() : null;
    }

    @Override
    public BlockState rotate(BlockState state, LevelAccessor level, BlockPos pos, Rotation direction) {
        return RotatedPillarBlock.rotatePillar(state, direction);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TERRAFORMABLE, AXIS);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(TERRAFORMABLE, false).setValue(AXIS, context.getClickedFace().getAxis());
    }
}
