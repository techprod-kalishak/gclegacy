package io.kalishak.galacticraftlegacy.client.gui.screens.inventory.machine;

import io.kalishak.galacticraftlegacy.attachment.GalacticraftAttachments;
import io.kalishak.galacticraftlegacy.client.GalacticraftClient;
import io.kalishak.galacticraftlegacy.client.gui.screens.inventory.FluidTankScreen;
import io.kalishak.galacticraftlegacy.network.payload.ToggleTerraformerButtonPayload;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.references.GalacticraftComponents;
import io.kalishak.galacticraftlegacy.world.inventory.machine.TerraformerMenu;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.status.MachineStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.fluids.FluidStack;

public class TerraformerScreen extends AbstractContainerScreen<TerraformerMenu> implements FluidTankScreen {
    private static final Identifier TEXTURES = Constants.id("textures/gui/container/terraformer.png");

    public TerraformerScreen(TerraformerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 237);
    }

    @Override
    protected void init() {
        super.init();

        boolean enabledTrees = !this.menu.getTerraformer().areTreesDisabled();
        AbstractButton toggleTreesButton = Button.builder(GalacticraftComponents.TERRAFORMER_TREES_BUTTON.translated(enabledTrees), button -> {
            ClientPacketDistributor.sendToServer(new ToggleTerraformerButtonPayload(this.menu.getTerraformer().getBlockPos(), ToggleTerraformerButtonPayload.ToggleType.TREES));
            button.setMessage(GalacticraftComponents.TERRAFORMER_TREES_BUTTON.translated(this.menu.getTerraformer().areTreesDisabled()));
            button.setFocused(false);
        }).bounds(this.leftPos + 98, this.topPos + 85, 72, 20).createNarration(_ -> GalacticraftComponents.TERRAFORMER_TREES_BUTTON.translated(enabledTrees)).build();

        boolean enabledGrass = !this.menu.getTerraformer().isGrassDisabled();
        AbstractButton toggleGrassButton = Button.builder(GalacticraftComponents.TERRAFORMER_GRASS_BUTTON.translated(enabledGrass), button -> {
            ClientPacketDistributor.sendToServer(new ToggleTerraformerButtonPayload(this.menu.getTerraformer().getBlockPos(), ToggleTerraformerButtonPayload.ToggleType.GRASS));
            button.setMessage(GalacticraftComponents.TERRAFORMER_GRASS_BUTTON.translated(this.menu.getTerraformer().isGrassDisabled()));
            button.setFocused(false);
        }).bounds(this.leftPos + 98, this.topPos + 109, 72, 20).createNarration(_ -> GalacticraftComponents.TERRAFORMER_GRASS_BUTTON.translated(enabledGrass)).build();

        boolean isBubbleVisible = this.menu.getTerraformer().isBubbleVisible();
        Checkbox toggleRenderBubble = Checkbox.builder(GalacticraftComponents.TERRAFORMER_BUBBLE_BUTTON.translated(isBubbleVisible), this.font)
                .pos(this.leftPos + 85, this.topPos + 132).onValueChange((checkbox, _) -> {
                    ClientPacketDistributor.sendToServer(new ToggleTerraformerButtonPayload(this.menu.getTerraformer().getBlockPos(), ToggleTerraformerButtonPayload.ToggleType.BUBBLE));
                    checkbox.setMessage(GalacticraftComponents.TERRAFORMER_BUBBLE_BUTTON.translated(!this.menu.getTerraformer().isBubbleVisible()));
                }).build();

        addRenderableWidget(toggleTreesButton);
        addRenderableWidget(toggleGrassButton);
        addRenderableWidget(toggleRenderBubble);
    }

    @Override
    protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
        try {
            slot.getItem();
        } catch (IndexOutOfBoundsException e) {
            GalacticraftClient.LOGGER.error("There was an issue while rendering slots", e);

            Minecraft.getInstance().player.closeContainer();
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);

        int i = this.leftPos;
        int j = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURES, i, j, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        extractSprites(graphics, i, j, this.menu.getEnergyCapacity());

        graphics.fakeItem(Items.WATER_BUCKET.getDefaultInstance(), 7 + i, 20 + j);
        graphics.fakeItem(Items.BONE_MEAL.getDefaultInstance(), 7 + i, 64 + j);
        graphics.fakeItem(Items.OAK_SAPLING.getDefaultInstance(), 7 + i, 87 + j);
        graphics.fakeItem(Items.WHEAT_SEEDS.getDefaultInstance(), 7 + i, 111 + j);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
        super.extractLabels(graphics, xm, ym);
        MachineStatus status = this.menu.getTerraformer().getMachineStatus();
        graphics.text(this.font, status.getDescription(), 105, 24, status.getColor());
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        extractBatterySlotTooltip(graphics, this.font, this.hoveredSlot, 1, mouseX, mouseY);
        extractEnergyBarTooltip(graphics, this.font, this::isHovering, this.menu.getEnergyCapacity(), mouseX, mouseY);
        extractTankTooltip(graphics, this.font, this::isHovering, mouseX, mouseY);
    }

    @Override
    public FluidStack getFluidStack() {
        return this.menu.getTerraformer().getData(GalacticraftAttachments.SYNC_SINGLE_FLUID);
    }

    @Override
    public int getFluidCapacity() {
        return this.menu.getTerraformer().getProperties().getTankCapacity();
    }

    @Override
    public int getEnergyStored() {
        return this.menu.getTerraformer().getData(GalacticraftAttachments.SYNC_ENERGY_STORAGE);
    }

    @Override
    public float getEnergyProgress() {
        int stored = getEnergyStored();

        return stored != 0 ? Math.clamp((float) stored / this.menu.getEnergyCapacity(), 0.0F, 1.0F) : 0.0F;
    }

    @Override
    public Bounds getEnergyBarBounds() {
        return new Bounds(45, 48);
    }

    @Override
    public Bounds getTankBounds() {
        return new Bounds(56, 18);
    }
}
