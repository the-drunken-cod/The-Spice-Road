package com.drunkencod.spice_road.psychrometer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.item.UseProgress;
import com.drunkencod.spice_road.platform.Services;
import com.drunkencod.spice_road.registry.ModItems;
import com.drunkencod.spice_road.registry.ModSounds;
import com.drunkencod.spice_road.spice.Climate;
import com.drunkencod.spice_road.spice.dimension.SpiceDimension;
import com.drunkencod.spice_road.spice.dimension.SpiceDimensions;
import com.drunkencod.spice_road.spice.region.SublevelPositions;

/**
 * The Psychrometer: a soaked one, held up in the open for a while, tells the
 * {@link Climate} at the player's position. A dry one can't measure until it is
 * soaked — by crafting (see {@link PsychrometerSoakRecipe}), or by right-clicking
 * a water source or a water cauldron (which loses one level). Every reading wears
 * the soaked one; once its durability is used up it dries out instead of
 * breaking.
 * <p>
 * Only the server knows the world generation surface, so the client starts the
 * use animation whenever the cheap checks pass and the server alone decides,
 * drives the progress and reports the Climate. The checks only run once, when
 * the use starts. A refused or cancelled use puts the item on the same cooldown
 * as a finished reading, to prevent spamming.
 */
public class PsychrometerItem extends Item {

    private static final String USAGE_TOOLTIP_KEY = Constants.MOD_ID + ".tooltip.psychrometer";
    private static final String DRY_TOOLTIP_KEY = Constants.MOD_ID + ".tooltip.psychrometer_dry";
    private static final String MESSAGE_PREFIX = Constants.MOD_ID + ".message.psychrometer.";

    /**
     * Ticks of cooldown after a reading, or a refused or cancelled use, so holding
     * the button doesn't start the next one.
     */
    private static final int USE_COOLDOWN = 20;

    /** Ticks after a refused use started until the server ends it. */
    private static final int REFUSAL_END_TICKS = 2;
    /** Ticks after a refused use started until the player is told why. */
    private static final int REFUSAL_MESSAGE_TICKS = 4;

    /**
     * Refused uses that are still waiting to end, by player. Server thread only.
     */
    private static final Map<UUID, Refusal> REFUSALS = new HashMap<>();

    private final boolean soaked;

    /**
     * @param soaked Whether this is the soaked Psychrometer, which can measure.
     */
    public PsychrometerItem(boolean soaked) {
        super(new Properties().stacksTo(1));
        this.soaked = soaked;
    }

    /**
     * The durability each loader gives the soaked item as a default component,
     * when it sets those up. That is after the common config has loaded in a
     * normal game launch, which item registration itself isn't on NeoForge.
     *
     * @return The configured durability, or {@code 0} if the soaked item never
     *         dries out or the config isn't available (e.g. during data
     *         generation).
     */
    public static int configuredDurability() {
        try {
            return Services.CONFIG.getPsychrometerDurability();
        } catch (IllegalStateException e) {
            return 0;
        }
    }

