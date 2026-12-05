package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.terraformer.function;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.kalishak.galacticraftlegacy.Galacticraft;
import io.kalishak.galacticraftlegacy.registry.GalacticraftRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

@SuppressWarnings("unused")
public final class BuiltinTerraformingFunctionTypes {
    private static final Codec<Either<DirectTerraforming, TerraformingFunction>> DEFAULT_OR_DISPATCH_CODEC = Codec.either(
            DirectTerraforming.MAP_CODEC.codec(),
            Codec.lazyInitialized(GalacticraftRegistries.TERRAFORM_FUNCTION_TYPE::byNameCodec).dispatch(TerraformingFunction::mapCodec, Function.identity())
    );
    public static final Codec<TerraformingFunction> CODEC = DEFAULT_OR_DISPATCH_CODEC.xmap(
            either -> either.map(Function.identity(), Function.identity()),
            function -> function instanceof DirectTerraforming direct ? Either.left(direct) : Either.right(function)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, TerraformingFunction> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);

    private static final DeferredRegister<MapCodec<? extends TerraformingFunction>> REGISTRY = DeferredRegister.create(GalacticraftRegistries.Keys.TERRAFORM_FUNCTION_TYPE, Galacticraft.MODID);

    public static final DeferredHolder<MapCodec<? extends TerraformingFunction>, MapCodec<DirectTerraforming>> DIRECT = REGISTRY.register(
            "direct",
            () -> DirectTerraforming.MAP_CODEC
    );
    public static final DeferredHolder<MapCodec<? extends TerraformingFunction>, MapCodec<PlantTerraforming>> PLANTING = REGISTRY.register(
            "planting",
            () -> PlantTerraforming.MAP_CODEC
    );
    public static final DeferredHolder<MapCodec<? extends TerraformingFunction>, MapCodec<HydroTerraforming>> HYDRO = REGISTRY.register(
            "hydro",
            () -> HydroTerraforming.MAP_CODEC
    );

    public static void init(IEventBus bus) {
        REGISTRY.register(bus);
    }
}
