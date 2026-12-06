package io.kalishak.galacticraftlegacy.world.item.crafting.ingredient;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.kalishak.galacticraftlegacy.component.GalacticraftDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

import java.util.stream.Stream;

public class ContainsFluidIngredient implements ICustomIngredient {
    public static final MapCodec<ContainsFluidIngredient> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Item.CODEC.fieldOf("item").forGetter(x -> x.container),
            BuiltInRegistries.FLUID.holderByNameCodec().fieldOf("fluid").forGetter(x -> x.fluid),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("fluid_amount", 1000).forGetter(x -> x.fluidAmount)
    ).apply(i, ContainsFluidIngredient::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ContainsFluidIngredient> STREAM_CODEC = StreamCodec.composite(
            Item.STREAM_CODEC, x -> x.container,
            ByteBufCodecs.holderRegistry(Registries.FLUID), x -> x.fluid,
            ByteBufCodecs.INT, x -> x.fluidAmount,
            ContainsFluidIngredient::new
    );

    private final Holder<Item> container;
    private final Holder<Fluid> fluid;
    private final int fluidAmount;

    public ContainsFluidIngredient(Holder<Item> container, Holder<Fluid> fluid, int fluidAmount) {
        this.container = container;
        this.fluid = fluid;
        this.fluidAmount = fluidAmount;
    }

    @Override
    public boolean test(ItemStack stack) {
        SimpleFluidContent content = stack.get(GalacticraftDataComponents.FLUID_TANK);

        if (content != null && content.is(this.fluid)) {
            return content.getAmount() == this.fluidAmount;
        }

        return false;
    }

    @Override
    public Stream<Holder<Item>> items() {
        return Stream.of(this.container);
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return GalacticraftIngredientTypes.CONTAINS_FLUID.get();
    }

    @Override
    public SlotDisplay display() {
        FluidStack fluidStack = new FluidStack(this.fluid, this.fluidAmount);
        DataComponentPatch.Builder patch = DataComponentPatch.builder().set(GalacticraftDataComponents.FLUID_TANK.get(), SimpleFluidContent.copyOf(fluidStack));
        ItemStackTemplate stack = new ItemStackTemplate(this.container, patch.build());

        return new SlotDisplay.ItemStackSlotDisplay(stack);
    }
}
