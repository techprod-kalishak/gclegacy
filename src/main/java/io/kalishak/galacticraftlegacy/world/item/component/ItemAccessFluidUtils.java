/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.item.component;

import io.kalishak.galacticraftlegacy.references.GalacticraftComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipProvider;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.InfiniteResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public interface ItemAccessFluidUtils extends TooltipProvider {
    static void addTooltip(@NonNull ResourceHandler<FluidResource> resourceHandler, Consumer<Component> consumer) {
        if (resourceHandler instanceof InfiniteResourceHandler<FluidResource>) {
            GalacticraftComponents.infinite(consumer);
        } else if (resourceHandler.getResource(0).isEmpty()) {
            consumer.accept(GalacticraftComponents.TOOLTIP_EMPTY_TANK.translated());
        } else {
            FluidStack fluidStack = FluidUtil.getStack(resourceHandler, 0);
            consumer.accept(Component.translatable(fluidStack.getDescriptionId()).append(": " + fluidStack.getAmount() + "mB").withStyle(ChatFormatting.GRAY));
        }
    }

    static boolean hasFluidHandler(ItemStack stack) {
        return stack.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forStack(stack)) != null;
    }

    static boolean hasFluid(ItemStack stack, FluidStack fluid) {
        if (fluid.isEmpty()) {
            throw new IllegalArgumentException("Provided FluidStack=" + fluid + " is empty");
        }

        ResourceHandler<FluidResource> handler = stack.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forStack(stack));

        return handler != null && ResourceHandlerUtil.contains(handler, FluidResource.of(fluid));
    }
}
