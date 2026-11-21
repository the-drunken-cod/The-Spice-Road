package com.drunkencod.spice_road.block;

import net.minecraft.util.RandomSource;

/**
 * Shared growth-speed scaling for Spice Plant and Spice Tree blocks whose
 * vanilla parent class owns the actual growth-chance formula.
 */
public final class SpiceGrowth {

    /** Growth stages of vanilla wheat, the reference for a {@code 1.0} growth speed. */
    public static final int VANILLA_CROP_STAGES = 7;

    private SpiceGrowth() {
    }

    /**
     * Converts a growth-speed multiplier into one that applies per growth stage,
     * so a Spice with few stages takes about as long to fully grow as one with
     * many. At {@code 1.0}, a block of any stage count then takes roughly as
     * long as vanilla wheat ({@value #VANILLA_CROP_STAGES} stages) to ripen.
     *
     * @param multiplier The configured growth-speed multiplier.
     * @param stages     The number of growth stages the block advances through.
     * @return The multiplier to apply to every single stage.
     */
    public static double perStage(double multiplier, int stages) {
        return multiplier * stages / VANILLA_CROP_STAGES;
    }

    /**
     * Scales a vanilla growth roll by a speed multiplier (see
     * {@code IConfigHelper#getSpicePlantGrowthSpeedMultiplier}) by performing
     * it once per whole multiplier unit, plus once more with probability equal
     * to the fractional remainder. Each roll is an independent shot at vanilla's
     * own growth check, so this raises/lowers the odds of growing this tick
     * without duplicating vanilla's growth-chance formula.
     *
     * @param multiplier  The growth-speed multiplier. Values {@code <= 0}
     *                    disable growth entirely.
     * @param random      The random source of the ticking level.
     * @param growthRoll  One vanilla growth roll, e.g. a {@code super.randomTick}
     *                    call. Should be passed the originally ticked state rather
     *                    than re-reading it, so extra rolls raise the odds of the
     *                    same transition instead of compounding (and never run
     *                    against a block that has since been replaced).
     */
    public static void rollScaled(double multiplier, RandomSource random, Runnable growthRoll) {
        if (multiplier <= 0)
            return;

        int guaranteedRolls = (int) multiplier;
        double bonusRollChance = multiplier - guaranteedRolls;

        for (int i = 0; i < guaranteedRolls; i++)
            growthRoll.run();

        if (bonusRollChance > 0 && random.nextDouble() < bonusRollChance)
            growthRoll.run();
    }
}
