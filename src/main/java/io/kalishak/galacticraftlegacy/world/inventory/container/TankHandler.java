/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.inventory.container;

import net.neoforged.neoforge.fluids.FluidStack;

public interface TankHandler {
    void setFluid(int index, FluidStack fluidStack);

    default void onTankChange(int index, FluidStack previousContents) {

    }

    default boolean isFluidValid(FluidStack fluidStack) {
        return true;
    }
}
