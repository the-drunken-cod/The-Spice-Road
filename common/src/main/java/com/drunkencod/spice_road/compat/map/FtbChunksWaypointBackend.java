package com.drunkencod.spice_road.compat.map;

import java.util.Optional;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import dev.ftb.mods.ftbchunks.api.FTBChunksAPI;
import dev.ftb.mods.ftbchunks.api.client.waypoint.Waypoint;
import dev.ftb.mods.ftbchunks.api.client.waypoint.WaypointManager;

/**
 * Creates Analysis Waypoints in FTB Chunks, through its public client API. Never
 * touch this class unless {@link MapMod#FTB_CHUNKS} is loaded.
 * <p>
 * FTB Chunks keeps one waypoint per block, so an analysis whose centroid is
 * exactly where one already is leaves nothing new there.
 */
final class FtbChunksWaypointBackend implements MapWaypointBackend {

    @Override
    public boolean add(ResourceKey<Level> dimension, AnalysisWaypoint waypoint) {
        Optional<WaypointManager> manager = FTBChunksAPI.clientApi().getWaypointManager(dimension);
        if (manager.isEmpty())
            return false;
        Waypoint created = manager.get().addWaypointAt(waypoint.pos(), waypoint.name());
        Integer rgb = waypoint.color().getColor();
        if (rgb != null)
            created.setColor(rgb);
        created.setHidden(waypoint.hidden());
        return true;
    }
}
