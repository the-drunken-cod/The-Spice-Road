package com.drunkencod.spice_road.compat.map;

import com.drunkencod.spice_road.platform.Services;

/**
 * A map mod that Analysis Waypoints can be created in. Each has a section of
 * its own in the client config, where it can be switched off and customized.
 * <p>
 * Safe to load without any map mod installed, since the config schema
 * references it.
 */
public enum MapMod {

    /** FTB Chunks. */
    FTB_CHUNKS("ftbchunks", "ftbChunks"),
    /** Xaero's Minimap. */
    XAEROS_MINIMAP("xaerominimap", "xaerosMinimap");

    private final String modId;
    private final String configKey;

    MapMod(String modId, String configKey) {
        this.modId = modId;
        this.configKey = configKey;
    }

    /** @return The mod's ID as the mod loader knows it. */
    public String getModId() {
        return modId;
    }

    /** @return The key of the mod's section within the waypoint config section. */
    public String getConfigKey() {
        return configKey;
    }

    /** @return Whether the mod is installed. */
    public boolean isLoaded() {
        return Services.PLATFORM.isModLoaded(modId);
    }

    /** @return Whether the client config allows creating waypoints in this mod. */
    public boolean isEnabled() {
        return Services.CONFIG.isAnalysisWaypointMapEnabled(this);
    }
}
