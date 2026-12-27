package io.kalishak.galacticraftlegacy.world.entity.vehicle.rocket;

import io.kalishak.galacticraftlegacy.world.item.FeatureTier;
import io.kalishak.galacticraftlegacy.world.item.GalacticraftItems;
import io.kalishak.galacticraftlegacy.world.level.telemetry.GloballyReferencedEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;

public class Tier2Rocket extends TieredRocket {
    public Tier2Rocket(EntityType<?> entityType, Level level, Type type, @Nullable Player owner) {
        super(entityType, level, FeatureTier.TIER_2, type, GalacticraftItems.TIER_2_ROCKET::value, owner);
    }

    public Tier2Rocket(EntityType<?> entityType, Level level) {
        super(entityType, level, FeatureTier.TIER_2, Type.DEFAULT, GalacticraftItems.TIER_2_ROCKET::value);
    }

    @Override
    public float getZoom() {
        return 0;
    }

    @Override
    public boolean thirdPerson() {
        return false;
    }

    @Override
    public boolean inFlight() {
        return false;
    }

    @Override
    public int getPreLaunchDelay() {
        return 0;
    }

    @Override
    protected ItemStack getDropAsRocket() {
        return null;
    }

    @Override
    public Collection<ItemEntity> captureDrops() {
        return List.of();
    }

    @Override
    public GloballyReferencedEntity<AbstractSpaceShip> asReference() {
        return null;
    }
}
