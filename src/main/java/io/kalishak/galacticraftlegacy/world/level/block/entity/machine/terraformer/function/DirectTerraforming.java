package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public record DirectTerraforming(HolderSet<Block> accepts, HolderSet<Item> requiredItems, int requiredFluidAmount, WeightedList<BlockState> terraformResult) implements TerraformingFunction {
    public static final MapCodec<DirectTerraforming> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("accepts").forGetter(DirectTerraforming::accepts),
            RegistryCodecs.holderSet(Registries.ITEM).fieldOf("required_items").forGetter(DirectTerraforming::requiredItems),
            Codec.INT.optionalFieldOf("required_fluid", 20).forGetter(DirectTerraforming::requiredFluidAmount),
            WeightedList.codec(BlockState.CODEC).fieldOf("terraform_result").forGetter(TerraformingFunction::terraformResult)
    ).apply(i, DirectTerraforming::new));

    @Override
    public MapCodec<DirectTerraforming> mapCodec() {
        return MAP_CODEC;
    }
}