    // #region Tooltip

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
            TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable(USAGE_TOOLTIP_KEY).withStyle(ChatFormatting.GRAY));
        if (!soaked)
            tooltip.add(Component.translatable(DRY_TOOLTIP_KEY).withStyle(ChatFormatting.GRAY));
    }

    // #region Use

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return Math.max(1, (int) Math.round(Services.CONFIG.getPsychrometerSampleSeconds() * 20));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || soaked || !Services.CONFIG.isPsychrometerEnabled())
            return InteractionResult.PASS;

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.WATER_CAULDRON) || !level.mayInteract(player, pos))
            return InteractionResult.PASS;

        ItemStack soakedStack = soak(context.getItemInHand());
        if (!level.isClientSide()) {
            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
            player.awardStat(Stats.USE_CAULDRON);
            player.setItemInHand(context.getHand(), soakedStack);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!soaked) {
            InteractionResultHolder<ItemStack> fromWater = trySoakFromWater(level, player, stack);
            if (fromWater != null)
                return fromWater;
        }
        PsychrometerCheck check = check(level, player);
        if (check == PsychrometerCheck.BELOW_SURFACE && !player.isCreative()
                && player instanceof ServerPlayer serverPlayer) {
            refuse(serverPlayer, hand, check);
            return InteractionResultHolder.consume(stack);
        }
        if (check != PsychrometerCheck.OK) {
            tell(player, check.message());
            cooldown(player);
            return InteractionResultHolder.fail(stack);
        }
        if (player.isCreative()) {
            if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer)
                takeReading(serverPlayer, serverLevel, false);
            cooldown(player);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTicks) {
        UseProgress.display(level, entity, MESSAGE_PREFIX + "progress", getUseDuration(stack, entity), remainingTicks);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!level.isClientSide() && entity instanceof ServerPlayer player)
            advanceRefusal(player);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (level.isClientSide())
            return;
        tell(entity, Component.empty());
        cooldown(entity);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof ServerPlayer player))
            return stack;
        // The surface was checked when the use started, so moving meanwhile doesn't
        // void it
        ItemStack result = wear(stack, serverLevel, player);
        takeReading(player, serverLevel, result != stack);
        cooldown(player);
        return result;
    }

    // #region Refusal

    /**
     * Refuses a use the client already started, as only the server can run the
     * surface check. The server can only end the client's use by changing the
     * synced use state, which is sent a tick after it changes, and the message
     * must arrive after that, or the client's progress bar would overwrite it. So
     * the server starts the use, ends it two ticks later, and shows the message
     * two ticks after that (see {@link #advanceRefusal}).
     *
     * @param player The player whose use is refused.
     * @param hand   The hand holding the Psychrometer.
     * @param check  Why the use is refused.
     */
    private static void refuse(ServerPlayer player, InteractionHand hand, PsychrometerCheck check) {
        if (REFUSALS.containsKey(player.getUUID()))
            return;
        REFUSALS.put(player.getUUID(), new Refusal(check, player.tickCount, false));
        player.startUsingItem(hand);
    }

    /**
     * Moves a pending {@link #refuse refusal} of the player along, if there is
     * one.
     *
     * @param player The player holding a Psychrometer.
     */
    private static void advanceRefusal(ServerPlayer player) {
        Refusal refusal = REFUSALS.get(player.getUUID());
        if (refusal == null)
            return;
        int age = player.tickCount - refusal.startTick();
        if (age < 0 || age > REFUSAL_MESSAGE_TICKS * 5) {
            // Stale, as the player left or dropped the Psychrometer in the meantime
            REFUSALS.remove(player.getUUID());
        } else if (!refusal.ended() && age >= REFUSAL_END_TICKS) {
            REFUSALS.put(player.getUUID(), new Refusal(refusal.check(), refusal.startTick(), true));
            if (player.getUseItem().getItem() instanceof PsychrometerItem)
                player.releaseUsingItem();
        } else if (refusal.ended() && age >= REFUSAL_MESSAGE_TICKS) {
            REFUSALS.remove(player.getUUID());
            tell(player, refusal.check().message());
        }
    }

    /**
     * A refused use that is waiting to end and show its message.
     *
     * @param check     Why the use is refused.
     * @param startTick The player's tick count when the use started.
     * @param ended     Whether the use was ended already.
     */
    private record Refusal(PsychrometerCheck check, int startTick, boolean ended) {
    }

    // #region Reading

    /**
     * Checks whether a reading may be taken, when the use starts. The surface
     * check needs the server, so the client only runs the rest.
     *
     * @param level  The level the player is in.
     * @param player The player taking the reading.
     * @return {@link PsychrometerCheck#OK}, or why the reading is refused.
     */
    private PsychrometerCheck check(Level level, Player player) {
        if (!Services.CONFIG.isPsychrometerEnabled())
            return PsychrometerCheck.DISABLED;
        if (!soaked)
            return PsychrometerCheck.DRY;
        if (level instanceof ServerLevel serverLevel && !isInTheOpen(serverLevel, player))
            return PsychrometerCheck.BELOW_SURFACE;
        return PsychrometerCheck.OK;
    }

    /**
     * @param level  The level the player is in.
     * @param player The player.
     * @return Whether the player is in the open: their eyes are at or above the
     *         height the world generator estimates for the surface (which counts
     *         the water level as surface), or the column of blocks from their
     *         head up to that height is all air, as in a ravine or an open pit.
     *         Anything placed above the generated surface doesn't count. Always
     *         {@code true} if the surface rule is switched off, or the dimension
     *         finds its ground by scanning down (see
     *         {@link com.drunkencod.spice_road.spice.dimension.SurfaceStrategy}),
     *         as it has a ceiling or void instead of open sky.
     */
    private static boolean isInTheOpen(ServerLevel level, Player player) {
        if (!Services.CONFIG.isPsychrometerSurfaceRequired())
            return true;
        Optional<SpiceDimension> dimension = SpiceDimensions.get(level);
        if (dimension.isEmpty() || dimension.get().surface().isScanDown())
            return true;
        BlockPos pos = SublevelPositions.projectOutOfSubLevel(level, player.blockPosition());
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        int surfaceY = generator.getBaseHeight(pos.getX(), pos.getZ(), Heightmap.Types.WORLD_SURFACE_WG, level,
                level.getChunkSource().randomState());
        int headY = pos.getY() + (int) Math.floor(player.getEyeHeight());
        if (headY >= surfaceY)
            return true;
        BlockPos.MutableBlockPos column = new BlockPos.MutableBlockPos(pos.getX(), headY, pos.getZ());
        int topY = Math.min(surfaceY, level.getMaxBuildHeight());
        for (int y = headY; y < topY; y++) {
            column.setY(y);
            if (!level.getBlockState(column).isAir())
                return false;
        }
        return true;
    }

    /**
     * Puts the Psychrometer on cooldown for the player, so a refused or
     * cancelled use can't be repeated every tick. Does nothing on the client,
     * as the server syncs the cooldown.
     *
     * @param entity The entity that tried to use the Psychrometer.
     */
    private void cooldown(LivingEntity entity) {
        if (entity instanceof ServerPlayer player)
            player.getCooldowns().addCooldown(this, USE_COOLDOWN);
    }

    /**
     * Tells the player the Climate they stand in, and plays the finish sound, or
     * the dry out sound if this was the last reading.
     *
     * @param player   The player taking the reading.
     * @param level    The level they are in.
     * @param driedOut Whether the Psychrometer dried out with this reading.
     */
    private static void takeReading(ServerPlayer player, ServerLevel level, boolean driedOut) {
        BlockPos pos = SublevelPositions.projectOutOfSubLevel(level, player.blockPosition());
        Optional<Climate> climate = SpiceDimensions.get(level)
                .flatMap(dimension -> dimension.climateOf(level.getBiome(pos), pos));
        player.sendSystemMessage(climate
                .map(found -> Component.translatable(MESSAGE_PREFIX + "result.found", found.getDisplayName()))
                .orElseGet(() -> Component.translatable(MESSAGE_PREFIX + "result.none")));
        SoundEvent sound = driedOut ? ModSounds.PSYCHROMETER_DRY_OUT.get()
                : ModSounds.PSYCHROMETER_FINISH_MEASURING.get();
        level.playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, driedOut ? 0.6F : 1.0F,
                driedOut ? 1.5F : 1.0F);
    }

    /**
     * Wears the soaked Psychrometer by one reading, whatever Unbreaking says,
     * and dries it out instead of breaking it. Creative players don't wear it.
     *
     * @param stack  The soaked Psychrometer.
     * @param level  The level the player is in.
     * @param player The player who took the reading.
     * @return The stack to hold afterwards: the same one, or a Dry Psychrometer.
     */
    private static ItemStack wear(ItemStack stack, ServerLevel level, ServerPlayer player) {
        if (player.isCreative() || stack.getMaxDamage() <= 0)
            return stack;
        // Copied now, as a broken stack no longer has its components
        ItemStack dried = carryOver(stack, new ItemStack(ModItems.DRY_PSYCHROMETER.get()));
        boolean[] broke = { false };
        stack.hurtAndBreak(1, level, player, item -> broke[0] = true);
        return broke[0] ? dried : stack;
    }

    // #region Soaking

    /**
     * Soaks a Dry Psychrometer in a water source the player is looking at or
     * through, the way a glass bottle fills. Does nothing when the Psychrometer
     * is switched off, already soaked, or the ray doesn't hit water.
     *
     * @return The soaked result, or {@code null} when this use isn't a soak.
     */
    private InteractionResultHolder<ItemStack> trySoakFromWater(Level level, Player player, ItemStack stack) {
        if (!Services.CONFIG.isPsychrometerEnabled())
            return null;
        HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK)
            return null;
        BlockPos pos = ((BlockHitResult) hit).getBlockPos();
        if (!level.mayInteract(player, pos) || !level.getFluidState(pos).is(FluidTags.WATER))
            return null;

        ItemStack soakedStack = soak(stack);
        if (!level.isClientSide()) {
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
        }
        return InteractionResultHolder.sidedSuccess(soakedStack, level.isClientSide());
    }

    /**
     * @param dry The Dry Psychrometer being soaked.
     * @return A Soaked Psychrometer carrying over enchantments and the name.
     */
    private static ItemStack soak(ItemStack dry) {
        return carryOver(dry, new ItemStack(ModItems.SOAKED_PSYCHROMETER.get()));
    }

    // #region Helpers

    /**
     * Moves what a player did to a Psychrometer over to its other form, so
     * soaking and drying doesn't undo enchantments and renaming.
     *
     * @param from The Psychrometer to read from.
     * @param to   The other form, which is changed.
     * @return {@code to}
     */
    public static ItemStack carryOver(ItemStack from, ItemStack to) {
        ItemEnchantments enchantments = from.get(DataComponents.ENCHANTMENTS);
        if (enchantments != null && !enchantments.isEmpty())
            to.set(DataComponents.ENCHANTMENTS, enchantments);
        Component name = from.get(DataComponents.CUSTOM_NAME);
        if (name != null)
            to.set(DataComponents.CUSTOM_NAME, name);
        return to;
    }

    /** Shows a message above the hotbar, to server-side players only. */
    private static void tell(LivingEntity entity, Component message) {
        if (entity instanceof ServerPlayer serverPlayer)
            serverPlayer.displayClientMessage(message, true);
    }
}
