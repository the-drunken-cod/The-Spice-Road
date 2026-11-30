package com.drunkencod.spice_road.grinder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.drunkencod.spice_road.grinder.MixUsePlanner.Jars;
import com.drunkencod.spice_road.grinder.MixUsePlanner.Plan;
import com.drunkencod.spice_road.grinder.MixUsePlanner.Take;

class MixUsePlannerTest {

    @Test
    void aPartOfAJarLeavesTheRestOfItsUses() {
        Plan plan = MixUsePlanner.plan(List.of(new Jars(0, 4, 2)), 1);
        assertNotNull(plan);
        assertEquals(List.of(new Take(0, 4, 1)), plan.takes());
        assertEquals(Map.of(3, 1), plan.leftovers());
    }

    @Test
    void usedUpJarsLeaveEmptyJars() {
        Plan plan = MixUsePlanner.plan(List.of(new Jars(0, 4, 2)), 8);
        assertNotNull(plan);
        assertEquals(List.of(new Take(0, 4, 2)), plan.takes());
        assertEquals(Map.of(0, 2), plan.leftovers());
    }

    @Test
    void partlyUsedJarsGoFirst() {
        Plan plan = MixUsePlanner.plan(List.of(new Jars(0, 4, 3), new Jars(1, 2, 1)), 3);
        assertNotNull(plan);
        assertEquals(List.of(new Take(1, 2, 1), new Take(0, 4, 1)), plan.takes());
        assertEquals(Map.of(0, 1, 3, 1), plan.leftovers());
    }

    @Test
    void equalJarsAreTakenInTheOrderGiven() {
        Plan plan = MixUsePlanner.plan(List.of(new Jars(0, 1, 2), new Jars(1, 1, 5)), 4);
        assertNotNull(plan);
        assertEquals(List.of(new Take(0, 1, 2), new Take(1, 1, 2)), plan.takes());
        assertEquals(Map.of(0, 4), plan.leftovers());
    }

    @Test
    void notEnoughUsesGivesNoPlan() {
        assertNull(MixUsePlanner.plan(List.of(new Jars(0, 4, 1), new Jars(1, 2, 1)), 7));
        assertNull(MixUsePlanner.plan(List.of(), 1));
    }
}
