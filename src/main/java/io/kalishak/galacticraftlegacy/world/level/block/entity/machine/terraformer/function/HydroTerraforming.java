package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

public record HydroTerraforming(HolderSet<Block> accepts, FluidStack requiredFluid) implements TerraformingFunction {
    public static final MapCodec<HydroTerraforming> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("accepts").forGetter(HydroTerraforming::accepts),
            FluidStack.MAP_CODEC.forGetter(HydroTerraforming::requiredFluid)
    ).apply(i, HydroTerraforming::new));

    @Override
    public ItemStack requiredItem() {
        return ItemStack.EMPTY;
    }

    @Override
    public WeightedList<BlockState> terraformResult() {
        return WeightedList.of(Blocks.WATER.defaultBlockState());
    }

    @Override
    public MapCodec<HydroTerraforming> mapCodec() {
        return MAP_CODEC;
    }
}
