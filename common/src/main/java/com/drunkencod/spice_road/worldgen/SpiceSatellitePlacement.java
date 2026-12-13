package com.drunkencod.spice_road.worldgen;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

import com.drunkencod.spice_road.block.AquaticSpiceRhizomeBlock;
import com.drunkencod.spice_road.block.SpicePlantBlock;
import com.drunkencod.spice_road.block.SpicePlants;
import com.drunkencod.spice_road.block.SpiceSaplingBlock;
import com.drunkencod.spice_road.block.SpiceTree;
import com.drunkencod.spice_road.block.SpiceTrees;
import com.drunkencod.spice_road.block.SpiceVineBlock;
import com.drunkencod.spice_road.block.SpiceVines;
import com.drunkencod.spice_road.block.SpiceVines.RegisteredSpiceVine;
import com.drunkencod.spice_road.spice.Spice;

/**
 * Places a satellite-style patch of a resolved {@link Spice} at runtime (e.g.
 * from the Biostimulant), without carving ponds or oases. Trees become
 * saplings; vines attach to solid faces when possible.
 */
public final class SpiceSatellitePlacement {

    /** Default satellite plant attempts, matching {@code spice_heart_satellite}. */
    public static final int DEFAULT_TRIES = 15;

    /** Default horizontal spread, matching {@code spice_heart_satellite}. */
    public static final int DEFAULT_XZ_SPREAD = 5;

    /** Biostimulant horizontal spread - a tighter patch than worldgen satellites. */
    public static final int BIOSTIMULANT_XZ_SPREAD = 2;

    /**
     * Attempts made to place one sapling, or the single vine of a patch, which
     * stops at the first one that fits.
     */
    private static final int SINGLE_PLANT_TRIES = 12;

    private SpiceSatellitePlacement() {
    }

    /**
     * Places a satellite-sized patch of {@code spice} around {@code origin}.
     * {@code origin} is the clicked ground block; plants go above it (or in
     * the water column for Aquatic Spices).
     *
     * @param level  The server level to mutate.
     * @param random Placement randomness.
     * @param origin The ground block the Biostimulant was used on.
     * @param spice  The Spice to place.
     * @return Whether at least one block was placed.
     */
    public static boolean placePatch(ServerLevel level, RandomSource random, BlockPos origin, Spice spice) {
        return placePatch(level, random, origin, spice, DEFAULT_TRIES, DEFAULT_XZ_SPREAD);
    }

    /**
     * @param tries    How many placement attempts to make for plants, or for
     *                 saplings of a tree Spice (each one trying several spots
     *                 until it fits). A vine Spice places exactly one vine
     *                 instead, trying until it fits.
     * @param xzSpread Horizontal half-width of the patch, in blocks.
     * @return Whether at least one block was placed.
     * @see #placePatch(ServerLevel, RandomSource, BlockPos, Spice)
     */
    public static boolean placePatch(ServerLevel level, RandomSource random, BlockPos origin, Spice spice,
            int tries, int xzSpread) {
        SpiceTree tree = SpiceTrees.getRegistered().get(spice);
        if (tree != null)
            return placeSaplings(level, random, origin, tree.getSapling().get(), tries, xzSpread);

        RegisteredSpiceVine vine = SpiceVines.getRegistered().get(spice);
        if (vine != null)
            return placeVine(level, random, origin, vine.block().get(), xzSpread);

        SpicePlants.RegisteredSpicePlant plant = SpicePlants.getRegistered().get(spice);
        if (plant == null)
            return false;

        boolean placedAny = false;
        for (int i = 0; i < tries; i++) {
            BlockPos ground = randomGroundPos(random, origin, xzSpread);
            if (tryPlacePlant(level, random, ground, plant.worldgenBlock().get()))
                placedAny = true;
        }
        return placedAny;
    }

    // #region plants

