package com.drunkencod.spice_road.stats;

import java.util.Collections;
import java.util.Set;

import net.minecraft.resources.ResourceLocation;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.spice.Spice;

/**
 * The client's copy of the Spices its player has discovered, as last received in a
 * {@link DiscoveredSpicesSync}. Empty until the first payload arrives.
 */
public final class ClientDiscoveredSpices {

    private static volatile Set<ResourceLocation> discovered = Set.of();

    private ClientDiscoveredSpices() {
    }

    /** @param items The item IDs of the Spices the player has discovered, replacing the previous set. */
    static void set(Set<ResourceLocation> items) {
        discovered = Collections.unmodifiableSet(items);
    }

    /**
     * @param spice A built-in Spice.
     * @return Whether the player has discovered it.
     */
    public static boolean isDiscovered(Spice spice) {
        return discovered.contains(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, spice.getId()));
    }
}
