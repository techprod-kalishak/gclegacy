/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.references;

import io.kalishak.galacticraftlegacy.Galacticraft;
import io.kalishak.galacticraftlegacy.config.values.EnergyUnit;
import io.kalishak.galacticraftlegacy.world.item.component.ItemAccessEnergyUtils;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class Constants {
    public static final double RADIANS_TO_DEGREES = 180.0D / Math.PI;

    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(Galacticraft.MODID, name);
    }

    public static Identifier texture(String name) {
        return id("textures/" + name);
    }

    public static <R> ResourceKey<R> key(ResourceKey<? extends Registry<R>> registryKey, String name) {
        return ResourceKey.create(registryKey, id(name));
    }

    public static <R, T> ResourceKey<T> castKey(ResourceKey<R> original, ResourceKey<? extends Registry<T>> targetRegistry) {
        return ResourceKey.create(targetRegistry, original.identifier());
    }

    public static <R> String translatable(ResourceKey<R> resourceKey, String suffix) {
        return resourceKey.identifier().toLanguageKey(resourceKey.registry().getPath(), suffix);
    }

    public static <T> Supplier<T> ifClient(@Nullable Level level, Supplier<T> clientValue, T defaultValue) {
        if (level != null && level.isClientSide()) {
            return clientValue;
        }

        return () -> defaultValue;
    }

    public static int calculateUnit(int amount, Supplier<EnergyUnit> unitSupplier) {
        return unitSupplier.get().calculate(amount);
    }

    public static void energy(int stored, int capacity, Supplier<EnergyUnit> unitSupplier, Consumer<Component> tooltipAdder) {
        tooltipAdder.accept(energy(stored, capacity, unitSupplier));
    }

    public static Component energy(int stored, int capacity, Supplier<EnergyUnit> unitSupplier) {
        int scaledStored = unitSupplier.get().calculate(stored);
        int scaledCapacity = unitSupplier.get().calculate(capacity);

        return GalacticraftComponents.TOOLTIP_BATTERY.translated()
                .append(Component.literal(" " + scaledStored + "/" + scaledCapacity + " " + unitSupplier.get().getUnit())
                        .withStyle(Style.EMPTY.withColor(ItemAccessEnergyUtils.colorFromStorage(stored, capacity))));
    }

    public static Component fluid(FluidStack fluidStack, int capacity) {
        if (fluidStack.isEmpty()) {
            return GalacticraftComponents.TOOLTIP_EMPTY_TANK.translated();
        }

        float perc = Math.clamp((float) fluidStack.amount() / capacity, 0.0F, 100.0F);

        return Component.translatable(fluidStack.getDescriptionId())
                .append(GalacticraftComponents.TOOLTIP_TANK.translatedArg(String.format("%.1f", perc)));
    }
}
