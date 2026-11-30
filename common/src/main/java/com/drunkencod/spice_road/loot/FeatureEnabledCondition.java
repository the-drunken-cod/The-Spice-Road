package com.drunkencod.spice_road.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import com.drunkencod.spice_road.config.ModFeature;
import com.drunkencod.spice_road.registry.ModLootConditions;

/**
 * Loot condition passing while the common config allows the given
 * {@link ModFeature}, as {@code {"condition": "spice_road:feature_enabled", "feature": "<name>"}}.
 * Evaluated whenever loot is rolled, so it lets a loot table skip an item
 * whose feature is switched off. The load condition of the same name is for
 * whole data files.
 *
 * @param feature The feature whose toggle is checked.
 */
public record FeatureEnabledCondition(ModFeature feature) implements LootItemCondition {

    /** Codec of this condition's JSON fields. */
    public static final MapCodec<FeatureEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(ModFeature.CODEC.fieldOf("feature").forGetter(FeatureEnabledCondition::feature))
                    .apply(instance, FeatureEnabledCondition::new));

    @Override
    public LootItemConditionType getType() {
        return ModLootConditions.FEATURE_ENABLED.get();
    }

    @Override
    public boolean test(LootContext lootContext) {
        return feature.isEnabled();
    }
}
