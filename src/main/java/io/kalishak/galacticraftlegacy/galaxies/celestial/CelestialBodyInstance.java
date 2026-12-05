/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.galaxies.celestial;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.kalishak.galacticraftlegacy.component.GalacticraftDataComponents;
import io.kalishak.galacticraftlegacy.component.PlayerOwnable;
import io.kalishak.galacticraftlegacy.registry.GalacticraftRegistries;
import io.kalishak.galacticraftlegacy.world.entity.vehicle.rocket.TieredRocket;
import io.kalishak.galacticraftlegacy.world.item.FeatureTier;
import io.kalishak.galacticraftlegacy.world.level.dimension.transition.PlanetaryTransition;
import io.kalishak.galacticraftlegacy.world.score.race.SpaceRaceTeam;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.component.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@SuppressWarnings("unused")
public final class CelestialBodyInstance implements Nameable, DataComponentHolder, TypedInstance<Celestial> {
    public static final Codec<CelestialBodyInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.lazyInitialized(() -> Celestial.CODEC).fieldOf("celestial_body").forGetter(CelestialBodyInstance::typeHolder),
            DataComponentMap.CODEC.fieldOf("components").forGetter(x -> x.components)
    ).apply(instance, CelestialBodyInstance::new));
    public static final Codec<CelestialBodyInstance> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC)
            .xmap(optionalCelestial -> optionalCelestial.orElse(CelestialBodyInstance.EMPTY), celestial -> {
                assert celestial != null;
                return celestial.isEmpty() ? Optional.empty() : Optional.of(celestial);
            });
    public static final StreamCodec<RegistryFriendlyByteBuf, CelestialBodyInstance> STREAM_CODEC = createOptionalStreamCodec();
    public static final CelestialBodyInstance EMPTY = new CelestialBodyInstance(Holder.direct(SimpleCelestialBody.DUMMY), DataComponentMap.EMPTY);
    private final Holder<Celestial> typeHolder;
    private final PatchedDataComponentMap components;

    public CelestialBodyInstance(Holder<Celestial> typeHolder, DataComponentMap components) {
        this.typeHolder = typeHolder;
        this.components = new PatchedDataComponentMap(components);
    }

    public CelestialBodyInstance(Holder<Celestial> typeHolder) {
        this(typeHolder, typeHolder.components());
    }

    private static StreamCodec<RegistryFriendlyByteBuf, CelestialBodyInstance> createOptionalStreamCodec() {
        return new StreamCodec<>() {
            public @NonNull CelestialBodyInstance decode(@NonNull RegistryFriendlyByteBuf input) {
                int isEmpty = input.readVarInt();

                if (isEmpty == 0) {
                    return CelestialBodyInstance.EMPTY;
                }

                Holder<Celestial> celestialHolder = Celestial.STREAM_CODEC.decode(input);
                DataComponentPatch patch = DataComponentPatch.STREAM_CODEC.decode(input);

                return new CelestialBodyInstance(celestialHolder, PatchedDataComponentMap.fromPatch(celestialHolder.components(), patch));
            }

            public void encode(@NonNull RegistryFriendlyByteBuf output, @NonNull CelestialBodyInstance celestial) {
                if (celestial.isEmpty()) {
                    output.writeVarInt(0);
                } else {
                    Celestial.STREAM_CODEC.encode(output, celestial.typeHolder());
                    DataComponentPatch.STREAM_CODEC.encode(output, celestial.components.asPatch());
                }
            }
        };
    }

    @Override
    public @NonNull Holder<Celestial> typeHolder() {
        return this.typeHolder;
    }

    @Override
    public @NonNull PatchedDataComponentMap getComponents() {
        return this.components;
    }

    @Override
    public @NonNull Component getName() {
        return getCustomName() == null ? this.typeHolder.value().description() : getCustomName();
    }

    @Override
    public @Nullable Component getCustomName() {
        return this.components.get(DataComponents.CUSTOM_NAME);
    }

    public boolean isEmpty() {
        return this.typeHolder == null;
    }

    public CelestialBodyInstance parent(WorldCelestials worldCelestials) {
        return this.typeHolder.value().parent().map(worldCelestials::getOrDefault).orElse(EMPTY);
    }

    public <T> void set(DataComponentType<T> type, T value) {
        this.components.set(type, value);
    }

    public void setOwner(PlayerOwnable owner) {
        this.components.set(GalacticraftDataComponents.PLAYER_OWNABLE.get(), owner);
    }

    public void setOwner(Player player) {
        setOwner(PlayerOwnable.byPlayer(player));
    }

    public void setOwner(SpaceRaceTeam team) {
        setOwner(PlayerOwnable.byTeam(team));
    }

    public @Nullable PlayerOwnable getOwner() {
        return this.components.get(GalacticraftDataComponents.PLAYER_OWNABLE);
    }

    public void setCustomName(Component customName) {
        this.components.set(DataComponents.CUSTOM_NAME, customName);
    }

    public void setPosition(Vec3 position) {
        this.components.set(GalacticraftDataComponents.BODY_POSITION.get(), position);
    }

    public Vec3 getPosition() {
        return this.components.getOrDefault(GalacticraftDataComponents.BODY_POSITION, Vec3.ZERO);
    }

    public boolean is(CelestialBodyInstance other) {
        return is(other.typeHolder);
    }

    public boolean hasTargetDimension() {
        return this.typeHolder.value().targetDimension().isPresent();
    }

    public @Nullable Holder<DimensionType> getTargetDimension() {
        if (this.typeHolder.value().targetDimension().isPresent()) {
            return this.typeHolder.value().targetDimension().get().dimensionType();
        }

        return null;
    }

    public @Nullable PlanetaryTransition getTransitType() {
        if (this.typeHolder.value().targetDimension().isPresent()) {
            return this.typeHolder.value().targetDimension().get().transition();
        }

        return null;
    }

    public @Nullable FeatureTier getRequiredTier() {
        if (this.typeHolder.value().targetDimension().isPresent()) {
            return this.typeHolder.value().targetDimension().get().requiredTier();
        }

        return null;
    }

    public boolean hasNoOxygen() {
        return !this.typeHolder.value().atmosphereInfo().isBreathable();
    }

    public boolean isReachable() {
        return hasTargetDimension() && getRequiredTier() != FeatureTier.UNREACHABLE;
    }

    public boolean isReachable(FeatureTier featureTier) {
        FeatureTier tier = getRequiredTier();

        if (tier == null) {
            return false;
        }

        return hasTargetDimension() && tier.getLevel() <= featureTier.getLevel();
    }

    public boolean isSatellite() {
        return hasParent() && this.typeHolder.value().recipe().isPresent();
    }

    public boolean hasParent() {
        return isSatellite() || this.typeHolder.value().parent().isPresent();
    }

    public static CelestialBodyInstance getFromLevel(ServerLevel level) {
        WorldCelestials worldCelestials = WorldCelestials.get(level.getServer());

        return worldCelestials.getFromLevel(level);
    }

    public static boolean isLesserBody(RegistryAccess registryAccess, CelestialBodyInstance celestial, WorldCelestials worldCelestials) {
        return celestial.isSatellite() || getChildren(registryAccess, celestial, worldCelestials).isEmpty();
    }

    public static boolean areSameType(Holder<Celestial> first, Holder<Celestial> other) {
        return first.tags().anyMatch(other::is);
    }

    public static boolean isOwnedByPlayer(CelestialBodyInstance celestialBody, Player player) {
        return celestialBody.getOwner() != null && celestialBody.getOwner().isOwnedBy(player);
    }

    public static Set<CelestialBodyInstance> showReachable(Collection<CelestialBodyInstance> registry, TieredRocket rocket) {
        return registry.stream().filter(celestialObject -> celestialObject.isReachable(rocket.getFeatureTier())).collect(Collectors.toSet());
    }

    public static Collection<CelestialBodyInstance> getChildren(RegistryAccess access, CelestialBodyInstance celestialBody, WorldCelestials worldCelestials) {
        Registry<Celestial> celestialBodies = access.lookupOrThrow(GalacticraftRegistries.Keys.CELESTIAL);

        return celestialBodies.registryKeySet().stream().map(celestialBodies::get)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(body -> body.value().parent().isPresent())
                .filter(child -> celestialBody.typeHolder.unwrapKey()
                        .filter(bodyId -> child.value().parent().filter(celestialHolder -> bodyId.equals(celestialHolder.key())).isPresent())
                        .isPresent())
                .map(worldCelestials::getOrDefault)
                .toList();
    }

    public static Collection<CelestialBodyInstance> getSiblings(RegistryAccess access, CelestialBodyInstance celestialBody, WorldCelestials worldCelestials) {
        Registry<Celestial> celestialBodies = access.lookupOrThrow(GalacticraftRegistries.Keys.CELESTIAL);

        return celestialBodies.registryKeySet().stream().map(celestialBodies::get)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(body -> body.value().parent().isPresent())
                .map(worldCelestials::getOrDefault)
                .filter(body -> haveSameParent(celestialBody, body, worldCelestials))
                .toList();
    }

    public static CelestialBodyInstance getLastParent(CelestialBodyInstance child, WorldCelestials worldCelestials) {
        CelestialBodyInstance parent = child.parent(worldCelestials);

        if (parent.isEmpty()) {
            return child;
        }

        CelestialBodyInstance nextParent = parent.parent(worldCelestials);

        if (!nextParent.isEmpty()) {
            return getLastParent(parent, worldCelestials);
        }

        return parent;
    }

    public static @Nullable CelestialBodyInstance getStar(CelestialBodyInstance body, WorldCelestials worldCelestials) {
        CelestialBodyInstance solarSystem = getLastParent(body, worldCelestials);

        if (solarSystem.typeHolder.value() instanceof SolarSystem system) {
            return worldCelestials.getOrDefault(system.getStar());
        }

        return null;
    }

    private static boolean haveSameParent(CelestialBodyInstance first, CelestialBodyInstance second, WorldCelestials worldCelestials) {
        if (first.parent(worldCelestials).isEmpty() || second.parent(worldCelestials).isEmpty()) {
            return false;
        }

        return first.parent(worldCelestials).is(second.parent(worldCelestials));
    }
}
