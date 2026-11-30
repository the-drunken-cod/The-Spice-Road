package com.drunkencod.spice_road.compat.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;

import com.drunkencod.spice_road.soil.SoilAnalysis.Outcome;
import com.drunkencod.spice_road.spice.Tier;

class AnalysisWaypointTest {

    private static final BlockPos POS = new BlockPos(10, 64, -20);

    @Test
    void patternReplacesEveryPlaceholder() {
        assertEquals("spice:Wasabi", AnalysisWaypoint.name("spice:%s", "Wasabi"));
        assertEquals("Wasabi (Wasabi)", AnalysisWaypoint.name("%s (%s)", "Wasabi"));
    }

    @Test
    void patternWithoutPlaceholderIsKeptAsIs() {
        assertEquals("Soil", AnalysisWaypoint.name("Soil", "Wasabi"));
    }

    @Test
    void strayPercentSignDoesNotThrow() {
        assertEquals("100% Wasabi", AnalysisWaypoint.name("100% %s", "Wasabi"));
    }

    @Test
    void blankOrMissingPatternFallsBackToTheDefault() {
        assertEquals("spice:Wasabi", AnalysisWaypoint.name("", "Wasabi"));
        assertEquals("spice:Wasabi", AnalysisWaypoint.name("   ", "Wasabi"));
        assertEquals("spice:Wasabi", AnalysisWaypoint.name(null, "Wasabi"));
    }

    @Test
    void surroundingWhitespaceIsStripped() {
        assertEquals("Wasabi", AnalysisWaypoint.name(" %s ", "Wasabi"));
    }

    @Test
    void initialsFollowTheOutcome() {
        assertEquals("W", AnalysisWaypoint.initials(Outcome.NAMED, "wasabi"));
        assertEquals("?", AnalysisWaypoint.initials(Outcome.UNKNOWN, "Unknown"));
        assertEquals("-", AnalysisWaypoint.initials(Outcome.NONE, "None"));
    }

    @Test
    void namedInitialsSurviveOddLabels() {
        assertEquals("S", AnalysisWaypoint.initials(Outcome.NAMED, ""));
        // A supplementary code point must not be split into a lone surrogate
        assertEquals("\uD835\uDC00", AnalysisWaypoint.initials(Outcome.NAMED, "\uD835\uDC00bc"));
    }

    @Test
    void unnamedOutcomesHaveFixedColors() {
        assertEquals(ChatFormatting.GRAY, AnalysisWaypoint.color(Outcome.UNKNOWN, null));
        assertEquals(ChatFormatting.DARK_GRAY, AnalysisWaypoint.color(Outcome.NONE, null));
    }

    @Test
    void namedColorIsTheTierColorAndAlwaysOneOfTheSixteen() {
        for (Tier tier : Tier.values()) {
            ChatFormatting color = AnalysisWaypoint.color(Outcome.NAMED, tier);
            assertEquals(tier.getRarity().color(), color);
            assertTrue(color.isColor(), tier + " must have a real color so every map can show it");
        }
    }

    @Test
    void namedWithoutATierIsGray() {
        assertEquals(ChatFormatting.GRAY, AnalysisWaypoint.color(Outcome.NAMED, null));
    }

    @Test
    void shownFlagIsInvertedIntoHidden() {
        assertFalse(AnalysisWaypoint.of(Outcome.UNKNOWN, null, POS, "Unknown", "spice:%s", true).hidden());
        assertTrue(AnalysisWaypoint.of(Outcome.UNKNOWN, null, POS, "Unknown", "spice:%s", false).hidden());
    }

    @Test
    void ofAssemblesAllParts() {
        Tier tier = Tier.values()[0];
        AnalysisWaypoint waypoint = AnalysisWaypoint.of(Outcome.NAMED, tier, POS, "Wasabi", "spice:%s", false);
        assertEquals(POS, waypoint.pos());
        assertEquals("spice:Wasabi", waypoint.name());
        assertEquals("W", waypoint.initials());
        assertEquals(tier.getRarity().color(), waypoint.color());
        assertTrue(waypoint.hidden());
    }
}
