package io.kalishak.galacticraftlegacy.world.level.block.entity.machine;

import io.kalishak.galacticraftlegacy.attachment.GalacticraftAttachments;
import io.kalishak.galacticraftlegacy.transfer.ResourcefulHelper;
import io.kalishak.galacticraftlegacy.world.inventory.container.TankHandler;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.electric.AbstractMachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import org.jspecify.annotations.NonNull;

public abstract class AbstractFluidMachineBlockEntity extends AbstractMachineBlockEntity implements TankHandler {
    protected final FluidStacksResourceHandler tanks = new FluidStacksResourceHandler(getTankCount(), getTankCapacity()) {
        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            AbstractFluidMachineBlockEntity.this.onTankChange(index, previousContents);
            AbstractFluidMachineBlockEntity.this.setChanged();
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            return AbstractFluidMachineBlockEntity.this.isFluidValid(resource.toStack(1000));
        }
    };

    protected AbstractFluidMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    protected static <M extends AbstractFluidMachineBlockEntity> void registerFluidCapability(BlockEntityType<M> type, RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.Fluid.BLOCK,
                type,
                (machine, _) -> machine.tanks
        );
    }

    protected int getTankCount() {
        return getProperties().getTankCount();
    }

    protected int getTankCapacity() {
        return getProperties().getTankCapacity();
    }

    @Override
    public void setFluid(int index, FluidStack fluidStack) {
        this.tanks.set(index, FluidResource.of(fluidStack), fluidStack.getAmount());
    }

    @Override
    public void onTankChange(int index, FluidStack previousContents) {
        FluidStack stored = FluidUtil.getStack(this.tanks, index);

        if (!FluidStack.isSameFluidSameComponents(stored, previousContents)) {
            getExistingData(GalacticraftAttachments.SYNC_FLUIDS).ifPresentOrElse(fluidBuffer -> {
                fluidBuffer.set(index, stored);
            }, () -> {
                setData(GalacticraftAttachments.SYNC_FLUIDS, ResourcefulHelper.nonNullList(this.tanks, FluidStack.EMPTY, FluidResource::toStack));
            });
        }
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        this.tanks.deserialize(input);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        this.tanks.serialize(output);
    }

    @Override
    protected void applyImplicitComponents(@NonNull DataComponentGetter components) {
        super.applyImplicitComponents(components);
        ResourcefulHelper.applyTankComponent(components, this.tanks::set);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.@NonNull Builder components) {
        super.collectImplicitComponents(components);
        ResourcefulHelper.collectTankComponent(components, this.tanks);
    }
}
