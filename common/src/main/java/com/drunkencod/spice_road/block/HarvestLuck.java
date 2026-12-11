package com.drunkencod.spice_road.block;

import org.jetbrains.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import com.drunkencod.spice_road.platform.Services;

/**
 * Harvest Luck: how a harvesting player's Luck changes the Spice yield of a
 * harvest. Shared by the Java harvest paths and the custom loot function of
 * the break loot tables, so both read the same live config. It never affects
 * planting items.
 */
public final class HarvestLuck {

    private HarvestLuck() {
    }

    /**
     * @param harvester The entity that harvested, if any.
     * @return The harvester's Luck, clamped to the configured cap in both
     *         directions; {@code 0} if it isn't a player.
     */
    public static float of(@Nullable Entity harvester) {
        if (!(harvester instanceof Player player))
            return 0.0F;

        float cap = Services.CONFIG.getHarvestLuckMaxLevel();
        return Mth.clamp(player.getLuck(), -cap, cap);
    }

    /**
     * Rolls the number of items a harvest yields: one, unless the harvester's
     * Luck interferes. With a chance of {@code yieldBonus * |luck|}, Luck
     * yields one extra item per whole level, while Bad Luck yields nothing.
     * The yield therefore never exceeds the configured Luck cap plus one.
     *
     * @param random    The random source to roll with.
     * @param harvester The entity that harvested, if any.
     * @return The number of items to drop, never negative.
     */
    public static int rollYield(RandomSource random, @Nullable Entity harvester) {
        float luck = of(harvester);
        if (luck == 0.0F || random.nextDouble() >= Services.CONFIG.getHarvestLuckYieldBonus() * Math.abs(luck))
            return 1;

        return luck > 0.0F ? 1 + (int) luck : 0;
    }

}
