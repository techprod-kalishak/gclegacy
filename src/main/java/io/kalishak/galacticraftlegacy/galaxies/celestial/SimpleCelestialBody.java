/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.galaxies.celestial;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.kalishak.galacticraftlegacy.component.CelestialBodyIcon;
import io.kalishak.galacticraftlegacy.component.ChecklistEntry;
import io.kalishak.galacticraftlegacy.component.ScalableDistance;
import io.kalishak.galacticraftlegacy.component.TransferableDimension;
import io.kalishak.galacticraftlegacy.galaxies.environment.AtmosphereInfo;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.registry.GalacticraftRegistries;
import io.kalishak.galacticraftlegacy.world.level.dimension.SpaceStationRecipe;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public record SimpleCelestialBody(Optional<Holder<Celestial>> parent, Vec3 position, Component description, float relativeSize, float relativeOrbitTime, float phaseShift, ScalableDistance relativeDistanceFromCenter,
                                  Optional<TransferableDimension> targetDimension, AtmosphereInfo atmosphereInfo, Vec3 ringColors, HolderSet<ChecklistEntry> checklist, CelestialBodyIcon icon,
                                  Optional<Holder<SpaceStationRecipe>> recipe) implements Celestial {
    public static final MapCodec<SimpleCelestialBody> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.lazyInitialized(() -> Celestial.CODEC).optionalFieldOf("parent").forGetter(SimpleCelestialBody::parent),
            Vec3.CODEC.optionalFieldOf("position", Vec3.ZERO).forGetter(SimpleCelestialBody::position),
            ComponentSerialization.CODEC.fieldOf("description").forGetter(SimpleCelestialBody::description),
            Codec.FLOAT.fieldOf("relative_size").forGetter(SimpleCelestialBody::relativeSize),
            Codec.FLOAT.fieldOf("relative_orbit_size").forGetter(SimpleCelestialBody::relativeOrbitTime),
            Codec.FLOAT.fieldOf("phase_shift").forGetter(SimpleCelestialBody::phaseShift),
            ScalableDistance.DISTANCE_CODEC.fieldOf("relative_distance").forGetter(SimpleCelestialBody::relativeDistanceFromCenter),
            TransferableDimension.CODEC.optionalFieldOf("target_dimension").forGetter(SimpleCelestialBody::targetDimension),
            AtmosphereInfo.CODEC.fieldOf("atmosphere_info").forGetter(SimpleCelestialBody::atmosphereInfo),
            Vec3.CODEC.fieldOf("ring_colors").forGetter(SimpleCelestialBody::ringColors),
            ChecklistEntry.HOLDER_SET_CODEC.fieldOf("checklist").forGetter(SimpleCelestialBody::checklist),
            CelestialBodyIcon.CODEC.fieldOf("icon").forGetter(SimpleCelestialBody::icon),
            SpaceStationRecipe.CODEC.optionalFieldOf("recipe").forGetter(SimpleCelestialBody::recipe)
    ).apply(instance, SimpleCelestialBody::new));
    public static final ResourceKey<Celestial> DUMMY_KEY = Constants.key(GalacticraftRegistries.Keys.CELESTIAL, "dummy");
    public static final SimpleCelestialBody DUMMY = Celestial.Builder.of().create(DUMMY_KEY);
    
    @Override
    public MapCodec<SimpleCelestialBody> type() {
        return MAP_CODEC;
    }
}
