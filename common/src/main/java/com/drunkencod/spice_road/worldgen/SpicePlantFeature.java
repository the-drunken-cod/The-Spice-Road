package com.drunkencod.spice_road.worldgen;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.block.AquaticSpiceRhizomeBlock;
import com.drunkencod.spice_road.block.SpicePlantBlock;
import com.drunkencod.spice_road.block.SpicePlants;
import com.drunkencod.spice_road.block.SpiceTree;
import com.drunkencod.spice_road.block.SpiceTrees;
import com.drunkencod.spice_road.block.SpiceVines;
import com.drunkencod.spice_road.block.SpiceVines.RegisteredSpiceVine;
import com.drunkencod.spice_road.spice.Spice;
import com.drunkencod.spice_road.spice.dimension.SpiceDimension;
import com.drunkencod.spice_road.spice.dimension.SpiceDimensions;
import com.drunkencod.spice_road.spice.region.RegionHeart;
import com.drunkencod.spice_road.spice.region.RegionHeartSearch;
import com.drunkencod.spice_road.spice.region.SpiceRegionLayout;
import com.drunkencod.spice_road.spice.region.SpiceRegionResolver;

/**
 * Places a patch of Spice Plants, shaped by a {@link SpicePlantConfiguration}.
 * Which Spice appears is chosen by {@link SpiceRegionResolver} rather than a
 * fixed per-biome roster.
 * <p>
 * By default the Spice is resolved once at the origin, so a patch on a region
 * border never mixes Spices. Frequency comes from the placement modifiers,
 * not from this class. With {@link SpicePlantConfiguration#heartSpiceOnly()},
 * every plant is the Heart Spice of the origin's Spice Region instead, which
 * is how Heart Groves are generated.
 * <p>
 * If the patch's Spice grows as a tree, trees are placed instead, as many as
 * {@link SpicePlantConfiguration#trees()} rolls for the origin's biome, using
 * that tree's datapack-defined configured feature. A vine Spice is placed the
 * same way, via its Host Tree, whose decorators seed the vine itself.
 * <p>
 * An Aquatic Spice's plants only generate waterlogged, in water exactly one
 * block deep. {@link SpicePlantConfiguration#aquaticPond()} can carve that
 * water first, so a Heart Grove doesn't depend on finding any. Likewise,
 * {@link SpicePlantConfiguration#oasis()} can carve an oasis with a
 * spice-growable shore wherever the ground can't grow other Spices, e.g. in a
 * desert.
 */
public class SpicePlantFeature extends Feature<SpicePlantConfiguration> {

