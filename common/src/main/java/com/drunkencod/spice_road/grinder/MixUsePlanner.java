package com.drunkencod.spice_road.grinder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

/**
 * Works out which jars to take a number of uses from, for spices with several
 * uses per item (a loose spice is one with a single use). Jars with the fewest
 * uses left go first, so partly used ones are finished before full ones are
 * started, and among equals the order the groups were given in decides. A jar
 * is taken whole; what is left of it after the uses it gave is what the player
 * gets back.
 */
public final class MixUsePlanner {

    private MixUsePlanner() {
    }

    /**
     * Identical jars in one place.
     *
     * @param source Identifies the place, such as the inventory or a storage.
     * @param uses   How many uses each jar has left, above zero.
     * @param count  How many jars there are.
     */
    public record Jars(int source, int uses, int count) {
    }

    /**
     * A plan to take jars from a group.
     *
     * @param source The place to take them from.
     * @param uses   How many uses each of the jars has left.
     * @param count  How many jars to take.
     */
    public record Take(int source, int uses, int count) {
    }

    /**
     * What to do to get the uses.
     *
     * @param takes     The jars to take.
     * @param leftovers How many jars have a number of uses left once the
     *                  taken ones gave theirs, by that number; zero stands
     *                  for the empty jars.
     */
    public record Plan(List<Take> takes, Map<Integer, Integer> leftovers) {
    }

    /**
     * @param groups The jars to choose from, in the order to prefer among
     *               groups with the same number of uses.
     * @param needed How many uses are needed, above zero.
     * @return The jars to take, or {@code null} if all of {@code groups} don't
     *         have that many uses.
     */
    public static @Nullable Plan plan(List<Jars> groups, int needed) {
        List<Jars> ordered = new ArrayList<>(groups);
        ordered.sort(Comparator.comparingInt(Jars::uses));
        int remaining = needed;
        List<Take> takes = new ArrayList<>();
        Map<Integer, Integer> leftovers = new LinkedHashMap<>();
        for (Jars group : ordered) {
            int taken = 0;
            while (remaining > 0 && taken < group.count()) {
                int used = Math.min(group.uses(), remaining);
                remaining -= used;
                leftovers.merge(group.uses() - used, 1, Integer::sum);
                taken++;
            }
            if (taken > 0)
                takes.add(new Take(group.source(), group.uses(), taken));
        }
        return remaining > 0 ? null : new Plan(takes, leftovers);
    }
}
