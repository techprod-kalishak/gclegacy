/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.electric;

import io.kalishak.galacticraftlegacy.attachment.GalacticraftAttachments;
import io.kalishak.galacticraftlegacy.component.GalacticraftDataComponents;
import io.kalishak.galacticraftlegacy.transfer.node.NodeNetwork;
import io.kalishak.galacticraftlegacy.world.level.block.entity.BaseItemStorageBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.AbstractFluidMachineBlockEntity;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.MachineInstance;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.status.MachineStatus;
import io.kalishak.galacticraftlegacy.world.level.block.entity.wire.network.NetworkType;
import io.kalishak.galacticraftlegacy.world.level.block.entity.wire.network.TransmitterBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public abstract class AbstractMachineBlockEntity extends BaseItemStorageBlockEntity implements TransmitterBlockEntity, MachineInstance {
    protected final SimpleEnergyHandler capacitor = new SimpleEnergyHandler(getProperties().getEnergyCapacity(), getProperties().getEnergyInsertionRate(), getProperties().getEnergyExtractionRate()) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            AbstractMachineBlockEntity.this.onCapacitorChange(previousAmount);
            AbstractMachineBlockEntity.this.setChanged();
        }
    };

    protected AbstractMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    protected static <M extends AbstractMachineBlockEntity> void registerItemCapability(BlockEntityType<M> type, RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                type,
                (entity, _) -> entity.items
        );
    }

    protected static <M extends AbstractMachineBlockEntity> void registerEnergyCapability(BlockEntityType<M> type, RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.Energy.BLOCK,
                type,
                (machine, _) -> machine.capacitor
        );
    }

    protected static <M extends AbstractMachineBlockEntity> void extractBattery(M machine) {
        ItemStack battery = machine.getItem(machine.getProperties().getBatterySlotIndex());

        if (!battery.isEmpty()) {
            EnergyHandler itemCapacitor = battery.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(battery));

            if (itemCapacitor != null && itemCapacitor.getAmountAsInt() > 0) {
                int toMove = Math.min(itemCapacitor.getAmountAsInt(), machine.getProperties().getEnergyInsertionRate());

                try (Transaction childTx = Transaction.open(null)) {
                    if (EnergyHandlerUtil.move(itemCapacitor, machine.capacitor, toMove, childTx) > 0) {
                        childTx.commit();
                    }
                }
            }
        }

    }

    protected static <M extends AbstractMachineBlockEntity> void chargeBattery(M machine) {
        ItemStack battery = machine.getItem(machine.getProperties().getBatterySlotIndex());

        if (!battery.isEmpty()) {
            EnergyHandler itemCapacitor = battery.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(battery));

            if (itemCapacitor != null && itemCapacitor.getAmountAsInt() > 0) {
                int toMove = Math.min(machine.capacitor.getAmountAsInt(), machine.getProperties().getEnergyInsertionRate());

                try (Transaction childTx = Transaction.open(null)) {
                    if (EnergyHandlerUtil.move(machine.capacitor, itemCapacitor, toMove, childTx) > 0) {
                        childTx.commit();
                    }
                }
            }
        }

    }

    /**
     * Checks whether all ingredients can be considered a recipe
     * @param machine producer
     * @param ingredientSlotStart inclusive slot index
     * @param ingredientSlotEnd exclusive slot index
     * @return true if all the slots are filled
     */
    protected static boolean hasRequiredIngredients(AbstractMachineBlockEntity machine, int ingredientSlotStart, int ingredientSlotEnd) {
        return machine.items.copyToList().subList(ingredientSlotStart, ingredientSlotEnd).stream().noneMatch(ItemStack::isEmpty);
    }

    protected static boolean hasRequiredIngredients(NonNullList<ItemStack> items, int ingredientSlotStart, int ingredientSlotEnd) {
        for (int i = ingredientSlotStart; i < ingredientSlotEnd; i++) {
            if (items.get(i).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    protected static void extractIngredients(NonNullList<ItemStack> items, int startSlot, int endSlot) {
        for (int i = startSlot; i <= endSlot; i++) {
            ItemStack stack = items.get(i).copy();
            stack.shrink(1);
            items.set(i, stack);
        }
    }

    protected static NodeNetwork getNetwork(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockEntity blockEntity = level.getBlockEntity(pos.relative(direction));

            if (blockEntity instanceof TransmitterBlockEntity t) {
                return t.getNetwork(direction);
            }
        }

        return null;
    }

    /**
     * @param machineStatus new status
     * @return whether status was changed
     */
    protected boolean setMachineStatus(MachineStatus machineStatus) {
        MachineStatus current = getMachineStatus();

        if (!current.equals(machineStatus)) {
            setData(GalacticraftAttachments.MACHINE_STATUS, machineStatus);
            setChanged();

            return true;
        }

        return false;
    }

    public MachineStatus getMachineStatus() {
        return getData(GalacticraftAttachments.MACHINE_STATUS);
    }

    protected boolean hasEnergyToOperate() {
        return this.capacitor.getAmountAsInt() > getProperties().getEnergyExtractionRate();
    }

    @Override
    protected int getSize() {
        return getProperties().getInventorySize();
    }

    public void onCapacitorChange(int previousAmount) {
        setData(GalacticraftAttachments.SYNC_ENERGY_STORAGE, this.capacitor.getAmountAsInt());
    }

    @Override
    public void updateNeighbouringTransmitters(Level level, BlockPos pos) {

    }

    @Override
    public boolean hasNetwork() {
        if (this.level == null) return false;

        NodeNetwork network = getNetwork(this.level, this.worldPosition);
        return network != null;
    }

    @Override
    public void addNetwork(NodeNetwork network) {
        network.addTransmitter(this);
    }

    @Override
    public void updateNetwork() {

    }

    @Override
    public void onNetworkUpdate() {

    }

    @Override
    public NodeNetwork getNetwork(@Nullable Direction side) {
        assert this.level != null;
        return getNetwork(this.level, this.worldPosition);
    }

    @Override
    public boolean canConnect(Direction direction, NetworkType networkType) {
        return switch (networkType) {
            case POWER -> direction == Direction.EAST;
            case FLUID -> this instanceof AbstractFluidMachineBlockEntity && direction == Direction.DOWN;
            default -> false;
        };
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.capacitor.deserialize(input);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        this.capacitor.serialize(output);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.capacitor.set(components.getOrDefault(GalacticraftDataComponents.STORED_ENERGY, 0));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(GalacticraftDataComponents.STORED_ENERGY, this.capacitor.getAmountAsInt());
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public @NonNull CompoundTag getUpdateTag(HolderLookup.@NonNull Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
