package com.drunkencod.spice_road.advancement;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.resources.ResourceLocation;

import com.drunkencod.spice_road.Constants;

class SpiceDiscoveredTriggerTest {

    private static final ResourceLocation VANILLA = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "vanilla");
    private static final ResourceLocation SAFFRON = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "saffron");
    private static final ResourceLocation CUMIN = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "cumin");

    @Test
    void aSpiceCriterionNeedsThatSpice() {
        Optional<ResourceLocation> saffron = Optional.of(SAFFRON);
        assertTrue(SpiceDiscoveredTrigger.matches(saffron, MinMaxBounds.Ints.ANY, Set.of(SAFFRON, VANILLA)));
        assertFalse(SpiceDiscoveredTrigger.matches(saffron, MinMaxBounds.Ints.ANY, Set.of(VANILLA)));
        assertFalse(SpiceDiscoveredTrigger.matches(saffron, MinMaxBounds.Ints.ANY, Set.of()));
    }

    @Test
    void aCountCriterionNeedsEnoughDifferentSpices() {
        MinMaxBounds.Ints two = MinMaxBounds.Ints.atLeast(2);
        assertFalse(SpiceDiscoveredTrigger.matches(Optional.empty(), two, Set.of(VANILLA)));
        assertTrue(SpiceDiscoveredTrigger.matches(Optional.empty(), two, Set.of(VANILLA, SAFFRON)));
        assertTrue(SpiceDiscoveredTrigger.matches(Optional.empty(), two, Set.of(VANILLA, SAFFRON, CUMIN)));
    }

    @Test
    void bothMustHoldWhenBothAreGiven() {
        Optional<ResourceLocation> saffron = Optional.of(SAFFRON);
        MinMaxBounds.Ints two = MinMaxBounds.Ints.atLeast(2);
        assertFalse(SpiceDiscoveredTrigger.matches(saffron, two, Set.of(SAFFRON)));
        assertFalse(SpiceDiscoveredTrigger.matches(saffron, two, Set.of(VANILLA, CUMIN)));
        assertTrue(SpiceDiscoveredTrigger.matches(saffron, two, Set.of(SAFFRON, CUMIN)));
    }
}
