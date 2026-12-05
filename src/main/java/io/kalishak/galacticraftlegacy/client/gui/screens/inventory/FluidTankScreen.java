/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.client.gui.screens.inventory;

import io.kalishak.galacticraftlegacy.references.Constants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.fluids.FluidStack;

public interface FluidTankScreen extends MachineScreen {
    Identifier OXYGEN_BAR_SPRITE = Constants.id("container/oxygen_bar");
    Identifier WATER_TANK_SPRITE = Constants.id("container/water_tank");
    Identifier OXYGEN_INDICATOR_SPRITE = Constants.id("container/oxygen_indicator");
    int FLUID_TANK_WIDTH = 39;
    int FLUID_TANK_HEIGHT = 26;
    int OXYGEN_INDICATOR_LENGTH = 10;

    default Bounds getTankBounds() {
        return Bounds.ZERO;
    }

    default Bounds getTankIndicatorBounds() {
        return Bounds.ZERO;
    }

    @Override
    default void extractSprites(GuiGraphicsExtractor graphics, int leftOffset, int topOffset, int energyCapacity) {
        MachineScreen.super.extractSprites(graphics,leftOffset,topOffset,energyCapacity);
        int amount = getFluidStack().getAmount();

        if (amount > 0) {
            extractOxygenIndicator(graphics, leftOffset, topOffset, amount);

            Bounds tankBounds = MachineScreen.offset(getTankBounds(), leftOffset, topOffset);
            int length = Mth.ceil(getFluidProgress() * tankBounds.y());
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, getTankSprite(), FLUID_TANK_WIDTH, FLUID_TANK_HEIGHT, 0, 0, tankBounds.x(), tankBounds.y(), FLUID_TANK_WIDTH, FLUID_TANK_HEIGHT - length);
        }
    }

    default void extractOxygenIndicator(GuiGraphicsExtractor graphics, int leftOffset, int topOffset, int fluidAmount) {
        if (useOxygenAsMainFluid() && fluidAmount > 0) {
            Bounds tankIndicator = MachineScreen.offset(getTankIndicatorBounds(), leftOffset, topOffset);
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, OXYGEN_INDICATOR_SPRITE, OXYGEN_INDICATOR_LENGTH, ENERGY_INDICATOR_HEIGHT, 0, 0, tankIndicator.x(), tankIndicator.y(), OXYGEN_INDICATOR_LENGTH, ENERGY_INDICATOR_HEIGHT);
        }
    }

    default void extractTankTooltip(GuiGraphicsExtractor graphics, Font font, HoverState hoverState, int mouseX, int mouseY) {
        boolean isHovered = hoverState.isHovering(getTankBounds().x(), getTankBounds().y(), FLUID_TANK_WIDTH, FLUID_TANK_HEIGHT, mouseX, mouseY);

        if (isHovered) {
            graphics.setTooltipForNextFrame(font, Constants.fluid(getFluidStack(), getFluidCapacity()), mouseX, mouseY);
        }
    }

    FluidStack getFluidStack();
    int getFluidCapacity();

    default boolean useOxygenAsMainFluid() {
        return getTankIndicatorBounds() != Bounds.ZERO;
    }

    default Identifier getTankSprite() {
        return useOxygenAsMainFluid() ? OXYGEN_BAR_SPRITE : WATER_TANK_SPRITE;
    }

    default float getFluidProgress() {
        int stored = getFluidStack().amount();

        return stored != 0 ? Math.clamp((float) stored / getFluidCapacity(), 0.0F, 1.0F) : 0.0F;
    }
}
