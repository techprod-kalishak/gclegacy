/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.kalishak.galacticraftlegacy.component.GalacticraftDataComponents;
import io.kalishak.galacticraftlegacy.config.ClientConfig;
import io.kalishak.galacticraftlegacy.config.values.EnergyUnit;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.references.GalacticraftComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import org.jspecify.annotations.NonNull;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public record ItemWithDescription(String translationKey, int energyPerTick, Optional<Style> style, boolean alwaysVisible) implements TooltipProvider {
    public static final Codec<ItemWithDescription> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("translation_key").forGetter(ItemWithDescription::translationKey),
            Codec.INT.optionalFieldOf("energy_per_tick", 0).forGetter(ItemWithDescription::energyPerTick),
            Style.Serializer.CODEC.optionalFieldOf("style").forGetter(ItemWithDescription::style),
            Codec.BOOL.optionalFieldOf("always_visible", false).forGetter(ItemWithDescription::alwaysVisible)
    ).apply(instance, ItemWithDescription::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemWithDescription> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ItemWithDescription::translationKey,
            ByteBufCodecs.INT, ItemWithDescription::energyPerTick,
            Style.Serializer.TRUSTED_STREAM_CODEC.apply(ByteBufCodecs::optional), ItemWithDescription::style,
            ByteBufCodecs.BOOL, ItemWithDescription::alwaysVisible,
            ItemWithDescription::new
    );

    public static Supplier<Item.Properties> withDescription(Supplier<Item.Properties> properties, Identifier id) {
        return () -> properties.get().component(GalacticraftDataComponents.ITEM_WITH_DESCRIPTION, new ItemWithDescription(id.toLanguageKey("item", "desc")));
    }

    public ItemWithDescription(String translationKey) {
        this(translationKey, 0, Optional.empty(), false);
    }

    @Override
    public void addToTooltip(Item.@NonNull TooltipContext context, @NonNull Consumer<Component> tooltipAdder, @NonNull TooltipFlag flag, @NonNull DataComponentGetter componentGetter) {
        if (this.energyPerTick > 0) {
            tooltipAdder.accept(
                    GalacticraftComponents.TOOLTIP_ENERGY_PER_TICK
                            .translatedArg(Constants.calculateUnit(this.energyPerTick, Constants.ifClient(context.level(), ClientConfig.ENERGY_UNIT, EnergyUnit.GIGA_JOULES)))
                            .withStyle(ChatFormatting.GREEN)
            );
        }

        if (!this.alwaysVisible && !flag.hasShiftDown()) {
            tooltipAdder.accept(GalacticraftComponents.TOOLTIP_MORE.translated());
        } else {
            tooltipAdder.accept(Component.translatable(this.translationKey).withStyle(this.style.orElse(Style.EMPTY.applyFormat(ChatFormatting.GRAY))));
        }
    }
}
