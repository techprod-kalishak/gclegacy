package io.kalishak.galacticraftlegacy.network.payload;

import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.world.item.component.PreLaunchChecklistContent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record EditChecklistPayload(int slot, PreLaunchChecklistContent checklistContent) implements CustomPacketPayload {
    public static final Type<EditChecklistPayload> TYPE = new Type<>(Constants.id("edit_checklist"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EditChecklistPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, EditChecklistPayload::slot,
            PreLaunchChecklistContent.STREAM_CODEC, EditChecklistPayload::checklistContent,
            EditChecklistPayload::new
    );

    @Override
    public Type<EditChecklistPayload> type() {
        return TYPE;
    }
}
