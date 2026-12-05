/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.level.block.entity.machine.status;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.kalishak.galacticraftlegacy.registry.GalacticraftRegistries;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Util;

public record MachineStatus(Holder<MachineStatusType> type, TextColor textColor) {
    public static final MapCodec<MachineStatus> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            MachineStatusType.CODEC.fieldOf("type").forGetter(MachineStatus::type),
            TextColor.CODEC.optionalFieldOf("color", TextColor.DARK_GRAY).forGetter(MachineStatus::textColor)
    ).apply(instance, MachineStatus::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, MachineStatus> STREAM_CODEC = StreamCodec.composite(
            MachineStatusType.STREAM_CODEC, MachineStatus::type,
            ByteBufCodecs.INT.map(TextColor::fromRgb, TextColor::getValue), MachineStatus::textColor,
            MachineStatus::new
    );
    public static final MachineStatus IDLE = new MachineStatus(MachineStatusRegistry.IDLE);
    public static final MachineStatus GENERATING = new MachineStatus(MachineStatusRegistry.GENERATING);
    public static final MachineStatus COLLECTING = new MachineStatus(MachineStatusRegistry.COLLECTING, TextColor.GREEN);
    public static final MachineStatus NOT_ENOUGH_POWER = new MachineStatus(MachineStatusRegistry.NOT_ENOUGH_POWER);
    public static final MachineStatus NOT_ENOUGH_OXYGEN = new MachineStatus(MachineStatusRegistry.NOT_ENOUGH_OXYGEN);
    public static final MachineStatus EMPTY_TANK = new MachineStatus(MachineStatusRegistry.EMPTY_TANK);
    public static final MachineStatus NEEDS_REDSTONE_SIGNAL = new MachineStatus(MachineStatusRegistry.NEEDS_REDSTONE_SIGNAL);
    public static final MachineStatus BLOCKED = new MachineStatus(MachineStatusRegistry.BLOCKED);
    public static final MachineStatus SUN_NOT_VISIBLE = new MachineStatus(MachineStatusRegistry.SUN_NOT_VISIBLE, TextColor.DARK_RED);
    public static final MachineStatus DISABLED = new MachineStatus(MachineStatusRegistry.DISABLED, TextColor.GOLD);

    public MachineStatus(Holder<MachineStatusType> type) {
        this(type, TextColor.DARK_GRAY);
    }

    public Component getDescription() {
        return Component.translatable(getDescriptionId());
    }

    public String getDescriptionId() {
        return Util.makeDescriptionId(GalacticraftRegistries.Keys.MACHINE_STATUS_TYPE.identifier().getPath(), this.type.key().identifier());
    }

    public int getColor() {
        return this.textColor.getValue();
    }
}
