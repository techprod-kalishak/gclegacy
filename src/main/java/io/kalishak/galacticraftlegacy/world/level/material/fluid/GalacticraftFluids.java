/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.level.material.fluid;

import com.google.common.base.Suppliers;
import io.kalishak.galacticraftlegacy.Galacticraft;
import io.kalishak.galacticraftlegacy.references.GalacticraftFluidIds;
import io.kalishak.galacticraftlegacy.world.item.GalacticraftItems;
import io.kalishak.galacticraftlegacy.world.level.block.GalacticraftBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class GalacticraftFluids {
    private static final DeferredRegister<Fluid> REGISTRY = DeferredRegister.create(Registries.FLUID, Galacticraft.MODID);
    private static final Supplier<BaseFlowingFluid.Properties> OXYGEN_PROPERTIES = Suppliers.memoize(() -> new BaseFlowingFluid.Properties(
            GalacticraftFluidType.OXYGEN::value,
            GalacticraftFluids.OXYGEN::value,
            GalacticraftFluids.OXYGEN_FLOWING::value
    ));
    private static final Supplier<BaseFlowingFluid.Properties> LOX_PROPERTIES = Suppliers.memoize(() -> new BaseFlowingFluid.Properties(
            GalacticraftFluidType.LOX::value,
            GalacticraftFluids.LOX::value,
            GalacticraftFluids.LOX_FLOWING::value
    ));
    private static final Supplier<BaseFlowingFluid.Properties> OIL_PROPERTIES = Suppliers.memoize(() -> new BaseFlowingFluid.Properties(
            GalacticraftFluidType.OIL::value,
            GalacticraftFluids.OIL::value,
            GalacticraftFluids.OIL_FLOWING::value
    ).block(GalacticraftBlocks.OIL::value).bucket(GalacticraftItems.OIL_BUCKET::value));
    private static final Supplier<BaseFlowingFluid.Properties> FUEL_PROPERTIES = Suppliers.memoize(() -> new BaseFlowingFluid.Properties(
            GalacticraftFluidType.FUEL::value,
            GalacticraftFluids.FUEL::value,
            GalacticraftFluids.FUEL_FLOWING::value
    ).block(GalacticraftBlocks.FUEL::value).bucket(GalacticraftItems.FUEL_BUCKET::value));
    private static final Supplier<BaseFlowingFluid.Properties> BACTERIAL_SLUDGE_PROPERTIES = Suppliers.memoize(() -> new BaseFlowingFluid.Properties(
            GalacticraftFluidType.BACTERIAL_SLUDGE::value,
            GalacticraftFluids.BACTERIAL_SLUDGE::value,
            GalacticraftFluids.BACTERIAL_SLUDGE_FLOWING::value
    ).block(GalacticraftBlocks.BACTERIAL_SLUDGE::value).bucket(GalacticraftItems.BACTERIAL_SLUDGE_BUCKET::value));
    private static final Supplier<BaseFlowingFluid.Properties> SULFURIC_ACID_PROPERTIES = Suppliers.memoize(() -> new BaseFlowingFluid.Properties(
            GalacticraftFluidType.SULFURIC_ACID::value,
            GalacticraftFluids.SULFURIC_ACID::value,
            GalacticraftFluids.SULFURIC_ACID_FLOWING::value
    ).block(GalacticraftBlocks.SULFURIC_ACID::value).bucket(GalacticraftItems.SULFURIC_ACID_BUCKET::value));

    public static final DeferredHolder<Fluid, GaseousFluid.Source> OXYGEN = REGISTRY.register(GalacticraftFluidIds.OXYGEN.identifier().getPath(), () -> new GaseousFluid.Source(OXYGEN_PROPERTIES.get()));
    public static final DeferredHolder<Fluid, GaseousFluid.Flowing> OXYGEN_FLOWING = REGISTRY.register(GalacticraftFluidIds.FLOWING_OXYGEN.identifier().getPath(), () -> new GaseousFluid.Flowing(OXYGEN_PROPERTIES.get()));
    public static final DeferredHolder<Fluid, GaseousFluid.Source> LOX = REGISTRY.register(GalacticraftFluidIds.LOX.identifier().getPath(), () -> new GaseousFluid.Source(LOX_PROPERTIES.get()));
    public static final DeferredHolder<Fluid, GaseousFluid.Flowing> LOX_FLOWING = REGISTRY.register(GalacticraftFluidIds.LOX_FLOWING.identifier().getPath(), () -> new GaseousFluid.Flowing(LOX_PROPERTIES.get()));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> OIL = REGISTRY.register(GalacticraftFluidIds.OIL.identifier().getPath(), () -> new BaseFlowingFluid.Source(OIL_PROPERTIES.get()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> OIL_FLOWING = REGISTRY.register(GalacticraftFluidIds.FLOWING_OIL.identifier().getPath(), () -> new BaseFlowingFluid.Flowing(OIL_PROPERTIES.get()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> FUEL = REGISTRY.register(GalacticraftFluidIds.FUEL.identifier().getPath(), () -> new BaseFlowingFluid.Source(FUEL_PROPERTIES.get()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FUEL_FLOWING = REGISTRY.register(GalacticraftFluidIds.FLOWING_FUEL.identifier().getPath(), () -> new BaseFlowingFluid.Flowing(FUEL_PROPERTIES.get()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> BACTERIAL_SLUDGE = REGISTRY.register(GalacticraftFluidIds.BACTERIAL_SLUDGE.identifier().getPath(), () -> new BaseFlowingFluid.Source(BACTERIAL_SLUDGE_PROPERTIES.get()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> BACTERIAL_SLUDGE_FLOWING = REGISTRY.register(GalacticraftFluidIds.FLOWING_BACTERIAL_SLUDGE.identifier().getPath(), () -> new BaseFlowingFluid.Flowing(BACTERIAL_SLUDGE_PROPERTIES.get()));
    public static final DeferredHolder<Fluid, SulfuricAcidFluid.Source> SULFURIC_ACID = REGISTRY.register(GalacticraftFluidIds.SULFURIC_ACID.identifier().getPath(), () -> new SulfuricAcidFluid.Source(SULFURIC_ACID_PROPERTIES.get()));
    public static final DeferredHolder<Fluid, SulfuricAcidFluid.Flowing> SULFURIC_ACID_FLOWING = REGISTRY.register(GalacticraftFluidIds.FLOWING_SULFURIC_ACID.identifier().getPath(), () -> new SulfuricAcidFluid.Flowing(SULFURIC_ACID_PROPERTIES.get()));

    public static void init(IEventBus bus) {
        REGISTRY.register(bus);
    }
}
