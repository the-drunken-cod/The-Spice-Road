package com.drunkencod.spice_road.advancement;

import java.util.Optional;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Datapack-configurable criterion that is satisfied while a
 * {@code ServerPlayer} has discovered a given Spice, a number of different
 * Spices, or both. Fires on every discovery scan rather than only when
 * something new turns up, so players who qualified before an advancement
 * existed still get it. Registered as {@code spice_road:spice_discovered}.
 */
public class SpiceDiscoveredTrigger extends SimpleCriterionTrigger<SpiceDiscoveredTrigger.TriggerInstance> {

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    /**
     * @param player     The player whose discoveries to check.
     * @param discovered The IDs of the raw items of every Spice {@code player}
     *                   has discovered.
     */
    public void trigger(ServerPlayer player, Set<ResourceLocation> discovered) {
        this.trigger(player, triggerInstance -> triggerInstance.matches(discovered));
    }

    /**
     * @param spice      The Spice that must have been discovered; empty
     *                   requires none in particular.
     * @param count      The bounds the number of discovered Spices must be in.
     * @param discovered The IDs of the raw items of the Spices a player has
     *                   discovered.
     * @return Whether both the {@code spice} and the {@code count}, where
     *         given, hold.
     */
    static boolean matches(Optional<ResourceLocation> spice, MinMaxBounds.Ints count,
            Set<ResourceLocation> discovered) {
        if (spice.isPresent() && !discovered.contains(spice.get()))
            return false;
        return count.matches(discovered.size());
    }

    public record TriggerInstance(
            Optional<ContextAwarePredicate> player,
            Optional<ResourceLocation> spice,
            MinMaxBounds.Ints count) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                ResourceLocation.CODEC.optionalFieldOf("spice").forGetter(TriggerInstance::spice),
                MinMaxBounds.Ints.CODEC.optionalFieldOf("count", MinMaxBounds.Ints.ANY)
                        .forGetter(TriggerInstance::count))
                .apply(instance, TriggerInstance::new));

        /**
         * @param spice The ID of the raw item of the Spice that must have been
         *              discovered, e.g. {@code spice_road:cinnamon}.
         * @return A datagen-ready criterion for {@code spice_road:spice_discovered}
         *         that needs that one Spice.
         */
        public static Criterion<TriggerInstance> spiceDiscovered(ResourceLocation spice) {
            return ModCriteriaTriggers.SPICE_DISCOVERED.get().createCriterion(
                    new TriggerInstance(Optional.empty(), Optional.of(spice), MinMaxBounds.Ints.ANY));
        }

        /**
         * @param min The least number of different Spices that must have been
         *            discovered.
         * @return A datagen-ready criterion for {@code spice_road:spice_discovered}
         *         that needs at least {@code min} Spices, any of them.
         */
        public static Criterion<TriggerInstance> spicesDiscovered(int min) {
            return ModCriteriaTriggers.SPICE_DISCOVERED.get().createCriterion(
                    new TriggerInstance(Optional.empty(), Optional.empty(), MinMaxBounds.Ints.atLeast(min)));
        }

        /**
         * @param discovered The IDs of the raw items of the Spices a player has
         *                   discovered.
         * @return Whether this criterion is satisfied by them.
         */
        public boolean matches(Set<ResourceLocation> discovered) {
            return SpiceDiscoveredTrigger.matches(spice, count, discovered);
        }
    }
}
