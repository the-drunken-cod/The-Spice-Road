package com.drunkencod.spice_road.compat.map;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.platform.Services;
import com.drunkencod.spice_road.soil.AnalysisWaypointPayload;
import com.drunkencod.spice_road.soil.SoilAnalysis;
import com.drunkencod.spice_road.spice.Spice;

/**
 * Client-side: turns a finished Soil Analyzer analysis into an Analysis
 * Waypoint in every installed and enabled {@link MapMod}, as that map mod's
 * config says.
 * <p>
 * The map mods have no stable API (Xaero's Minimap has none at all), so each
 * is reached through one {@link MapWaypointBackend} that is only loaded when
 * the mod is installed. If a backend ever fails, e.g. because the map mod
 * changed internally, it is logged once and switched off until the game
 * restarts; nothing else is affected.
 */
public final class AnalysisWaypoints {

    private static final String LABEL_KEY_PREFIX = Constants.MOD_ID + ".waypoint.analysis.";

    private static final Map<MapMod, MapWaypointBackend> BACKENDS = new EnumMap<>(MapMod.class);
    private static final Set<MapMod> FAILED = EnumSet.noneOf(MapMod.class);

    private AnalysisWaypoints() {
    }

    /**
     * Creates the waypoint for a received analysis result, wherever the config
     * allows it.
     *
     * @param payload What the server said the analysis told the player.
     */
    public static void create(AnalysisWaypointPayload payload) {
        ClientLevel level = Minecraft.getInstance().level;
        // Nothing to create if the player left the dimension since the analysis finished
        if (level == null || !level.dimension().equals(payload.dimension()))
            return;

        SoilAnalysis.Outcome outcome = payload.outcome();
        Spice spice = outcome == SoilAnalysis.Outcome.NAMED ? Spice.byId(payload.spiceId()) : null;
        Item item = spice == null ? null : SoilAnalysis.tooltipItem(spice);
        // A name this client can't show is as good as no name
        if (outcome == SoilAnalysis.Outcome.NAMED && item == null)
            outcome = SoilAnalysis.Outcome.UNKNOWN;
        String label = label(outcome, item);
        for (MapMod map : MapMod.values()) {
            if (!map.isEnabled() || !map.isLoaded() || FAILED.contains(map)
                    || !Services.CONFIG.isAnalysisWaypointCreated(map, outcome))
                continue;
            // The name and visibility are per map mod, so each gets a waypoint of its own
            AnalysisWaypoint waypoint = AnalysisWaypoint.of(outcome, spice == null ? null : spice.getTier(),
                    payload.pos(), label, Services.CONFIG.getAnalysisWaypointNamePattern(map),
                    Services.CONFIG.isAnalysisWaypointEnabledOnCreation(map));
            addTo(map, payload, waypoint);
        }
    }

    /**
     * @param outcome What the analysis said.
     * @param item    The item that stands for the named Spice, see
     *                {@link SoilAnalysis#tooltipItem}.
     * @return What stands in for {@code %s} in the name pattern, in the player's
     *         language.
     */
    private static String label(SoilAnalysis.Outcome outcome, @Nullable Item item) {
        if (outcome == SoilAnalysis.Outcome.NAMED && item != null)
            return new ItemStack(item).getHoverName().getString();
        return Component.translatable(LABEL_KEY_PREFIX + (outcome == SoilAnalysis.Outcome.NONE ? "none" : "unknown"))
                .getString();
    }

    private static void addTo(MapMod map, AnalysisWaypointPayload payload, AnalysisWaypoint waypoint) {
        try {
            MapWaypointBackend backend = BACKENDS.computeIfAbsent(map, AnalysisWaypoints::backendOf);
            if (!backend.add(payload.dimension(), waypoint))
                Constants.LOG.debug("{} wasn't ready for an Analysis Waypoint", map.getModId());
        } catch (Exception | LinkageError e) {
            // Anything from the map mod's side, e.g. a method that moved in an update
            FAILED.add(map);
            Constants.LOG.warn("Couldn't create an Analysis Waypoint in {}, so none will be created there until the "
                    + "game restarts. It may have changed in an update this mod doesn't know about yet.",
                    map.getModId(), e);
        }
    }

    private static MapWaypointBackend backendOf(MapMod map) {
        return switch (map) {
            case XAEROS_MINIMAP -> new XaeroWaypointBackend();
            case FTB_CHUNKS -> new FtbChunksWaypointBackend();
        };
    }
}
