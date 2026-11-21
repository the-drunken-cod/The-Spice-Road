package com.drunkencod.spice_road.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.platform.Services;
import com.drunkencod.spice_road.spice.Spice;
import com.drunkencod.spice_road.stats.ModStats;
import com.drunkencod.spice_road.spice.region.SeededHash;

/**
 * Leaves of a {@link SpiceTree.HarvestPart#LEAVES} Spice Tree. Fruit-bearing
 * leaves grow through {@link #AGE} stages {@code 0} to
 * {@link Constants#SPICE_TREE_LEAF_GROWTH_STAGES} and, once ripe, are
 * right-clicked to drop the tree's Spice from the clicked face and reset to
 * stage {@code 0}.
 * <p>
 * Only some leaves bear fruit - see {@link #canBearFruit}.
 */
public class FruitingSpiceLeavesBlock extends LeavesBlock {

    /** Fruiting stage, ripe at {@link Constants#SPICE_TREE_LEAF_GROWTH_STAGES}. */
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0,
            Constants.SPICE_TREE_LEAF_GROWTH_STAGES);

    /**
     * On average, a vanilla wheat stage takes 3 random ticks on moist farmland.
     * Leaves fruit in this many random ticks per vanilla stage at a 1.0 growth
     * speed (see {@link SpiceGrowth#perStage}), so about 4 times as long as wheat.
     * Deliberately slow, so a tree's fruit is a slow harvest rather than a farm.
     */
    private static final int BASE_GROWTH_TICKS_PER_STAGE = 12;

    /**
     * Transient marker for leaves that are about to start decaying: they have
     * reached the decay distance but don't random tick yet. See {@link #tick}.
     */
    public static final BooleanProperty DECAY_CHECK = BooleanProperty.create("decay_check");

    private final SpiceTree tree;

    /**
     * @param properties Block properties.
     * @param tree       The tree these leaves belong to. Only stored, not read
     *                   during construction.
     */
    public FruitingSpiceLeavesBlock(BlockBehaviour.Properties properties, SpiceTree tree) {
        super(properties);
        this.tree = tree;
        registerDefaultState(defaultBlockState().setValue(DECAY_CHECK, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AGE, DECAY_CHECK);
    }

    // #region decay

    /**
     * Leaf decay mods (e.g. Leaves Be Gone) detect leaves that just started
     * decaying by checking that they didn't random tick before a scheduled tick
     * and do afterwards. Growing leaves always random tick, so that transition
     * would never be seen. To make it visible, a growing leaf that reaches the
     * decay distance is first parked in {@link #DECAY_CHECK} (not random
     * ticking) and only starts decaying one tick later.
     */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(DECAY_CHECK)) {
            super.tick(state.setValue(DECAY_CHECK, false), level, pos, random);
            return;
        }

        boolean wasGrowing = isRandomlyTicking(state) && !decaying(state);
        super.tick(state, level, pos, random);
        if (!wasGrowing)
            return;

        BlockState updated = level.getBlockState(pos);
        if (updated.is(this) && decaying(updated)) {
            level.setBlock(pos, updated.setValue(DECAY_CHECK, true), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, this, 1);
        }
    }

    // #region growth

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        if (state.getValue(DECAY_CHECK))
            return false;
        return super.isRandomlyTicking(state) || (!state.getValue(PERSISTENT) && !isRipe(state));
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(DECAY_CHECK))
            return;

        if (decaying(state)) {
            super.randomTick(state, level, pos, random);
            return;
        }

        if (isRipe(state) || !canBearFruit(level, pos, state))
            return;

        double multiplier = SpiceGrowth.perStage(
                Services.CONFIG.getSpicePlantGrowthSpeedMultiplier(tree.getSpice().getTier()),
                Constants.SPICE_TREE_LEAF_GROWTH_STAGES);
        if (random.nextDouble() < multiplier / BASE_GROWTH_TICKS_PER_STAGE)
            level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), Block.UPDATE_CLIENTS);
    }

    /**
     * Whether the leaves at {@code pos} are able to bear fruit. All of these
     * must hold:
     * <ul>
     * <li>The leaves are naturally grown (not {@link #PERSISTENT}, i.e. not
     * player-placed).</li>
     * <li>At least one side is exposed to air.</li>
     * <li>The position is one of the fruit-bearing ones - a deterministic
     * fraction of positions, set per tier by
     * {@code IConfigHelper#getSpiceTreeFruitingLeavesChance}.</li>
     * <li>The Spice may be cultivated here - see
     * {@link Spice#canBeCultivatedAt}.</li>
     * </ul>
     *
     * @param level The server level.
     * @param pos   The leaves' position.
     * @param state The leaves' state.
     * @return Whether the leaves may advance their fruiting stage.
     */
    public boolean canBearFruit(ServerLevel level, BlockPos pos, BlockState state) {
        return !state.getValue(PERSISTENT)
                && isAirExposed(level, pos)
                && isFruitBearingPosition(level.getSeed(), pos)
                && tree.getSpice().canBeCultivatedAt(level, pos);
    }

    private static boolean isAirExposed(ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).isAir())
                return true;
        }
        return false;
    }

    private boolean isFruitBearingPosition(long worldSeed, BlockPos pos) {
        Spice spice = tree.getSpice();
        long hash = SeededHash.hash(SeededHash.hash(worldSeed, pos.getX(), pos.getY()), pos.getZ(),
                spice.getId().hashCode());
        return SeededHash.toUnitDouble(hash) < Services.CONFIG.getSpiceTreeFruitingLeavesChance(spice.getTier());
    }

    /** @return Whether {@code state} is at its final fruiting stage. */
    public static boolean isRipe(BlockState state) {
        return state.getValue(AGE) >= Constants.SPICE_TREE_LEAF_GROWTH_STAGES;
    }

    // #region harvest

    /** Ripe leaves are picked by right-clicking, with or without an item in hand. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        if (!isRipe(state) || !SpiceHarvesting.mayHarvest(tree.getSpice(), player))
            return InteractionResult.PASS;

        harvest(state, level, pos, player, hitResult.getDirection(), SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /**
     * Drops a harvest roll (see {@link SpiceTree#rollHarvest}) from the clicked
     * face and resets the leaves to stage {@code 0}.
     */
    private void harvest(BlockState state, Level level, BlockPos pos, Player player, Direction face,
            SoundEvent sound) {
        if (level.isClientSide())
            return;

        ModStats.award(player, ModStats.HAND_PICKED_HARVESTS);
        ItemStack harvest = tree.rollHarvest(level.getRandom(), player);
        if (!harvest.isEmpty())
            popResourceFromFace(level, pos, face, harvest);

        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);

        BlockState harvestedState = state.setValue(AGE, 0);
        level.setBlock(pos, harvestedState, Block.UPDATE_CLIENTS);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, harvestedState));
    }
}
