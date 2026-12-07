package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.kalishak.galacticraftlegacy.registry.GalacticraftRegistries;
import io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.TerraformerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.ItemStack;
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
    Codec<Holder<TerraformingFunction>> CODEC = RegistryCodecs.holder(GalacticraftRegistries.Keys.TERRAFORM_FUNCTION);
    StreamCodec<RegistryFriendlyByteBuf, Holder<TerraformingFunction>> STREAM_CODEC = ByteBufCodecs.holderRegistry(GalacticraftRegistries.Keys.TERRAFORM_FUNCTION);

    HolderSet<Block> acceptedGround();
    int requiredWaterAmount();

    WeightedList<BlockState> getResultFromStack(ItemStack stack);

    MapCodec<? extends TerraformingFunction> mapCodec();

    default @Nullable BlockState terraform(TerraformerBlockEntity terraformer, ItemStack stack, LevelAccessor level, BlockPos pos, RandomSource random) {
        Holder<Block> blockHolder = level.getBlockState(pos).typeHolder();

        if (acceptedGround().contains(blockHolder)) {
            Optional<BlockState> state = getResultFromStack(stack).getRandom(random);

            if (state.isPresent()) {
                return state.get();
            }
        }

        return null;
    }

    default boolean extractItem(TerraformerBlockEntity terraformer, ItemStack stack, @Nullable Transaction transaction) {
        ItemResource toExtract = ItemResource.of(stack);

        if (toExtract.isEmpty()) {
            return false;
        }

        int amountInHandler = terraformer.getResourceHandler().getAmountAsInt(ResourceHandlerUtil.indexOf(terraformer.getResourceHandler(), toExtract));

        if (amountInHandler >= 1) {
            try (Transaction tx = Transaction.open(transaction)) {
                int extracted = terraformer.getResourceHandler().extract(toExtract, 1, tx);

                if (extracted > 0) {
                    tx.commit();

                    return true;
                }
            }
        }

        return false;
    }

    default boolean extractFluid(ResourceHandler<FluidResource> tanks, @Nullable Transaction transaction) {
        if (requiredWaterAmount() == 0) {
            return false;
        }

        return extractResource(tanks, FluidResource::of, Fluids.WATER, requiredWaterAmount(), transaction);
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
