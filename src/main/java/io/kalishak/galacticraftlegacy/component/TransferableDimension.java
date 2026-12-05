/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.kalishak.galacticraftlegacy.world.item.FeatureTier;
import io.kalishak.galacticraftlegacy.world.level.dimension.transition.BuiltinTransitionType;
import io.kalishak.galacticraftlegacy.world.level.dimension.transition.PlanetaryTransition;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.dimension.DimensionType;

public record TransferableDimension(Holder<DimensionType> dimensionType, PlanetaryTransition transition, FeatureTier requiredTier) {
    public static final Codec<TransferableDimension> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            DimensionType.CODEC.fieldOf("dimension_type").forGetter(TransferableDimension::dimensionType),
            BuiltinTransitionType.CODEC.fieldOf("transition").forGetter(TransferableDimension::transition),
            FeatureTier.CODEC.fieldOf("required_tier").forGetter(TransferableDimension::requiredTier)
    ).apply(instance, TransferableDimension::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, TransferableDimension> STREAM_CODEC = StreamCodec.composite(
            DimensionType.STREAM_CODEC, TransferableDimension::dimensionType,
            BuiltinTransitionType.STREAM_CODEC, TransferableDimension::transition,
            FeatureTier.STREAM_CODEC, TransferableDimension::requiredTier,
            TransferableDimension::new
    );
}
