package com.drunkencod.spice_road.psychrometer;

import org.jetbrains.annotations.Nullable;

import net.minecraft.network.chat.Component;

/** Whether a Psychrometer may take a reading, and if not, why. */
public enum PsychrometerCheck {

    /** The reading may be taken. */
    OK(null),
    /** The Psychrometer is switched off in the config. */
    DISABLED("disabled"),
    /** The Psychrometer hasn't been soaked in water. */
    DRY("dry"),
    /**
     * The player is below the world generation surface or the water level, with
     * something other than air above them.
     */
    BELOW_SURFACE("below_surface");

    private static final String KEY_PREFIX = "spice_road.message.psychrometer.";

    @Nullable
    private final String key;

    PsychrometerCheck(@Nullable String key) {
        this.key = key;
    }

    /**
     * @return The message telling the player why the reading was refused, or
     *         an empty component for {@link #OK}.
     */
    public Component message() {
        return key == null ? Component.empty() : Component.translatable(KEY_PREFIX + key);
    }
}
