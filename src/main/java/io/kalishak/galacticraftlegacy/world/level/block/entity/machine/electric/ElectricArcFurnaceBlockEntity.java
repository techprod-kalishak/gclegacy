/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.electric;

import io.kalishak.galacticraftlegacy.world.inventory.machine.ElectricArcFurnaceMenu;
import io.kalishak.galacticraftlegacy.world.item.crafting.recipe.ArcHeatingRecipe;
import io.kalishak.galacticraftlegacy.world.item.crafting.recipe.GalacticraftRecipeType;
import io.kalishak.galacticraftlegacy.world.level.block.entity.GalacticraftBlockEntityTypes;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.MachineInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

public class ElectricArcFurnaceBlockEntity extends AbstractElectricFurnaceBlockEntity<ArcHeatingRecipe> {
    private static final Properties PROPERTIES = MachineInstance.Properties.of()
            .energyCapacity(50000)
            .energyExtractionRate(25)
            .energyInsertionRate(250)
            .inventorySize(4)
            .batterySlotIndex(SLOT_BATTERY)
            .inputSlot(SLOT_INPUT)
            .resultSlot(SLOT_RESULT)
            .resultSlotCount(2);
    public ElectricArcFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(GalacticraftBlockEntityTypes.ELECTRIC_ARC_FURNACE.get(), pos, state, GalacticraftRecipeType.ARC_HEATING.get());
    }

    public int[] getSlotsForFace(Direction direction) {
        if (direction == Direction.DOWN) {
            return SLOTS_FOR_DOUBLE_DOWN;
        }

        return direction == Direction.UP ? SLOTS_FOR_UP : SLOTS_FOR_SIDES;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, @NonNull Inventory playerInventory) {
        return new ElectricArcFurnaceMenu(containerId, playerInventory, this, this.dataAccess);
    }

    @Override
    public Properties getProperties() {
        return PROPERTIES;
    }
}
