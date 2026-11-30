package com.drunkencod.spice_road.compat.map;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * Creates Analysis Waypoints in one map mod. An implementation touches that
 * mod's classes, so it must only be loaded once the mod is known to be
 * installed, and every call is guarded by {@link AnalysisWaypoints}.
 */
interface MapWaypointBackend {

    /**
     * Creates a waypoint. Only called on the client, and only for the dimension
     * the player is in.
     *
     * @param dimension The dimension the waypoint belongs to.
     * @param waypoint  What to create.
     * @return Whether the map mod took the waypoint. {@code false} if it isn't
     *         ready to, e.g. before it has loaded a world.
     */
    boolean add(ResourceKey<Level> dimension, AnalysisWaypoint waypoint);
}
