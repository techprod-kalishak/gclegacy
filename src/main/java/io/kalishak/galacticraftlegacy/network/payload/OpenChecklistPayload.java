package io.kalishak.galacticraftlegacy.network.payload;

import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.world.item.component.PreLaunchChecklistContent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public record OpenChecklistPayload(ItemStack checklistItem, PreLaunchChecklistContent checklistContent, InteractionHand hand) implements CustomPacketPayload {
    public static final Type<OpenChecklistPayload> TYPE = new Type<>(Constants.id("open_checklist"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenChecklistPayload> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, OpenChecklistPayload::checklistItem,
            PreLaunchChecklistContent.STREAM_CODEC, OpenChecklistPayload::checklistContent,
            InteractionHand.STREAM_CODEC, OpenChecklistPayload::hand,
            OpenChecklistPayload::new
    );

    @Override
    public Type<OpenChecklistPayload> type() {
        return TYPE;
    }
}
