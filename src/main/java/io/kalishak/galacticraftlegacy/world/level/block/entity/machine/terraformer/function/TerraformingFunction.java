package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function;

import com.mojang.serialization.MapCodec;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.TerraformerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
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
    HolderSet<Item> requiredItems();
    int requiredFluidAmount();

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
        if (requiredItems().stream().findAny().isEmpty()) {
            return false;
        }

        Optional<ItemResource> toExtract = requiredItems()
                .stream()
                .filter(holder -> ResourceHandlerUtil.contains(terraformer.getResourceHandler(), ItemResource.of(holder)))
                .map(ItemResource::of)
                .findFirst();

        if (toExtract.isEmpty()) {
            return false;
        }

        int amountInHandler = terraformer.getResourceHandler().getAmountAsInt(ResourceHandlerUtil.indexOf(terraformer.getResourceHandler(), toExtract.get()));

        if (amountInHandler >= 1) {
            try (Transaction tx = Transaction.open(transaction)) {
                int extracted = terraformer.getResourceHandler().extract(toExtract.get(), 1, tx);

                if (extracted > 0) {
                    tx.commit();

                    return true;
                }
            }
        }

        return false;
    }

    default boolean extractFluid(ResourceHandler<FluidResource> tanks, @Nullable Transaction transaction) {
        if (requiredFluidAmount() == 0) {
            return false;
        }

        return extractResource(tanks, FluidResource::of, Fluids.WATER, requiredFluidAmount(), transaction);
    }

    static <S, T extends Resource> boolean extractResource(ResourceHandler<T> resourceHandler, Function<S, ? extends T> resourceGetter, S instance, int amount, @Nullable Transaction transaction) {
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
