/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.client.gui.screens.inventory.machine;

import io.kalishak.galacticraftlegacy.attachment.GalacticraftAttachments;
import io.kalishak.galacticraftlegacy.client.gui.screens.inventory.FluidTankScreen;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.world.inventory.machine.OxygenCollectorMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.fluids.FluidStack;

public class OxygenCollectorScreen extends AbstractContainerScreen<OxygenCollectorMenu> implements FluidTankScreen {
    public static final Identifier TEXTURES = Constants.id("textures/gui/container/oxygen_collector.png");

    public OxygenCollectorScreen(OxygenCollectorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 180);
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        int i = this.leftPos;
        int j = this.topPos;
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURES, i, j, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        extractSprites(guiGraphics, i, j, this.menu.getEnergyCapacity());
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        super.extractTooltip(guiGraphics, mouseX, mouseY);
        extractBatterySlotTooltip(guiGraphics, this.font, this.hoveredSlot, 0, mouseX, mouseY);
        extractEnergyBarTooltip(guiGraphics, this.font, this::isHovering, this.menu.getEnergyCapacity(), mouseX, mouseY);
    }

    @Override
    public int getEnergyStored() {
        return getMenu().getMachine().getData(GalacticraftAttachments.SYNC_ENERGY_STORAGE);
    }

    @Override
    public float getEnergyProgress() {
        return 0;
    }

    @Override
    public FluidStack getFluidStack() {
        return getMenu().getMachine().getData(GalacticraftAttachments.SYNC_SINGLE_FLUID);
    }

    @Override
    public int getFluidCapacity() {
        return getMenu().getTankCapacity();
    }

    @Override
    public Bounds getEnergyBarBounds() {
        return new Bounds(113, 33);
    }

    @Override
    public Bounds getEnergyIndicatorBounds() {
        return new Bounds(100, 33);
    }

    @Override
    public Bounds getTankBounds() {
        return new Bounds(113, 20);
    }

    @Override
    public Bounds getTankIndicatorBounds() {
        return new Bounds(101, 20);
    }
}
