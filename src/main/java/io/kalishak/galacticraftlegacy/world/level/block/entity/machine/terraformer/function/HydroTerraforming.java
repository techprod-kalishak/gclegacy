package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function;

import com.mojang.serialization.Codec;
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

public record HydroTerraforming(HolderSet<Block> acceptedGround, int requiredWaterAmount) implements TerraformingFunction {
    public static final MapCodec<HydroTerraforming> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("accepts").forGetter(HydroTerraforming::acceptedGround),
            Codec.INT.optionalFieldOf("required_fluid_amount", 1000).forGetter(HydroTerraforming::requiredWaterAmount)
    ).apply(i, HydroTerraforming::new));

    @Override
    public WeightedList<BlockState> getResultFromStack(ItemStack stack) {
        return WeightedList.of(Blocks.WATER.defaultBlockState());
    }

    @Override
    public MapCodec<HydroTerraforming> mapCodec() {
        return MAP_CODEC;
    }
}
