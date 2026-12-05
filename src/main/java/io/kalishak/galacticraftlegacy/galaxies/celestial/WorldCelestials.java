/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.galaxies.celestial;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Keyable;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.registry.GalacticraftRegistries;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public class WorldCelestials extends SavedData {
    public static final Codec<WorldCelestials> NON_SERVER_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(
                    ResourceKey.codec(GalacticraftRegistries.Keys.CELESTIAL),
                            CelestialBodyInstance.OPTIONAL_CODEC
            ).fieldOf("instances").forGetter(worldCelestials -> worldCelestials.instances)
    ).apply(instance, WorldCelestials::new));
    public static final SavedDataType<WorldCelestials> ID = new SavedDataType<>(
            Constants.id("world_celestials"),
            _ -> new WorldCelestials(),
            WorldCelestials::codec
    );
    private final Map<ResourceKey<Celestial>, CelestialBodyInstance> instances;

    public WorldCelestials() {
        this.instances = new HashMap<>();
    }

    public WorldCelestials(Map<ResourceKey<Celestial>, CelestialBodyInstance> instances) {
        this.instances = new HashMap<>(instances);
    }

    public static WorldCelestials get(MinecraftServer server) {
        WorldCelestials worldCelestials = server.getDataStorage().get(WorldCelestials.ID);

        if (worldCelestials == null) {
            worldCelestials = new WorldCelestials();
            server.getDataStorage().set(WorldCelestials.ID, worldCelestials);
        }

        return worldCelestials;
    }

    public CelestialBodyInstance getOrDefault(Holder<Celestial> body) {
        if (!this.instances.containsKey(body.key())) {
            this.instances.put(body.key(), new CelestialBodyInstance(body));
        }

        return this.instances.get(body.key());
    }

    @SuppressWarnings({"deprecation", "ConstantConditions"})
    public CelestialBodyInstance getFromLevel(Level level) {
        Holder<DimensionType> type = level.dimensionTypeRegistration();

        Optional<CelestialBodyInstance> celestial = this.instances.values().stream()
                .filter(CelestialBodyInstance::hasTargetDimension)
                .filter(instance -> instance.getTargetDimension().is(type))
                .findFirst();

        return celestial.orElse(CelestialBodyInstance.EMPTY);
    }

    private static Codec<WorldCelestials> codec(@Nullable ServerLevel server) {
        if (server == null) {
            return NON_SERVER_CODEC;
        }

        return RecordCodecBuilder.create(instance -> instance.group(
                Codec.simpleMap(
                        ResourceKey.codec(GalacticraftRegistries.Keys.CELESTIAL),
                        CelestialBodyInstance.OPTIONAL_CODEC,
                        new Keyable() {
                            @Override
                            public <T> Stream<T> keys(DynamicOps<T> ops) {
                                return server.registryAccess().lookupOrThrow(GalacticraftRegistries.Keys.CELESTIAL).keys(ops);
                            }
                        }
                ).fieldOf("instances").forGetter(worldCelestials -> worldCelestials.instances)
        ).apply(instance, WorldCelestials::new));
    }
}