    /**
     * Places one wild spice plant at a random age above {@code ground}, or
     * waterlogged in the water above it for Aquatic Spices.
     */
    private static boolean tryPlacePlant(ServerLevel level, RandomSource random, BlockPos ground,
            SpicePlantBlock block) {
        BlockState defaultState = block.defaultBlockState();
        BlockPos pos;
        if (block instanceof AquaticSpiceRhizomeBlock) {
            pos = findPlantableWater(level, ground);
            if (pos == null)
                return false;
            defaultState = defaultState.setValue(AquaticSpiceRhizomeBlock.WATERLOGGED, true);
        } else {
            pos = ground.above();
            if (!level.isEmptyBlock(pos))
                return false;
        }

        if (!block.canGenerateAt(defaultState, level, pos))
            return false;

        int age = random.nextInt(block.getMaxAge() + 1);
        BlockState state = defaultState.setValue(block.getAgeProperty(), age);
        if (block instanceof AquaticSpiceRhizomeBlock && level.getBlockState(pos.above())
                .is(AquaticSpiceRhizomeBlock.WATER_SURFACE_VEGETATION))
            level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        return level.setBlock(pos, state, Block.UPDATE_ALL);
    }

    /**
     * Looks for a one-deep water source on top of {@code ground}, suitable for
     * an Aquatic Spice.
     *
     * @return The water block's position, or {@code null} if there is none.
     */
    private static @Nullable BlockPos findPlantableWater(LevelAccessor level, BlockPos ground) {
        BlockPos waterPos = ground.above();
        BlockState state = level.getBlockState(waterPos);
        FluidState fluid = level.getFluidState(waterPos);
        boolean water = fluid.isSource() && fluid.is(AquaticSpiceRhizomeBlock.AQUATIC_SPICE_WATER)
                && state.getBlock() instanceof LiquidBlock;
        if (!water && !state.is(Blocks.ICE))
            return null;
        return waterPos;
    }

    // #region trees

    /**
     * Places up to {@code tries} saplings, each one searching for a spot that
     * fits before giving up.
     *
     * @return Whether at least one sapling was placed.
     */
    private static boolean placeSaplings(ServerLevel level, RandomSource random, BlockPos origin,
            SpiceSaplingBlock sapling, int tries, int xzSpread) {
        boolean placedAny = false;
        for (int i = 0; i < tries; i++) {
            if (placeSapling(level, random, origin, sapling, xzSpread))
                placedAny = true;
        }
        return placedAny;
    }

    /** @return Whether a sapling was placed at one of a few random spots. */
    private static boolean placeSapling(ServerLevel level, RandomSource random, BlockPos origin,
            SpiceSaplingBlock sapling, int xzSpread) {
        for (int i = 0; i < SINGLE_PLANT_TRIES; i++) {
            BlockPos ground = randomGroundPos(random, origin, xzSpread);
            BlockPos pos = ground.above();
            BlockState state = sapling.defaultBlockState();
            if (!level.isEmptyBlock(pos) || !state.canSurvive(level, pos))
                continue;
            if (level.setBlock(pos, state, Block.UPDATE_ALL))
                return true;
        }
        return false;
    }

    // #region vines

    /** @return Whether the one vine of the patch was placed. */
    private static boolean placeVine(ServerLevel level, RandomSource random, BlockPos origin,
            SpiceVineBlock vine, int xzSpread) {
        for (int i = 0; i < SINGLE_PLANT_TRIES; i++) {
            BlockPos ground = randomGroundPos(random, origin, xzSpread);
            BlockPos pos = ground.above();
            if (!level.isEmptyBlock(pos))
                continue;
            BlockState state = vineFacingSolid(level, pos, vine);
            if (state == null || !state.canSurvive(level, pos))
                continue;
            if (level.setBlock(pos, state, Block.UPDATE_ALL))
                return true;
        }
        return false;
    }

    /**
     * Builds a vine state attached to the first solid horizontal neighbour of
     * {@code pos}, or {@code null} if none can hold a vine.
     */
    private static @Nullable BlockState vineFacingSolid(LevelAccessor level, BlockPos pos, SpiceVineBlock vine) {
        for (Direction face : SpiceVineBlock.FACES) {
            if (face.getAxis() == Direction.Axis.Y)
                continue;
            BlockPos support = pos.relative(face);
            if (!level.getBlockState(support).isFaceSturdy(level, support, face.getOpposite()))
                continue;
            return vine.defaultBlockState().setValue(VineBlock.getPropertyForFace(face), true);
        }
        return null;
    }

    // #region helpers

    private static BlockPos randomGroundPos(RandomSource random, BlockPos origin, int spread) {
        int dx = random.nextInt(spread * 2 + 1) - spread;
        int dz = random.nextInt(spread * 2 + 1) - spread;
        return origin.offset(dx, 0, dz);
    }
}
