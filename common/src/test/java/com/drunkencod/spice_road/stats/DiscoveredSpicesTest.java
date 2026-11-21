package com.drunkencod.spice_road.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.minecraft.resources.ResourceLocation;

import com.drunkencod.spice_road.Constants;

class DiscoveredSpicesTest {

    private static final UUID ALICE = UUID.randomUUID();
    private static final UUID BOB = UUID.randomUUID();

    private static final ResourceLocation VANILLA = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "vanilla");
    private static final ResourceLocation SAFFRON = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "saffron");
    private static final ResourceLocation DATAPACK = ResourceLocation.fromNamespaceAndPath("some_pack", "pepper");

    @Test
    void aSpiceIsNewOnlyTheFirstTime() {
        DiscoveredSpices discovered = new DiscoveredSpices();
        assertTrue(discovered.add(ALICE, VANILLA));
        assertFalse(discovered.add(ALICE, VANILLA));
        assertTrue(discovered.add(ALICE, SAFFRON));
        assertEquals(2, discovered.count(ALICE));
    }

    @Test
    void playersAreCountedSeparately() {
        DiscoveredSpices discovered = new DiscoveredSpices();
        discovered.add(ALICE, VANILLA);
        assertTrue(discovered.add(BOB, VANILLA));
        assertEquals(0, discovered.count(UUID.randomUUID()));
    }

    @Test
    void datapackSpicesAreRecordedLikeBuiltInOnes() {
        DiscoveredSpices discovered = new DiscoveredSpices();
        assertTrue(discovered.add(ALICE, DATAPACK));
        assertTrue(discovered.itemsOf(ALICE).contains(DATAPACK));
    }

    @Test
    void allDiscoveredNeedsEverySpiceAndAtLeastOne() {
        DiscoveredSpices discovered = new DiscoveredSpices();
        List<ResourceLocation> all = List.of(VANILLA, SAFFRON, DATAPACK);
        assertFalse(discovered.hasDiscoveredAll(ALICE, all));
        discovered.add(ALICE, VANILLA);
        discovered.add(ALICE, SAFFRON);
        assertFalse(discovered.hasDiscoveredAll(ALICE, all));
        discovered.add(ALICE, DATAPACK);
        assertTrue(discovered.hasDiscoveredAll(ALICE, all));
        assertFalse(discovered.hasDiscoveredAll(BOB, all));
        assertFalse(discovered.hasDiscoveredAll(ALICE, List.of()));
    }

    @Test
    void bareIdsFromOlderWorldsBelongToTheMod() {
        assertEquals(VANILLA, DiscoveredSpices.parseId("vanilla"));
        assertEquals(DATAPACK, DiscoveredSpices.parseId("some_pack:pepper"));
        assertNull(DiscoveredSpices.parseId("Not Valid"));
    }
}
