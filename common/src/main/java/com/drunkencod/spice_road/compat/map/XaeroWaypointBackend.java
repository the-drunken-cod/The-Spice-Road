package com.drunkencod.spice_road.compat.map;

import java.io.IOException;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.BuiltInHudModules;
import xaero.hud.minimap.module.MinimapSession;
import xaero.hud.minimap.waypoint.WaypointColor;
import xaero.hud.minimap.waypoint.WaypointPurpose;
import xaero.hud.minimap.waypoint.set.WaypointSet;
import xaero.hud.minimap.world.MinimapWorld;

import com.drunkencod.spice_road.Constants;

/**
 * Creates Analysis Waypoints in Xaero's Minimap, in the waypoint set that is
 * currently selected.
 * <p>
 * Xaero's has no API, so this uses its internal classes the way its own
 * death-point handler does. Those can move between releases; that is what the
 * guard in {@link AnalysisWaypoints} is for. Never touch this class unless
 * {@link MapMod#XAEROS_MINIMAP} is loaded.
 */
final class XaeroWaypointBackend implements MapWaypointBackend {

    @Override
    public boolean add(ResourceKey<Level> dimension, AnalysisWaypoint waypoint) {
        MinimapSession session = BuiltInHudModules.MINIMAP.getCurrentSession();
        if (session == null)
            return false;
        MinimapWorld world = session.getWorldManager().getCurrentWorld();
        if (world == null)
            return false;
        // The current world is the one of the dimension the player is in, which the caller already checked
        if (world.getDimId() != null && !world.getDimId().equals(dimension))
            return false;
        WaypointSet set = world.getCurrentWaypointSet();
        if (set == null)
            return false;

        BlockPos pos = waypoint.pos();
        Waypoint created = new Waypoint(pos.getX(), pos.getY(), pos.getZ(), waypoint.name(), waypoint.initials(),
                colorOf(waypoint.color()), WaypointPurpose.NORMAL);
        created.setDisabled(waypoint.hidden());
        set.add(created);
        try {
            session.getWorldManagerIO().saveWorld(world);
        } catch (IOException e) {
            // The waypoint is in the minimap already, and Xaero's saves again when the world is left
            Constants.LOG.warn("Xaero's Minimap couldn't save its waypoints after adding an Analysis Waypoint", e);
        }
        return true;
    }

    /**
     * @param color One of the sixteen chat colors.
     * @return Xaero's waypoint color with the same chat format character, which
     *         is all of the sixteen Xaero's has.
     */
    private static WaypointColor colorOf(ChatFormatting color) {
        for (WaypointColor candidate : WaypointColor.values()) {
            if (candidate.getFormat() == color.getChar())
                return candidate;
        }
        return WaypointColor.fromIndex(color.getId());
    }
}
