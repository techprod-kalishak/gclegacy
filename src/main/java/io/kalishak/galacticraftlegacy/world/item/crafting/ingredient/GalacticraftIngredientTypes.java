package io.kalishak.galacticraftlegacy.world.item.crafting.ingredient;

import io.kalishak.galacticraftlegacy.Galacticraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class GalacticraftIngredientTypes {
    private static final DeferredRegister<IngredientType<?>> REGISTRY = DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, Galacticraft.MODID);

    @SuppressWarnings("unused")
    public static final DeferredHolder<IngredientType<?>, IngredientType<ContainsFluidIngredient>> CONTAINS_FLUID = REGISTRY.register(
            "contains_fluid",
            () -> new IngredientType<>(ContainsFluidIngredient.MAP_CODEC, ContainsFluidIngredient.STREAM_CODEC)
    );

    public static void init(IEventBus bus) {
        REGISTRY.register(bus);
    }
}
