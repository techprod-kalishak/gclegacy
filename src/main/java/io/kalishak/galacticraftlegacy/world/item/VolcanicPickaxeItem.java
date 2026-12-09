package io.kalishak.galacticraftlegacy.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

public class VolcanicPickaxeItem extends Item {
    public VolcanicPickaxeItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean mineBlock(ItemStack itemStack, Level level, BlockState state, BlockPos pos, LivingEntity owner) {
        boolean canMine = super.mineBlock(itemStack, level, state, pos, owner);

        if (!(owner instanceof Player player) || level.isClientSide()) {
            return canMine;
        }

        Tool tool = itemStack.get(DataComponents.TOOL);

        if (tool == null) {
            return false;
        }

        Direction direction = owner.getNearestViewDirection();

        for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
                if (i == 0 && j == 0) {
                    continue;
                }

                BlockPos targetPos = switch (direction.getAxis()) {
                    case X -> pos.offset(0, i, j);
                    case Y -> pos.offset(i, 0, j);
                    case Z -> pos.offset(i, j, 0);
                };

                BlockState targetState = level.getBlockState(targetPos);

                if (state.getDestroySpeed(level, pos) != 0.0F && tool.damagePerBlock() > 0) {
                    BreakBlockEvent event = new BreakBlockEvent(level, targetPos, state, player);
                    NeoForge.EVENT_BUS.post(event);

                    if (!event.isCanceled()) {
                        if (targetState.getBlock() instanceof GameMasterBlock && !player.canUseGameMasterBlocks()) {
                            continue;
                        }

                        BlockEntity entity = level.getBlockEntity(targetPos);
                        if (entity != null) {
                            entity.setRemoved();
                        }

                        boolean canDestroy = itemStack.canDestroyBlock(targetState, level, targetPos, player) && targetState.canHarvestBlock(level, targetPos, player);

                        if (!canDestroy) {
                            continue;
                        }

                        boolean isDestroyed = targetState.onDestroyedByPlayer(level, targetPos, player, itemStack, canDestroy, level.getFluidState(targetPos));

                        if (isDestroyed) {
                            itemStack.hurtAndBreak(tool.damagePerBlock(), owner, EquipmentSlot.MAINHAND);
                            Block.dropResources(targetState, level, targetPos, entity, player, itemStack);
                        }
                    }
                }

                if (itemStack.nextDamageWillBreak()) {
                    break;
                }
            }
        }

        return canMine;
    }
}
