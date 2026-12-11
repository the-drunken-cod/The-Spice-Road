package com.drunkencod.spice_road.registry;

import java.util.function.Supplier;

import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import com.drunkencod.spice_road.loot.ConnectedPlayerCondition;
import com.drunkencod.spice_road.loot.FeatureEnabledCondition;
import com.drunkencod.spice_road.loot.SpiceMapLootEnabledCondition;
import com.drunkencod.spice_road.platform.Services;

/**
 * Custom {@link LootItemConditionType}s, via {@link Services#REGISTRY}.
 */
public final class ModLootConditions {

    /** {@code spice_road:spice_map_loot_enabled} - see {@link SpiceMapLootEnabledCondition}. */
    public static final Supplier<LootItemConditionType> SPICE_MAP_LOOT_ENABLED = Services.REGISTRY
            .registerLootConditionType("spice_map_loot_enabled",
                    () -> new LootItemConditionType(SpiceMapLootEnabledCondition.CODEC));

    /** {@code spice_road:connected_player} - see {@link ConnectedPlayerCondition}. */
    public static final Supplier<LootItemConditionType> CONNECTED_PLAYER = Services.REGISTRY
            .registerLootConditionType("connected_player",
                    () -> new LootItemConditionType(ConnectedPlayerCondition.CODEC));

    /** {@code spice_road:feature_enabled} - see {@link FeatureEnabledCondition}. */
    public static final Supplier<LootItemConditionType> FEATURE_ENABLED = Services.REGISTRY
            .registerLootConditionType("feature_enabled",
                    () -> new LootItemConditionType(FeatureEnabledCondition.CODEC));

    private ModLootConditions() {
    }

    /**
     * No-op other than forcing this class (and therefore
     * {@link #SPICE_MAP_LOOT_ENABLED}'s static initializer) to load.
     */
    public static void register() {
    }
}
