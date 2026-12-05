/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.client.gui.screens.inventory;

import io.kalishak.galacticraftlegacy.config.ClientConfig;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.references.GalacticraftComponents;
import io.kalishak.galacticraftlegacy.world.inventory.slot.CapabilityHandlerSlot;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

public interface MachineScreen {
    Identifier ENERGY_BAR_SPRITE = Constants.id("container/power_bar");
    int ENERGY_BAR_WIDTH = 54;
    int ENERGY_BAR_HEIGHT = 7;
    Identifier ENERGY_INDICATOR_SPRITE = Constants.id("container/power_indicator");
    int ENERGY_INDICATOR_WIDTH = 11;
    int ENERGY_INDICATOR_HEIGHT = 10;

    int getEnergyStored();
    float getEnergyProgress();

    default Bounds getEnergyBarBounds() {
        return Bounds.ZERO;
    }

    default Bounds getEnergyIndicatorBounds() {
        return Bounds.ZERO;
    }

    default void extractSprites(GuiGraphicsExtractor graphics, int leftOffset, int topOffset, int energyCapacity) {
        if (getEnergyStored() > 0) {
            if (getEnergyIndicatorBounds() != Bounds.ZERO) {
                Bounds energyIndicator = offset(getEnergyIndicatorBounds(), leftOffset, topOffset);
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ENERGY_INDICATOR_SPRITE, ENERGY_INDICATOR_WIDTH, ENERGY_INDICATOR_HEIGHT, 0, 0, energyIndicator.x(), energyIndicator.y(), ENERGY_INDICATOR_WIDTH, ENERGY_INDICATOR_HEIGHT);
            }

            Bounds energyBar = offset(getEnergyBarBounds(), leftOffset, topOffset);
            int length = (int) Math.floor(getEnergyProgress() * ENERGY_BAR_WIDTH);
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ENERGY_BAR_SPRITE, ENERGY_BAR_WIDTH, ENERGY_BAR_HEIGHT, 0, 0, energyBar.x(), energyBar.y(), length, ENERGY_BAR_HEIGHT);
        }
    }

    default void extractBatterySlotTooltip(GuiGraphicsExtractor guiGraphics, Font font, @Nullable Slot hoveredSlot, int batterySlot, int mouseX, int mouseY) {
        if (hoveredSlot instanceof CapabilityHandlerSlot<?> && hoveredSlot.getSlotIndex() == batterySlot) {
            guiGraphics.setTooltipForNextFrame(font, GalacticraftComponents.TOOLTIP_BATTERY_SLOT.translated(), mouseX, mouseY);
        }
    }

    default void extractEnergyBarTooltip(GuiGraphicsExtractor graphics, Font font, HoverState hoverState, int energyCapacity, int mouseX, int mouseY) {
        boolean isHovered = hoverState.isHovering(getEnergyBarBounds().x(), getEnergyBarBounds().y(), ENERGY_BAR_WIDTH, ENERGY_BAR_HEIGHT, mouseX, mouseY);

        if (isHovered) {
            graphics.setTooltipForNextFrame(font, Constants.energy(getEnergyStored(), energyCapacity, ClientConfig.ENERGY_UNIT), mouseX, mouseY);
        }
    }

    static Bounds offset(Bounds bounds, int leftPos, int topPos) {
        return new Bounds(leftPos + bounds.x, topPos + bounds.y);
    }

    record Bounds(int x, int y) {
        public static final Bounds ZERO = new Bounds(0, 0);
    }

    @FunctionalInterface
    interface HoverState {
        boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY);
    }
}
