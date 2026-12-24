/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.item;

import io.kalishak.galacticraftlegacy.world.entity.vehicle.rocket.TieredRocket;
import io.kalishak.galacticraftlegacy.world.level.block.AbstractPadBlock;
import io.kalishak.galacticraftlegacy.world.level.block.PadState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.NonNull;

import java.util.function.Supplier;

public class VehicleItem extends Item {
    protected final Supplier<EntityType<?>> entityTypeSupplier;
    protected final Holder<Block> placedOn;

    public VehicleItem(Supplier<EntityType<?>> entityTypeSupplier, Holder<Block> placedOn, Item.Properties properties) {
        super(properties);
        this.entityTypeSupplier = entityTypeSupplier;
        this.placedOn = placedOn;
    }

    @Override
    public @NonNull InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        Direction clickedFace = context.getClickedFace();
        BlockState state = level.getBlockState(clickedPos);
        Player player = context.getPlayer();
        ItemStack itemInHand = context.getItemInHand();

        if (player == null || !mayPlace(player, clickedFace, itemInHand, clickedPos, state)) {
            return InteractionResult.FAIL;
        }

        VehicleEntity vehicle =  TieredRocket.create(this.entityTypeSupplier.get(), level, EntitySpawnReason.SPAWN_ITEM_USE, clickedPos, player, itemInHand);

        if (vehicle != null) {
            if (!level.isClientSide()) {
                level.gameEvent(player, GameEvent.ENTITY_PLACE, clickedPos);
                level.addFreshEntity(vehicle);
            }

            itemInHand.shrink(1);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.CONSUME;
    }

    protected boolean mayPlace(Player player, Direction direction, ItemStack itemStack, BlockPos blockPos, BlockState state) {
        if (direction != Direction.UP) {
            return false;
        }

        if (state.is(this.placedOn)) {
            if (state.hasProperty(AbstractPadBlock.PAD_STATE)) {
                PadState padState = state.getValue(AbstractPadBlock.PAD_STATE);

                if (padState == PadState.CENTER) {
                    if (state.hasProperty(BlockStateProperties.OCCUPIED) && !state.getValue(BlockStateProperties.OCCUPIED)) {
                        return player.mayUseItemAt(blockPos, direction, itemStack);
                    }
                }
            }
        }

        return false;
    }
}
