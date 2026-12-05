package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

public record DirectTerraforming(HolderSet<Block> accepts, ItemStack requiredItem, FluidStack requiredFluid, WeightedList<BlockState> terraformResult) implements TerraformingFunction {
    public static final MapCodec<DirectTerraforming> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("accepts").forGetter(DirectTerraforming::accepts),
            ItemStack.OPTIONAL_CODEC.fieldOf("required_item").forGetter(DirectTerraforming::requiredItem),
            FluidStack.OPTIONAL_CODEC.fieldOf("required_fluid").forGetter(DirectTerraforming::requiredFluid),
            WeightedList.codec(BlockState.CODEC).fieldOf("terraform_result").forGetter(TerraformingFunction::terraformResult)
    ).apply(i, DirectTerraforming::new));

    @Override
    public MapCodec<DirectTerraforming> mapCodec() {
        return MAP_CODEC;
    }
}
