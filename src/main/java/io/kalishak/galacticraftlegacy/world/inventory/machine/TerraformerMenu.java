package io.kalishak.galacticraftlegacy.world.inventory.machine;

import io.kalishak.galacticraftlegacy.Galacticraft;
import io.kalishak.galacticraftlegacy.transfer.ResourcefulHelper;
import io.kalishak.galacticraftlegacy.world.inventory.GalacticraftMenuType;
import io.kalishak.galacticraftlegacy.world.inventory.container.CapacitorMenu;
import io.kalishak.galacticraftlegacy.world.inventory.container.TankMenu;
import io.kalishak.galacticraftlegacy.world.inventory.slot.CapabilityHandlerSlot;
import io.kalishak.galacticraftlegacy.world.inventory.slot.ConditionalHandlerSlot;
import io.kalishak.galacticraftlegacy.world.item.component.ItemAccessEnergyUtils;
import io.kalishak.galacticraftlegacy.world.item.component.ItemAccessFluidUtils;
import io.kalishak.galacticraftlegacy.world.level.block.entity.GalacticraftBlockEntityTypes;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.TerraformerBlockEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;

import java.util.function.Predicate;

public class TerraformerMenu extends AbstractContainerMenu implements CapacitorMenu, TankMenu {
    private final TerraformerBlockEntity terraformer;

    public TerraformerMenu(int containerId, Inventory playerInventory, TerraformerBlockEntity terraformer) {
        super(GalacticraftMenuType.TERRAFORMER.get(), containerId);
        this.terraformer = terraformer;
        printContents(terraformer.getResourceHandler());
//      y this pieceofshit thinks THERE IS ONLY 1 SLOT THERE FFS
//      Nah f this
        addSlot(new CapabilityHandlerSlot<>(terraformer.getResourceHandler(), this.terraformer::setItem, Capabilities.Fluid.ITEM, 0, 25, 19));
        addSlot(new CapabilityHandlerSlot<>(terraformer.getResourceHandler(), this.terraformer::setItem, Capabilities.Energy.ITEM, 1, 25, 39));
        addConditionalSlots(terraformer.getResourceHandler(), this.terraformer::setItem, 0, item -> item.is(Tags.Items.FERTILIZERS));
        addConditionalSlots(terraformer.getResourceHandler(), this.terraformer::setItem, 1, item -> item.is(ItemTags.SAPLINGS));
        addConditionalSlots(terraformer.getResourceHandler(), this.terraformer::setItem, 2, item -> item.is(Tags.Items.SEEDS_WHEAT));

        addStandardInventorySlots(playerInventory, 8, 155);
    }

    private static void printContents(ResourceHandler<ItemResource> resourceResourceHandler) {
        Galacticraft.LOGGER.debug("Handler: {}", resourceResourceHandler);
        for (int i = 0; i < resourceResourceHandler.size(); i++) {
            Galacticraft.LOGGER.debug("Item {} is int slot {}", ItemUtil.getStack(resourceResourceHandler, i), i);
        }
    }

    public TerraformerMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf data) {
        this(containerId, playerInventory, ResourcefulHelper.readBlockEntity(GalacticraftBlockEntityTypes.TERRAFORMER.get(), playerInventory.player.level(), data));
    }

    private void addConditionalSlots(ResourceHandler<ItemResource> handler, IndexModifier<ItemResource> setter, int baseIndex, Predicate<ItemStack> condition) {
        for (int x = 0; x < 4; x++) {
            addSlot(new ConditionalHandlerSlot(
                    handler,
                    setter,
                    condition,
                    x + baseIndex * 4 + 2,
                    25 + x * 18,
                    63 + baseIndex * 24
            ));
        }
    }

    @Override
    public int getEnergyCapacity() {
        return this.terraformer.getProperties().getEnergyCapacity();
    }

    @Override
    public int getTankCapacity() {
        return this.terraformer.getProperties().getTankCapacity();
    }

    public TerraformerBlockEntity getTerraformer() {
        return this.terraformer;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack returnedStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        int size = this.slots.size();

        if (slot.hasItem()) {
            ItemStack stackInSlot = slot.getItem();
            returnedStack = stackInSlot.copy();

            if (slotIndex < size - 36) {
                if (!moveItemStackTo(stackInSlot, size - 36, size, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (ItemAccessEnergyUtils.hasEnergyHandler(stackInSlot)) {
                    if (!moveItemStackTo(stackInSlot, 1, 2, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (ItemAccessFluidUtils.hasFluid(stackInSlot, new FluidStack(Fluids.WATER, 1))) {
                    if (!moveItemStackTo(stackInSlot, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (stackInSlot.is(Tags.Items.FERTILIZERS)) {
                    if (!moveItemStackTo(stackInSlot, 2, 6, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (getSlot(6).mayPlace(stackInSlot)) {
                    if (!moveItemStackTo(stackInSlot, 6, 10, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (stackInSlot.is(Tags.Items.SEEDS_WHEAT)) {
                    if (!moveItemStackTo(stackInSlot, 10, 14, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (slotIndex < size - 9) {
                    if (!moveItemStackTo(stackInSlot, size - 9, size, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!moveItemStackTo(stackInSlot, size - 36, size - 9, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (stackInSlot.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (stackInSlot.getCount() == returnedStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, stackInSlot);
        }

        return returnedStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this.terraformer, player);
    }
}
