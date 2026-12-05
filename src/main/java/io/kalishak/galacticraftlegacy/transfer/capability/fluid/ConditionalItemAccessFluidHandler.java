package io.kalishak.galacticraftlegacy.transfer.capability.fluid;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.ItemAccessFluidHandler;

public class ConditionalItemAccessFluidHandler extends ItemAccessFluidHandler {
    private final TagKey<Fluid> validFluids;

    public ConditionalItemAccessFluidHandler(ItemAccess itemAccess, DataComponentType<SimpleFluidContent> component, int capacity, TagKey<Fluid> validFluids) {
        super(itemAccess, component, capacity);
        this.validFluids = validFluids;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return resource.is(this.validFluids) && super.isValid(index, resource);
    }
}
