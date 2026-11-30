package com.drunkencod.spice_road.compat.map;

import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;

import com.drunkencod.spice_road.soil.SoilAnalysis;
import com.drunkencod.spice_road.spice.Tier;

/**
 * What an Analysis Waypoint looks like, independent of the map mod it is
 * created in.
 *
 * @param pos      Where it goes.
 * @param name     Its name.
 * @param initials The one or two characters some maps draw on the marker.
 * @param color    Its color, always one of the sixteen chat colors, so every
 *                 map mod can show it exactly.
 * @param hidden   Whether it starts out hidden.
 */
public record AnalysisWaypoint(BlockPos pos, String name, String initials, ChatFormatting color, boolean hidden) {

    /** The name pattern a freshly written config gets. */
    public static final String DEFAULT_NAME_PATTERN = "spice:%s";

    private static final String UNKNOWN_INITIALS = "?";
    private static final String NONE_INITIALS = "-";
    private static final String FALLBACK_INITIALS = "S";

    /**
     * @param outcome What the analysis said.
     * @param tier    The named Spice's Tier; only read for
     *                {@link SoilAnalysis.Outcome#NAMED}.
     * @param pos     The centroid of the samples.
     * @param label   What stands in for {@code %s}: the Spice's name, "Unknown"
     *                or "None".
     * @param pattern The configured name pattern. Falls back to
     *                {@link #DEFAULT_NAME_PATTERN} if blank.
     * @param shown   Whether the waypoint starts out visible.
     * @return The waypoint to create.
     */
    public static AnalysisWaypoint of(SoilAnalysis.Outcome outcome, @Nullable Tier tier, BlockPos pos, String label,
            @Nullable String pattern, boolean shown) {
        return new AnalysisWaypoint(pos.immutable(), name(pattern, label), initials(outcome, label),
                color(outcome, tier), !shown);
    }

    /**
     * @param pattern The configured name pattern, possibly blank.
     * @param label   What stands in for every {@code %s}.
     * @return The name. Plain replacement rather than a format call, so a stray
     *         {@code %} in the pattern can't throw. Never blank.
     */
    static String name(@Nullable String pattern, String label) {
        String effective = pattern == null || pattern.isBlank() ? DEFAULT_NAME_PATTERN : pattern;
        String name = effective.replace("%s", label).strip();
        return name.isEmpty() ? label : name;
    }

    /**
     * @param outcome What the analysis said.
     * @param label   The Spice's name, if named.
     * @return The initials: the name's first letter, {@code ?} for an unknown
     *         Spice and {@code -} for none.
     */
    static String initials(SoilAnalysis.Outcome outcome, String label) {
        return switch (outcome) {
            case UNKNOWN -> UNKNOWN_INITIALS;
            case NONE -> NONE_INITIALS;
            case NAMED -> label.isBlank() ? FALLBACK_INITIALS
                    : new String(Character.toChars(label.codePointAt(0))).toUpperCase(Locale.ROOT);
        };
    }

    /**
     * @param outcome What the analysis said.
     * @param tier    The named Spice's Tier, if named.
     * @return The Spice's Tier color for a named Spice, gray for an unknown one
     *         and dark gray for none.
     */
    static ChatFormatting color(SoilAnalysis.Outcome outcome, @Nullable Tier tier) {
        return switch (outcome) {
            case UNKNOWN -> ChatFormatting.GRAY;
            case NONE -> ChatFormatting.DARK_GRAY;
            case NAMED -> tier == null ? ChatFormatting.GRAY : tier.getRarity().color();
        };
    }
}
