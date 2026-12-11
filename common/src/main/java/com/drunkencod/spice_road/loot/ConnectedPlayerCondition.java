package com.drunkencod.spice_road.loot;

import java.util.Set;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.MapCodec;

import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import com.drunkencod.spice_road.block.SpiceHarvesting;
import com.drunkencod.spice_road.registry.ModLootConditions;

/**
 * Loot condition passing only when the entity that caused the loot is a
 * genuinely connected player, per the Hand-Pick Requirement's player-list
 * check. Pistons, water, explosions and simulated players (Create's Deployer
 * and the like) have no such entity, so they fail it.
 */
public enum ConnectedPlayerCondition implements LootItemCondition {

    INSTANCE;

    /** Codec of this parameterless condition. */
    public static final MapCodec<ConnectedPlayerCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public LootItemConditionType getType() {
        return ModLootConditions.CONNECTED_PLAYER.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.THIS_ENTITY);
    }

    @Override
    public boolean test(LootContext lootContext) {
        return SpiceHarvesting.isConnectedPlayer(lootContext.getParamOrNull(LootContextParams.THIS_ENTITY));
    }

    /**
     * @return A builder for this condition, ready to pass to
     *         {@code LootPool.Builder#when}.
     */
    public static LootItemCondition.Builder connectedPlayer() {
        return () -> INSTANCE;
    }
}
