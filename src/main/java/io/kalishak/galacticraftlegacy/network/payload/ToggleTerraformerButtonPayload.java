package io.kalishak.galacticraftlegacy.network.payload;

import io.kalishak.galacticraftlegacy.references.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

public record ToggleTerraformerButtonPayload(BlockPos pos, ToggleType toggleType) implements CustomPacketPayload {
    public static final Type<ToggleTerraformerButtonPayload> TYPE = new Type<>(Constants.id("toggle_terraformer_button"));
    public static final StreamCodec<FriendlyByteBuf, ToggleTerraformerButtonPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ToggleTerraformerButtonPayload::pos,
            NeoForgeStreamCodecs.enumCodec(ToggleType.class), ToggleTerraformerButtonPayload::toggleType,
            ToggleTerraformerButtonPayload::new
    );

    @Override
    public Type<ToggleTerraformerButtonPayload> type() {
        return TYPE;
    }

    public enum ToggleType {
        TREES,
        GRASS,
        BUBBLE
    }
}