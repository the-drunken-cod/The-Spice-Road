package com.drunkencod.spice_road.block;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.item.SpiceItemTags;
import com.drunkencod.spice_road.platform.Services;
import com.drunkencod.spice_road.spice.Spice;
import com.drunkencod.spice_road.stats.ModStats;

/**
 * Shared growth-stage/interaction template for the {@code flower_patch},
 * {@code crop} and {@code rhizome}
 * {@link com.drunkencod.spice_road.spice.SourceType} Source Types.
 * <p>
 * All of them grow/regrow the same way, so this base class
 * holds all of that shared behaviour by extending vanilla {@link CropBlock}
 * directly: age-based growth stages gated by light/farmland fertility, bonemeal
 * support, and seed-item cloning are all inherited unchanged. A concrete
 * Spice Plant only needs to supply the configured stage count and the seed
 * item to hand back when the block is middle-clicked/cloned.
 */
public abstract class SpicePlantBlock extends CropBlock {

    /**
     * Natural ground Spice Plants survive on besides farmland, like mushrooms
     * on mycelium. {@link SpiceSeedItem} defers to {@link #mayPlaceOn} for
     * its own ground check, so this also governs where seeds may be planted.
     * Used directly by {@link FlowerPatchBlock}; for {@code CROP} Spices,
     * only {@link WildSpiceCropBlock} accepts this ground - see
     * {@link SpiceCropBlock#mayPlaceOn}.
     */
    public static final TagKey<Block> SPICE_GROWABLE = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "spice_growable"));

    /**
     * Per-age outline shapes, indexed by {@code age} (0-7, matching vanilla's
     * fixed {@code CropBlock.AGE} property range - see {@link #getAgeProperty()}).
     */
    private static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[8];

    static {
        for (int age = 0; age < SHAPE_BY_AGE.length; age++)
            SHAPE_BY_AGE[age] = shapeOfHeight(Math.min(16.0D, (age + 1) * 3.0D));
    }

    private final Supplier<? extends ItemLike> seedItem;
    private final Spice spice;

    /**
     * @param properties Block properties, typically {@link #defaultProperties()}.
     * @param seedItem   Supplies the seed item this Spice Plant is grown from
     *                   and hands back when middle-clicked/cloned.
     * @param spice      The {@link Spice} this block grows - the source of
     *                   truth for Spice Region support (see
     *                   {@link SpiceCropBlock#canSurvive}) and harvest
     *                   difficulty.
     */
    protected SpicePlantBlock(BlockBehaviour.Properties properties, Supplier<? extends ItemLike> seedItem,
            Spice spice) {
        super(properties);
        this.seedItem = seedItem;
        this.spice = spice;
    }

    /**
     * Standard vanilla crop block properties (see e.g. {@code Blocks.WHEAT}):
     * plant-coloured, no collision, ticks randomly to grow, instant-break,
     * crop sound, destroyed by pistons.
     */
    public static BlockBehaviour.Properties defaultProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .randomTicks()
                .instabreak()
                .sound(SoundType.CROP)
                .pushReaction(PushReaction.DESTROY);
    }

    /**
     * Widened from vanilla's farmland-only check to also accept
     * {@link #SPICE_GROWABLE} ground, so wild Spice Plants can generate and
     * survive outside of farms.
     * <p>
     * {@link SpiceCropBlock} overrides this back to farmland-only for its
     * farmed variant - see {@link WildSpiceCropBlock} for the worldgen-only
     * counterpart that restores this wider check.
     */
    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getBlock() instanceof FarmBlock || state.is(SPICE_GROWABLE);
    }

    /**
     * {@link #canSurvive} without vanilla's light requirement, for worldgen:
     * light isn't computed yet while features generate, so the light check
     * would reject almost every position.
     *
     * @param state The state to place.
     * @param level The level being generated.
     * @param pos   The position to place at.
     * @return Whether {@code state} could stay at {@code pos}, light aside.
     */
    public boolean canGenerateAt(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return mayPlaceOn(level.getBlockState(below), level, below);
    }

    /** @return {@link Constants#SPICE_PLANT_GROWTH_STAGES}. */
    @Override
    public int getMaxAge() {
        return Constants.SPICE_PLANT_GROWTH_STAGES;
    }

    /**
     * Reimplements {@code CropBlock#getShape} against {@link #SHAPE_BY_AGE}
     * instead of vanilla's {@code SHAPE_BY_AGE}, since Spice Plants use a
     * steeper per-age height formula and a narrower footprint.
     */
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_AGE[getAge(state)];
    }

    /**
     * @param height The outline height in pixels ({@code 0-16}).
     * @return A {@code 14x14} pixel wide outline centered in the block,
     *         {@code height} pixels tall.
     */
    protected static VoxelShape shapeOfHeight(double height) {
        return Block.box(1.0D, 0.0D, 1.0D, 15.0D, height, 15.0D);
    }

    /**
     * Scales vanilla-equivalent per-tick growth odds (see {@link #growRandomly}) by
     * {@code IConfigHelper#getSpicePlantGrowthSpeedMultiplier(Tier)} for this
     * block's {@link Spice}'s {@link com.drunkencod.spice_road.spice.Tier},
     * adjusted
     * to this block's stage count (see {@link SpiceGrowth#perStage}).
     * <p>
     * Unlike {@link #getMaxAge()}, this runs at genuine tick-time (not during
     * block-state-freeze), so it's safe to read live config here.
     */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canGrow(level, pos))
            return;

        SpiceGrowth.rollScaled(
                SpiceGrowth.perStage(Services.CONFIG.getSpicePlantGrowthSpeedMultiplier(spice.getTier()), getMaxAge()),
                random, () -> growRandomly(state, level, pos, random));
    }

    // #region growth

    /**
     * Mirrors vanilla {@code CropBlock#randomTick}, but advances the age via
     * {@link #stateForAge} and weighs the ground via {@link #getGroundFertility},
     * so subclasses with extra blockstate properties or other ground keep both.
     */
    private void growRandomly(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = getAge(state);
        if (level.getRawBrightness(pos, 0) < 9 || age >= getMaxAge())
            return;

        float growthSpeed = getGrowthSpeed(level, pos);
        if (random.nextInt((int) (25.0F / growthSpeed) + 1) == 0)
            level.setBlock(pos, stateForAge(state, age + 1), Block.UPDATE_CLIENTS);
    }

    /**
     * Mirrors vanilla {@code CropBlock#growCrops}, keeping every blockstate
     * property other than the age (see {@link #stateForAge}).
     */
    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        int age = Math.min(getAge(state) + getBonemealAgeIncrease(level), getMaxAge());
        level.setBlock(pos, stateForAge(state, age), Block.UPDATE_CLIENTS);
    }

    /**
     * Unlike vanilla's {@code getStateForAge}, which starts from the default
     * state, this keeps every other property of {@code state}.
     *
     * @return {@code state} with its age set to {@code age}.
     */
    protected BlockState stateForAge(BlockState state, int age) {
        return state.setValue(getAgeProperty(), age);
    }

    /**
     * Mirrors vanilla {@code CropBlock#getGrowthSpeed}: the fertility of the
     * 3x3 ground below (the center counting fully, the rest a quarter each),
     * halved if same-block neighbors crowd this plant.
     *
     * @return The growth speed, where {@code 1.0} means infertile ground.
     */
    private float getGrowthSpeed(BlockGetter level, BlockPos pos) {
        float speed = 1.0F;
        BlockPos groundPos = pos.below();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                float fertility = getGroundFertility(level, groundPos.offset(dx, 0, dz));
                speed += (dx == 0 && dz == 0) ? fertility : fertility / 4.0F;
            }
        }

        boolean rowX = level.getBlockState(pos.west()).is(this) || level.getBlockState(pos.east()).is(this);
        boolean rowZ = level.getBlockState(pos.north()).is(this) || level.getBlockState(pos.south()).is(this);
        if (rowX && rowZ)
            return speed / 2.0F;

        boolean diagonal = level.getBlockState(pos.west().north()).is(this)
                || level.getBlockState(pos.east().north()).is(this)
                || level.getBlockState(pos.east().south()).is(this)
                || level.getBlockState(pos.west().south()).is(this);
        return diagonal ? speed / 2.0F : speed;
    }

    /**
     * Fertility of one ground block below or around this plant, as vanilla
     * rates it: {@code 1} for dry farmland, {@code 3} for moist farmland,
     * {@code 0} for anything else.
     *
     * @param groundPos The ground block's position.
     * @return The ground's fertility.
     */
    protected float getGroundFertility(BlockGetter level, BlockPos groundPos) {
        BlockState ground = level.getBlockState(groundPos);
        if (!(ground.getBlock() instanceof FarmBlock))
            return 0.0F;
        return ground.getValue(FarmBlock.MOISTURE) > 0 ? 3.0F : 1.0F;
    }

    // #region growth gating

    /**
     * Growth gate checked before every {@link #randomTick}, on top of
     * vanilla's own light/farmland-fertility odds.
     * <p>
     * Defaults to always-growable; {@link SpiceCropBlock} overrides this to
     * permanently stunt a planted Spice at stage 0 when Spice Region support
     * (see {@code SpiceRegionResolver}) doesn't back it at this position.
     *
     * @param level The server level - growth gating only ever runs at
     *              tick-time, so this is always authoritative, unlike
     *              {@code canSurvive} which also runs client-side.
     * @param pos   The position of this Spice Plant.
     * @return Whether this Spice Plant is allowed to advance its growth stage.
     */
    public boolean canGrow(ServerLevel level, BlockPos pos) {
        return true;
    }

    /**
     * Gates vanilla bonemeal the same way {@link #randomTick} gates natural
     * growth.
     */
    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (!canGrow(level, pos))
            return;

        super.performBonemeal(level, random, pos, state);
    }

    @Override
    protected int getBonemealAgeIncrease(Level level) {
        if (getSpice().getTier().getRarity() == Rarity.EPIC)
            return Mth.nextInt(level.random, 0, 2);
        return Mth.nextInt(level.random, 1, 2);
    }

    // #region interaction harvest

    /**
     * A mature Spice without a Hand-Pick Requirement may be cut by
     * right-clicking with any {@link SpiceItemTags#CUTTING_TOOLS} item - a
     * durability-costing shortcut to the drop breaking it would already yield,
     * without destroying the plant. A definitive result is returned so this
     * takes precedence over any other mod's generic right-click-harvest
     * behaviour. Hand-Pick Spices are never cut, but picked, see
     * {@link #useWithoutItem}.
     */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (spice.requiresHandPick() || !isMaxAge(state) || !stack.is(SpiceItemTags.CUTTING_TOOLS))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        harvest(state, level, pos, player, hitResult, SoundEvents.SHEEP_SHEAR);
        if (!level.isClientSide())
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    /**
     * Mature Hand-Pick Spices are harvested by right-clicking, with or without
     * an item in hand.
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        if (!isHandPickable(state) || !SpiceHarvesting.mayHarvest(spice, player))
            return InteractionResult.PASS;

        harvest(state, level, pos, player, hitResult, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private boolean isHandPickable(BlockState state) {
        return spice.requiresHandPick() && isMaxAge(state);
    }

    /**
     * Drops the same loot as breaking the mature plant (rolled from its loot
     * table, so datapacks and loot modifiers apply) from the clicked face,
     * except for the one planting item the break loot table guarantees, since
     * the plant stays and planting items are finite. Then resets the plant to
     * age {@code 0} so it regrows instead of breaking. A Hand-Pick Spice's
     * loot only yields the Spice to a connected player, which the caller has
     * already required, so it is part of the rolled loot here too. For every
     * other Spice, this is a shortcut that spares the plant.
     *
     * @param sound The harvest sound, played at the plant's position.
     */
    private void harvest(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult,
            SoundEvent sound) {
        if (!(level instanceof ServerLevel serverLevel))
            return;

        ModStats.award(player, ModStats.HAND_PICKED_HARVESTS);
        List<ItemStack> drops = new ArrayList<>(
                Block.getDrops(state, serverLevel, pos, null, player, player.getMainHandItem()));
        withholdOnePlantingItem(drops);
        for (ItemStack drop : drops)
            popResourceFromFace(level, pos, hitResult.getDirection(), drop);

        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);

        BlockState harvestedState = state.setValue(getAgeProperty(), 0);
        level.setBlock(pos, harvestedState, Block.UPDATE_CLIENTS);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, harvestedState));
    }

    /**
     * Removes one of this plant's planting items from {@code drops}, if there
     * is one: the plant survives a harvest, so the seed its break loot
     * guarantees would be a net gain.
     */
    private void withholdOnePlantingItem(List<ItemStack> drops) {
        Item planting = seedItem.get().asItem();
        if (withholdsAllPlantingItems()) {
            drops.removeIf(drop -> drop.is(planting));
            return;
        }
        for (int i = 0; i < drops.size(); i++) {
            ItemStack drop = drops.get(i);
            if (!drop.is(planting))
                continue;

            drop.shrink(1);
            if (drop.isEmpty())
                drops.remove(i);
            return;
        }
    }

    /**
     * @return Whether a right-click harvest withholds every planting item the
     *         rolled loot contains, rather than just one. Wild variants do.
     */
    protected boolean withholdsAllPlantingItems() {
        return false;
    }

    // #region misc

    /**
     * Slows down and/or hurts entities inside the plant like a sweet berry
     * bush does, as per {@link Spice#impedes()} and {@link Spice#damages()}.
     * Like a sweet berry bush, it only hurts once grown past its first stage.
     */
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        SpiceContact.apply(spice, state, level, entity, getAge(state) > 0);
    }

    /**
     * @return Whether this plant would potentially hurt entities
     *         walking into it, so mobs should path around it.
     */
    public boolean isThorny() {
        return spice.damages();
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return seedItem.get();
    }

    /** @return The {@link Spice} this block grows. */
    protected Spice getSpice() {
        return spice;
    }

    /**
     * Widens {@link CropBlock#getAgeProperty()} to public so the loot table
     * datagen providers (in a different package on both loaders) can read
     * the age blockstate property without duplicating it.
     */
    @Override
    public IntegerProperty getAgeProperty() {
        return super.getAgeProperty();
    }
}
