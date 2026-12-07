package com.drunkencod.spice_road.advancement;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

/**
 * Datapack-configurable criterion firing when a {@code ServerPlayer}
 * successfully spawns a spice plant satellite with a Biostimulant.
 * Registered as {@code spice_road:satellite_spawned}.
 */
public class SatelliteSpawnedTrigger extends SimpleCriterionTrigger<SatelliteSpawnedTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    /** @param player The player who spawned the satellite. */
    public void trigger(ServerPlayer player) {
        this.trigger(player, triggerInstance -> true);
    }

    /** @param player Restricts who spawned the satellite. */
    public record TriggerInstance(Optional<ContextAwarePredicate> player)
            implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player))
                .apply(instance, TriggerInstance::new));

        /** @return A datagen-ready criterion for {@code spice_road:satellite_spawned}. */
        public static Criterion<TriggerInstance> satelliteSpawned() {
            return ModCriteriaTriggers.SATELLITE_SPAWNED.get()
                    .createCriterion(new TriggerInstance(Optional.empty()));
        }
    }
}
