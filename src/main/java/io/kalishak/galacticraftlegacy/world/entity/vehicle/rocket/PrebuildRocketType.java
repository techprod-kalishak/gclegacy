package io.kalishak.galacticraftlegacy.world.entity.vehicle.rocket;

import com.mojang.serialization.Codec;
import io.kalishak.galacticraftlegacy.references.GalacticraftComponents;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public record PrebuildRocketType(RocketTier.Type type) implements TooltipProvider {
    public static final Codec<PrebuildRocketType> CODEC = RocketTier.Type.CODEC.xmap(PrebuildRocketType::new, PrebuildRocketType::type);
    public static final StreamCodec<ByteBuf, PrebuildRocketType> STREAM_CODEC = RocketTier.Type.STREAM_CODEC.map(PrebuildRocketType::new, PrebuildRocketType::type);

    @Override
    public void addToTooltip(Item.@NonNull TooltipContext context, Consumer<Component> consumer, @NonNull TooltipFlag flag, @NonNull DataComponentGetter components) {
        consumer.accept(GalacticraftComponents.ROCKET_STORAGE.translatedArg(this.type.getAdditionalSlots()));

        if (this.type.isPrefueled()) {
            consumer.accept(GalacticraftComponents.PRE_FUELED.translated());
            consumer.accept(GalacticraftComponents.CREATIVE_ONLY.translated());
        }
    }
}