    /**
     * Biomes where no patch, tree or grove generates, whatever Spice the region
     * resolves to.
     */
    public static final TagKey<Biome> NO_SPICE_PLANTS = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "no_spice_plants"));

    /**
     * Horizontal reach, in blocks, of {@link #removeOrphanedVines} around a trunk.
     */
    private static final int ORPHANED_VINE_RADIUS = 5;

    /**
     * How far below the trunk's base {@link #removeOrphanedVines} looks, for
     * hanging vine chains.
     */
    private static final int ORPHANED_VINE_DEPTH = 8;

    /** How far above the trunk's base {@link #removeOrphanedVines} looks. */
    private static final int ORPHANED_VINE_HEIGHT = 24;

    /**
     * Largest {@code xz_spread} still scattered the classic way, around the
     * origin in a single pass. Wider patches (Heart Groves) are
     * {@link Scatter sprawling}.
     */
    private static final int COMPACT_SPREAD = 7;

    /**
     * How far past the decorated chunk's edges worldgen may read and write, in
     * blocks: the one chunk on each side that is loaded alongside it.
     */
    private static final int WORLDGEN_REACH = 16;

    /**
     * Distance a tree trunk keeps from the edge of the area worldgen may touch,
     * leaving room for the canopy (and its vines) and the ground check.
     */
    private static final int TREE_EDGE_MARGIN = 8;

    /** Same, for a single-block plant. */
    private static final int PLANT_EDGE_MARGIN = 2;

    public SpicePlantFeature(Codec<SpicePlantConfiguration> codec) {
        super(codec);
    }

    // #region scatter

    /**
     * The area a feature may safely read and write around the chunk it is
     * being generated for, shrunk by a margin.
     */
    private record Zone(int minX, int maxX, int minZ, int maxZ) {

        private static final int UNBOUNDED = Integer.MAX_VALUE / 4;

        /** For a level that isn't mid-generation, e.g. {@code /place feature}. */
        private static final Zone ANYWHERE = new Zone(-UNBOUNDED, UNBOUNDED, -UNBOUNDED, UNBOUNDED);

        static Zone of(WorldGenLevel level, int margin) {
            if (!(level instanceof WorldGenRegion region))
                return ANYWHERE;
            ChunkPos chunk = region.getCenter();
            return new Zone(chunk.getMinBlockX() - WORLDGEN_REACH + margin,
                    chunk.getMaxBlockX() + WORLDGEN_REACH - margin,
                    chunk.getMinBlockZ() - WORLDGEN_REACH + margin,
                    chunk.getMaxBlockZ() + WORLDGEN_REACH - margin);
        }

        int clampX(int x) {
            return Math.max(minX, Math.min(maxX, x));
        }

        int clampZ(int z) {
            return Math.max(minZ, Math.min(maxZ, z));
        }

        /**
         * @return {@code origin}, moved just far enough that a circle of
         *         {@code spread} blocks around it fits in this zone, if it
         *         can fit at all.
         */
        BlockPos fit(BlockPos origin, int spread) {
            return new BlockPos(fit(origin.getX(), minX, maxX, spread), origin.getY(),
                    fit(origin.getZ(), minZ, maxZ, spread));
        }

        private static int fit(int value, int min, int max, int spread) {
            int lo = min + spread;
            int hi = max - spread;
            return lo > hi ? (min + max) / 2 : Math.max(lo, Math.min(hi, value));
        }
    }

    /**
     * Picks where a patch's attempts land. A patch with a small
     * {@code xz_spread} just scatters around its origin. A wide one (a Heart
     * Grove) sprawls: the first half of its attempts scatter over the whole
     * spread, around a center nudged so the spread fits in what worldgen may
     * touch, and the rest stay {@link #COMPACT_SPREAD close} to the origin -
     * where its pond or oasis was carved - so ground that only grows plants
     * there still gets some.
     */
    private static final class Scatter {

        private final WorldGenLevel level;
        private final RandomSource random;
        private final BlockPos origin;
        private final BlockPos wideCenter;
        private final int spread;
        private final int tries;
        private final boolean sprawling;
        private final Zone zone;

        Scatter(WorldGenLevel level, RandomSource random, BlockPos origin, int spread, int tries, int edgeMargin) {
            this.level = level;
            this.random = random;
            this.origin = origin;
            this.spread = spread;
            this.tries = tries;
            this.sprawling = spread > COMPACT_SPREAD;
            this.zone = sprawling ? Zone.of(level, edgeMargin) : Zone.ANYWHERE;
            this.wideCenter = sprawling ? zone.fit(origin, spread) : origin;
        }

        /** @return Whether attempt {@code attempt} is a close-to-origin one. */
        boolean isClose(int attempt) {
            return sprawling && attempt >= tries / 2;
        }

        BlockPos surfacePos(int attempt) {
            if (!sprawling)
                return randomSurfacePos(level, random, origin, spread);
            if (!isClose(attempt))
                return scatteredPos(wideCenter, spread);
            return scatteredPos(origin, Math.min(spread, COMPACT_SPREAD));
        }

        private BlockPos scatteredPos(BlockPos center, int radius) {
            int x = zone.clampX(center.getX() + random.nextInt(radius * 2 + 1) - radius);
            int z = zone.clampZ(center.getZ() + random.nextInt(radius * 2 + 1) - radius);
            return SurfaceHeightmaps.surfacePos(level, new BlockPos(x, center.getY(), z));
        }
    }

    // #endregion

    @Override
    public boolean place(FeaturePlaceContext<SpicePlantConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        SpicePlantConfiguration config = context.config();
        BlockPos originSurface = SurfaceHeightmaps.surfacePos(level, context.origin());
        if (!SurfaceHeightmaps.isGround(level, originSurface) || level.getBiome(originSurface).is(NO_SPICE_PLANTS))
            return false;

        Optional<Spice> heartSpice = Optional.empty();
        if (config.heartSpiceOnly()) {
            heartSpice = RegionHeartSearch.heartAt(level.getLevel(), originSurface).map(RegionHeart::spice);
            if (heartSpice.isEmpty())
                return false;
        }

        Optional<Spice> originSpice = heartSpice.isPresent() ? heartSpice : resolveSpiceAt(level, originSurface);
        originSpice.flatMap(spice -> groundPond(context, spice, originSurface))
                .ifPresent(pond -> pond.value().place(level, context.chunkGenerator(), random, originSurface));

        SpiceTree tree = originSpice.map(SpiceTrees.getRegistered()::get).orElse(null);
        if (tree != null)
            return placeTrees(context, tree.getTreeFeature(), tree.getSapling().get(), originSurface);

        RegisteredSpiceVine vine = originSpice.map(SpiceVines.getRegistered()::get).orElse(null);
        if (vine != null)
            return placeTrees(context, vine.hostTreeFeature(), null, originSurface);

        if (originSpice.isEmpty())
            return false;

        Scatter scatter = new Scatter(level, random, originSurface, config.xzSpread(), config.tries(),
                PLANT_EDGE_MARGIN);
        // A sprawling patch only falls back to close-by attempts to make up for
        // wide ones that found no ground, not to thicken a patch that is full.
        int closeFallbackBelow = config.tries() / 4;
        int placed = 0;
        for (int i = 0; i < config.tries(); i++) {
            if (scatter.isClose(i) && placed >= closeFallbackBelow)
                break;
            if (tryPlaceOne(level, random, scatter.surfacePos(i), originSpice.get()))
                placed++;
        }
        return placed > 0;
    }

    // #region ground

    /**
     * Picks the pond to carve at the origin before anything else, so the
     * patch has something to grow in: the
     * {@link SpicePlantConfiguration#aquaticPond() aquatic pond} for an
     * Aquatic Spice, otherwise the biome's
     * {@link SpicePlantConfiguration#oasis() oasis} if too little of the
     * patch's ground is spice-growable (see {@link #lacksGrowableGround}).
     *
     * @return The pond to carve, or empty if none is needed or configured.
     */
    private static Optional<Holder<ConfiguredFeature<?, ?>>> groundPond(
            FeaturePlaceContext<SpicePlantConfiguration> context, Spice spice, BlockPos originSurface) {
        SpicePlantConfiguration config = context.config();
        if (!SpiceDimensions.get(context.level().getLevel()).map(SpiceDimension::allowsPonds).orElse(true))
            return Optional.empty();
        if (spice.isAquatic())
            return config.aquaticPondFor(context.level().getBiome(originSurface));

        WorldGenLevel level = context.level();
        return config.oasis()
                .filter(oasis -> lacksGrowableGround(level, originSurface,
                        Math.min(config.xzSpread(), COMPACT_SPREAD),
                        oasis.minGrowableGround()))
                .flatMap(oasis -> oasis.pondFor(level.getBiome(originSurface)));
    }

    /**
     * Rates the ground of every column within {@code spread} blocks of
     * {@code origin}. Columns topped by fluid don't count either way, so a
     * patch next to a lake isn't mistaken for barren ground.
     *
     * @param minShare Share of dry columns that must be
     *                 {@link SpicePlantBlock#SPICE_GROWABLE}.
     * @return Whether fewer dry columns than {@code minShare} are
     *         spice-growable. {@code false} if no column is dry at all, since
     *         a pond couldn't be carved there anyway.
     */
    private static boolean lacksGrowableGround(WorldGenLevel level, BlockPos origin, int spread, float minShare) {
        int dry = 0;
        int growable = 0;
        BlockPos.MutableBlockPos column = new BlockPos.MutableBlockPos();
        for (int dx = -spread; dx <= spread; dx++) {
            for (int dz = -spread; dz <= spread; dz++) {
                column.set(origin.getX() + dx, origin.getY(), origin.getZ() + dz);
                BlockPos ground = SurfaceHeightmaps.surfacePos(level, column).below();
                if (!level.getFluidState(ground).isEmpty())
                    continue;

                dry++;
                if (level.getBlockState(ground).is(SpicePlantBlock.SPICE_GROWABLE))
                    growable++;
            }
        }
        return dry > 0 && growable < dry * minShare;
    }

    // #region trees

    /**
     * Places as many trees as {@link SpicePlantConfiguration#trees()} rolls
     * for the origin's biome, trying the origin first and random positions
     * around it after that. Positions closer than the configured spacing to
     * an already placed trunk are skipped.
     *
     * @param treeFeature The configured feature placed per tree - a Spice
     *                    Tree's own species, or a vine Spice's Host Tree.
     * @param sapling     Sapling whose survival gates each position, or
     *                    {@code null} to leave the ground check to
     *                    {@code treeFeature} itself, as Host Trees have no
     *                    sapling of their own.
     */
    private boolean placeTrees(FeaturePlaceContext<SpicePlantConfiguration> context,
            ResourceKey<ConfiguredFeature<?, ?>> treeFeature, @Nullable Block sapling, BlockPos originSurface) {
        SpicePlantConfiguration config = context.config();
        SpicePlantTreeSettings trees = config.trees();
        int maxTrees = trees.sampleCount(context.level().getBiome(originSurface), context.random());
        int minDistanceSq = trees.spacing() * trees.spacing();

        Scatter scatter = new Scatter(context.level(), context.random(), originSurface, config.xzSpread(),
                config.tries(), TREE_EDGE_MARGIN);
        List<BlockPos> trunks = new ArrayList<>();
        for (int i = 0; i < config.tries() && trunks.size() < maxTrees; i++) {
            BlockPos surfacePos = i == 0 ? originSurface : scatter.surfacePos(i);
            boolean tooClose = trunks.stream()
                    .anyMatch(trunk -> horizontalDistanceSq(trunk, surfacePos) < minDistanceSq);
            if (!tooClose && tryPlaceTree(context, treeFeature, sapling, surfacePos))
                trunks.add(surfacePos);
        }
        return !trunks.isEmpty();
    }

    private static int horizontalDistanceSq(BlockPos a, BlockPos b) {
        int dx = a.getX() - b.getX();
        int dz = a.getZ() - b.getZ();
        return (dx * dx) + (dz * dz);
    }

    /**
     * Places a single tree using its datapack-defined configured feature (see
     * {@link SpiceTree#getTreeFeature()} /
     * {@link com.drunkencod.spice_road.block.SpiceVines.RegisteredSpiceVine#hostTreeFeature()}),
     * if {@code sapling} could survive at {@code surfacePos} and the trunk stands
     * on {@link #isSolidGround solid ground}.
     */
    private boolean tryPlaceTree(FeaturePlaceContext<SpicePlantConfiguration> context,
            ResourceKey<ConfiguredFeature<?, ?>> treeFeature, @Nullable Block sapling, BlockPos surfacePos) {
        WorldGenLevel level = context.level();
        if (!level.isEmptyBlock(surfacePos))
            return false;
        if (sapling != null && !sapling.defaultBlockState().canSurvive(level, surfacePos))
            return false;
        if (!isSolidGround(level, surfacePos, context.config().trees().groundRadius()))
            return false;

        boolean placed = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE)
                .getHolder(treeFeature)
                .map(feature -> feature.value().place(level, context.chunkGenerator(), context.random(), surfacePos))
                .orElse(false);
        if (placed)
            removeOrphanedVines(level, surfacePos);
        return placed;
    }

    /**
     * Removes vines left hanging in mid-air around a freshly placed tree. A
     * tree can replace part of another tree's vine (e.g. a jungle tree's), but
     * vanilla only revalidates the vines touching the tree's own blocks, and
     * worldgen doesn't cascade block updates, so the segments below stay behind
     * unsupported.
     * <p>
     * Sweeps {@link #ORPHANED_VINE_RADIUS} blocks around the trunk and
     * downwards from the top, so removing a segment is seen by the one below it.
     * Chunks outside the generating region are skipped. Trees larger than the
     * swept area may leave vines behind.
     *
     * @param trunk The surface position the tree was placed at.
     */
    private static void removeOrphanedVines(WorldGenLevel level, BlockPos trunk) {
        int minY = Math.max(level.getMinBuildHeight(), trunk.getY() - ORPHANED_VINE_DEPTH);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, trunk.getY() + ORPHANED_VINE_HEIGHT);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = maxY; y >= minY; y--) {
            for (int dx = -ORPHANED_VINE_RADIUS; dx <= ORPHANED_VINE_RADIUS; dx++) {
                for (int dz = -ORPHANED_VINE_RADIUS; dz <= ORPHANED_VINE_RADIUS; dz++) {
                    pos.set(trunk.getX() + dx, y, trunk.getZ() + dz);
                    if (!level.hasChunk(SectionPos.blockToSectionCoord(pos.getX()),
                            SectionPos.blockToSectionCoord(pos.getZ())))
                        continue;

                    BlockState state = level.getBlockState(pos);
                    if (state.getBlock() instanceof VineBlock && !state.canSurvive(level, pos))
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    /**
     * Checks that {@code pos} isn't a lone patch of ground, like a single
     * dirt block in the middle of a lake or ocean: every column within
     * {@code radius} blocks must be topped by a non-fluid block, judged like
     * {@link #lacksGrowableGround} does.
     *
     * @param pos    The surface position a trunk would stand at.
     * @param radius Half-width of the square of columns to check.
     * @return Whether all those columns are dry.
     */
    private static boolean isSolidGround(WorldGenLevel level, BlockPos pos, int radius) {
        BlockPos.MutableBlockPos column = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                column.set(pos.getX() + dx, pos.getY(), pos.getZ() + dz);
                BlockPos ground = SurfaceHeightmaps.surfacePos(level, column).below();
                if (!level.getFluidState(ground).isEmpty())
                    return false;
            }
        }
        return true;
    }

    // #region plants

    /**
     * Places one {@code spice} plant at a random growth stage, if it can
     * survive at {@code surfacePos} - or, for an Aquatic Spice, waterlogged in
     * the water just below it (see {@link #findShallowWater}), displacing any
     * {@link AquaticSpiceRhizomeBlock#WATER_SURFACE_VEGETATION} above it.
     */
    private boolean tryPlaceOne(WorldGenLevel level, RandomSource random, BlockPos surfacePos, Spice spice) {
        SpicePlants.RegisteredSpicePlant plant = SpicePlants.getRegistered().get(spice);
        if (plant == null) {
            // Resolved Spice isn't a patch/bush/crop/rhizome plant (trees and
            // Host Trees are placed separately) - nothing to place.
            return false;
        }

        SpicePlantBlock block = plant.worldgenBlock().get();
        BlockState defaultState = block.defaultBlockState();
        BlockPos pos = surfacePos;
        if (block instanceof AquaticSpiceRhizomeBlock) {
            pos = findShallowWater(level, surfacePos);
            if (pos == null)
                return false;
            defaultState = defaultState.setValue(AquaticSpiceRhizomeBlock.WATERLOGGED, true);
        } else if (!level.isEmptyBlock(pos)) {
            return false;
        }

        if (!block.canGenerateAt(defaultState, level, pos))
            return false;

        int age = random.nextInt(block.getMaxAge() + 1);
        BlockState state = defaultState.setValue(block.getAgeProperty(), age);
        if (block instanceof AquaticSpiceRhizomeBlock && level.getBlockState(pos.above())
                .is(AquaticSpiceRhizomeBlock.WATER_SURFACE_VEGETATION))
            level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        return level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }

    /**
     * Looks for the topmost water source just below {@code surfacePos}, or
     * ice - a Spice Pond freezes its own surface before its plants are
     * placed, so they're set into the ice as waterlogged plants, the way
     * vanilla's freezing would have left them. Checks two blocks, since the
     * worldgen heightmap may not reflect water carved by a Spice Pond earlier
     * in the same feature. Whether that water is exactly one block deep is
     * left to the plant's own survival check.
     *
     * @return The water source's or ice's position, or {@code null} if there
     *         is neither.
     */
    private static @Nullable BlockPos findShallowWater(WorldGenLevel level, BlockPos surfacePos) {
        for (int depth = 1; depth <= 2; depth++) {
            BlockPos pos = surfacePos.below(depth);
            BlockState state = level.getBlockState(pos);
            FluidState fluid = level.getFluidState(pos);
            boolean water = fluid.isSource() && fluid.is(AquaticSpiceRhizomeBlock.AQUATIC_SPICE_WATER)
                    && state.getBlock() instanceof LiquidBlock;
            if (water || state.is(Blocks.ICE))
                return pos;
        }
        return null;
    }

    /**
     * @return The Spice the Spice Region resolves to at {@code pos}, using the
     *         climate found there.
     */
    private static Optional<Spice> resolveSpiceAt(WorldGenLevel level, BlockPos pos) {
        return SpiceRegionLayout.of(level.getLevel()).flatMap(layout -> layout.resolveSpice(level.getBiome(pos), pos));
    }

    /**
     * @return The surface position of a random column within {@code spread} blocks
     *         of {@code origin}.
     */
    private static BlockPos randomSurfacePos(WorldGenLevel level, RandomSource random, BlockPos origin, int spread) {
        int dx = random.nextInt(spread * 2 + 1) - spread;
        int dz = random.nextInt(spread * 2 + 1) - spread;
        return SurfaceHeightmaps.surfacePos(level, origin.offset(dx, 0, dz));
    }
}
