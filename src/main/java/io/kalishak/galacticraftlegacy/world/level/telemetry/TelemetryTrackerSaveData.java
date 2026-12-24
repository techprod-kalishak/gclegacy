/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.world.level.telemetry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.kalishak.galacticraftlegacy.references.Constants;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.UniquelyIdentifyable;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.compress.utils.Sets;

import java.util.List;
import java.util.Set;

public class TelemetryTrackerSaveData extends SavedData {
    public static final Codec<TelemetryTrackerSaveData> CODEC = TelemetryTrackerSaveData.Packed.CODEC
            .xmap(TelemetryTrackerSaveData::new, telemetryTrackerSaveData -> telemetryTrackerSaveData.packedTracker);
    public static final SavedDataType<TelemetryTrackerSaveData> SAVE_DATA_ID = new SavedDataType<>(
            Constants.id("telemetry_trackers"),
            TelemetryTrackerSaveData::new,
            CODEC
    );
    private Packed packedTracker = Packed.EMPTY;

    TelemetryTrackerSaveData() {
    }

    TelemetryTrackerSaveData(Packed packedTracker) {
        this.packedTracker = packedTracker;
    }

    public void setPackedTracker(Packed packedTracker) {
        this.packedTracker = packedTracker;
        setDirty();
    }

    static TelemetryTrackerSaveData.Packed get(MinecraftServer server) {
        TelemetryTrackerSaveData telemetryTracker = server.getDataStorage().get(TelemetryTrackerSaveData.SAVE_DATA_ID);

        if (telemetryTracker == null) {
            telemetryTracker = new TelemetryTrackerSaveData();
            server.getDataStorage().set(TelemetryTrackerSaveData.SAVE_DATA_ID, telemetryTracker);
        }

        return telemetryTracker.packedTracker;
    }

    public record Packed(ResourceKey<Level> dimension, List<GlobalPos> trackers, Set<GloballyReferencedEntity<UniquelyIdentifyable>> trackables, List<GlobalPos> launchControllers) {
        public static final Codec<Packed> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Packed::dimension),
                GlobalPos.CODEC.listOf().optionalFieldOf("trackers", List.of()).forGetter(Packed::trackers),
                GloballyReferencedEntity.CODEC_SET.optionalFieldOf("trackables", Set.of()).forGetter(Packed::trackables),
                GlobalPos.CODEC.listOf().optionalFieldOf("launch_controllers", List.of()).forGetter(Packed::launchControllers)
        ).apply(instance, Packed::new));
        private static final Packed EMPTY = new  Packed(Level.OVERWORLD, Lists.newArrayList(), Sets.newHashSet(), Lists.newArrayList());
    }
}
