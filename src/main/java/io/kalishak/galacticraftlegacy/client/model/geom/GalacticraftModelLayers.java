/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.client.model.geom;

import io.kalishak.galacticraftlegacy.client.model.block.EmergencyPostModel;
import io.kalishak.galacticraftlegacy.references.Constants;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.util.Util;

import java.util.Map;

public class GalacticraftModelLayers {
    public static final ModelLayerLocation FLAG = createLocation("flag");
    public static final ModelLayerLocation KEY = createLocation("key");
    public static final ModelLayerLocation OXYGEN_MASK = createLocation("oxygen_mask");
    public static final ModelLayerLocation OXYGEN_GEAR = createLocation("oxygen_gear");
    public static final ModelLayerLocation HEAVY_OXYGEN_TANK = createLocation("heavy_oxygen_tank");
    public static final ModelLayerLocation MEDIUM_OXYGEN_TANK = createLocation("medium_oxygen_tank");
    public static final ModelLayerLocation LIGHT_OXYGEN_TANK = createLocation("light_oxygen_tank");
    public static final Map<EmergencyPostModel.ModelType, ModelLayerLocation> EMERGENCY_POST = Util.makeEnumMap(
            EmergencyPostModel.ModelType.class,
            modelType -> createLocation("emergency_post" + "_" + modelType)
    );
    public static final ModelLayerLocation NASA_WORKBENCH = createLocation("nasa_workbench/workbench_arms");
    public static final ModelLayerLocation SOLAR_PANEL = createLocation("solar_panel");
    public static final ModelLayerLocation PARACHUTE = createLocation("parachute");
    public static final ArmorModelSet<ModelLayerLocation> THERMAL_PADDING = new ArmorModelSet<>(
            createLocation("head_thermal_padding"),
            createLocation("chest_thermal_padding"),
            createLocation("legs_thermal_padding"),
            createLocation("foot_thermal_padding")
    );
    public static final ModelLayerLocation SHIELD_CONTROLLER = createLocation("shield_controller");
    public static final ModelLayerLocation SHIELD_CONTROLLER_SLIM = createLocation("shield_controller_slim");
    public static final ModelLayerLocation EVOLVED_CREEPER = createLocation("evolved_creeper");
    public static final ModelLayerLocation EVOLVED_SPIDER = createLocation("evolved_spider");
    public static final ModelLayerLocation EVOLVED_WITCH = createLocation("evolved_witch");
    public static final ModelLayerLocation ALIEN_VILLAGER = createLocation("alien_villager");
    public static final ModelLayerLocation ALIEN_VILLAGER_BABY = createLocation("alien_villager_baby");
    public static final ModelLayerLocation ALIEN_VILLAGER_NO_HAT = createLocation("alien_villager_no_hat");
    public static final ModelLayerLocation ALIEN_VILLAGER_BABY_NO_HAT = createLocation("alien_villager_baby_no_hat");
    public static final ModelLayerLocation SKELETON_BOSS = createLocation("skeleton_boss");
    public static final ModelLayerLocation TIER_1_ROCKET = createLocation("tier_1_rocket");
    public static final ModelLayerLocation MOON_BUGGY = createLocation("moon_buggy");
    public static final ModelLayerLocation TIER_2_ROCKET = createLocation("tier_2_rocket");
    public static final ModelLayerLocation CARGO_ROCKET = createLocation("cargo_rocket");
    public static final ModelLayerLocation TIER_3_ROCKET = createLocation("tier_3_rocket");
    public static final ModelLayerLocation ASTRO_MINER = createLocation("astro_miner");
    public static final ModelLayerLocation BUBBLE = createLocation("bubble");

    private static ModelLayerLocation createLocation(String path, String model) {
        return new ModelLayerLocation(Constants.id(path), model);
    }

    private static ModelLayerLocation createLocation(String path) {
        return createLocation(path, "main");
    }
}
