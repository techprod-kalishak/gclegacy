package io.kalishak.galacticraftlegacy.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.kalishak.galacticraftlegacy.references.GalacticraftComponents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.function.Consumer;

public record AdvancedItemDescription(List<Component> description, boolean alwaysVisible) implements TooltipProvider {
    public static final Codec<AdvancedItemDescription> CODEC = RecordCodecBuilder.create(i -> i.group(
            ComponentSerialization.CODEC.listOf().fieldOf("description").forGetter(AdvancedItemDescription::description),
            Codec.BOOL.optionalFieldOf("always_visible", true).forGetter(AdvancedItemDescription::alwaysVisible)
    ).apply(i, AdvancedItemDescription::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, AdvancedItemDescription> STREAM_CODEC = StreamCodec.composite(
            ComponentSerialization.TRUSTED_STREAM_CODEC.apply(ByteBufCodecs.list(4)), AdvancedItemDescription::description,
            ByteBufCodecs.BOOL, AdvancedItemDescription::alwaysVisible,
            AdvancedItemDescription::new
    );

    public AdvancedItemDescription(List<Component> description) {
        this(description, true);
    }

    @Override
    public void addToTooltip(Item.@NonNull TooltipContext context, @NonNull Consumer<Component> tooltipAdder, @NonNull TooltipFlag flag, @NonNull DataComponentGetter components) {
        if (!this.alwaysVisible && !flag.hasShiftDown()) {
            tooltipAdder.accept(GalacticraftComponents.TOOLTIP_MORE.translated());
        } else {
            this.description.forEach(tooltipAdder);
        }
    }
}
