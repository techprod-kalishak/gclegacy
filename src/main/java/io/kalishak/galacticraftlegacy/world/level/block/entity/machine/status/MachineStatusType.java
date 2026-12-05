package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.status;

import com.mojang.serialization.Codec;
import io.kalishak.galacticraftlegacy.registry.GalacticraftRegistries;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record MachineStatusType() {
    public static final Codec<Holder<MachineStatusType>> CODEC = Codec.lazyInitialized(GalacticraftRegistries.MACHINE_STATUS_TYPE::holderByNameCodec);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<MachineStatusType>> STREAM_CODEC = ByteBufCodecs.holderRegistry(GalacticraftRegistries.Keys.MACHINE_STATUS_TYPE);
}
