package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function;

import com.mojang.serialization.MapCodec;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.TerraformerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Function;

public interface TerraformingFunction {
    HolderSet<Block> accepts();
    ItemStack requiredItem();
    FluidStack requiredFluid();

    WeightedList<BlockState> terraformResult();

    MapCodec<? extends TerraformingFunction> mapCodec();

    default @Nullable BlockState terraform(TerraformerBlockEntity terraformer, LevelAccessor level, BlockPos pos, RandomSource random) {
        Holder<Block> blockHolder = level.getBlockState(pos).typeHolder();

        if (accepts().contains(blockHolder)) {
            Optional<BlockState> state = terraformResult().getRandom(random);

            if (state.isPresent()) {
                return state.get();
            }
        }

        return null;
    }

    default boolean extractItem(TerraformerBlockEntity terraformer, @Nullable Transaction transaction) {
        if (requiredItem().isEmpty()) {
            return false;
        }

        return extractResource(terraformer.getResourceHandler(), ItemResource::of, requiredItem(), requiredItem().count(), transaction);
    }

    default boolean extractFluid(ResourceHandler<FluidResource> tanks, @Nullable Transaction transaction) {
        if (requiredFluid().isEmpty()) {
            return false;
        }

        return extractResource(tanks, FluidResource::of, requiredFluid(), requiredFluid().amount(), transaction);
    }

    private static <S, T extends Resource> boolean extractResource(ResourceHandler<T> resourceHandler, Function<S, ? extends T> resourceGetter, S instance, int amount, @Nullable Transaction transaction) {
        T resource = resourceGetter.apply(instance);

        if (ResourceHandlerUtil.contains(resourceHandler, resource)) {
            int amountInHandler = resourceHandler.getAmountAsInt(ResourceHandlerUtil.indexOf(resourceHandler, resource));

            if (amountInHandler >= amount) {
                try (Transaction tx = Transaction.open(transaction)) {
                    int extracted = resourceHandler.extract(resource, amount, tx);

                    if (extracted > 0) {
                        tx.commit();

                        return true;
                    }
                }
            }
        }

        return false;
    }
}
