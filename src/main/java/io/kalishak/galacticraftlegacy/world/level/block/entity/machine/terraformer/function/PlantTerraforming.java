package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.TerraformerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jspecify.annotations.Nullable;

public record PlantTerraforming(HolderSet<Block> accepts, ItemStack requiredItem, FluidStack requiredFluid, boolean canReplaceFluids, float fullGrowthChance, BlockState plant) implements TerraformingFunction {
    public static final MapCodec<PlantTerraforming> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("accepts").forGetter(PlantTerraforming::accepts),
            ItemStack.OPTIONAL_CODEC.fieldOf("required_item").forGetter(PlantTerraforming::requiredItem),
            FluidStack.OPTIONAL_CODEC.fieldOf("required_fluid").forGetter(PlantTerraforming::requiredFluid),
            Codec.BOOL.optionalFieldOf("can_replace_fluids", false).forGetter(PlantTerraforming::canReplaceFluids),
            Codec.FLOAT.optionalFieldOf("full_growth_chance", 0.0F).forGetter(PlantTerraforming::fullGrowthChance),
            BlockState.CODEC.fieldOf("plant").forGetter(PlantTerraforming::plant)
    ).apply(i, PlantTerraforming::new));

    @Override
    public WeightedList<BlockState> terraformResult() {
        return WeightedList.of(this.plant);
    }

    @Override
    public MapCodec<PlantTerraforming> mapCodec() {
        return MAP_CODEC;
    }

    @Override
    public @Nullable BlockState terraform(TerraformerBlockEntity terraformer, LevelAccessor level, BlockPos pos, RandomSource random) {
        Holder<Block> blockHolder = level.getBlockState(pos).typeHolder();

        if (accepts().contains(blockHolder)) {
            BlockPos abovePos = pos.above();
            BlockState aboveState = level.getBlockState(abovePos);

            if (aboveState.canBeReplaced()) {
                if (level.getFluidState(abovePos).isEmpty() || this.canReplaceFluids) {
                    if (level instanceof ServerLevel serverLevel) {
                        float randF = random.nextFloat() * 0.5F + 0.8F;

                        if (randF > this.fullGrowthChance) {
                            growPlant(serverLevel, abovePos, this.plant, random);
                        }
                    }

                    return this.plant;
                }
            }
        }

        return null;
    }

    private static void growPlant(ServerLevel serverLevel, BlockPos pos, BlockState blockState, RandomSource random) {
        switch (blockState.getBlock()) {
            case SaplingBlock saplingBlock -> saplingBlock.advanceTree(serverLevel, pos, blockState, random);
            case SweetBerryBushBlock _ -> {
                BlockState newState = blockState.setValue(SweetBerryBushBlock.AGE, 3);
                serverLevel.setBlock(pos, newState, Block.UPDATE_CLIENTS);
                serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(newState));
            }
            default -> {}
        }
    }
}
