package com.drunkencod.spice_road.item;

import java.util.List;
import java.util.Optional;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.advancement.ModCriteriaTriggers;
import com.drunkencod.spice_road.block.AquaticSpiceRhizomeBlock;
import com.drunkencod.spice_road.block.SpicePlantBlock;
import com.drunkencod.spice_road.platform.Services;
import com.drunkencod.spice_road.spice.Spice;
import com.drunkencod.spice_road.spice.region.SpiceRegionLayout;
import com.drunkencod.spice_road.spice.region.SpiceRegionResult;
import com.drunkencod.spice_road.spice.region.SublevelPositions;
import com.drunkencod.spice_road.worldgen.SpiceSatellitePlacement;

/**
 * Consumable that rolls to place a satellite-sized patch of the Spice
 * resolving at the use site. Usable on {@link SpicePlantBlock#SPICE_GROWABLE}
 * ground, or on {@link AquaticSpiceRhizomeBlock#AQUATIC_SPICE_GROWABLE} under
 * one block of water with air above that.
 */
public class BiostimulantItem extends Item {

    private static final String USAGE_TOOLTIP_KEY = Constants.MOD_ID + ".tooltip.biostimulant_usage";
    private static final String MESSAGE_PREFIX = Constants.MOD_ID + ".message.biostimulant.";

    /** Creates a stackable Biostimulant. */
    public BiostimulantItem() {
        super(new Properties());
    }

    // #region Tooltip

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
            TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable(USAGE_TOOLTIP_KEY).withStyle(ChatFormatting.GRAY));
    }

    // #region Use

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null)
            return InteractionResult.PASS;

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();

        if (!Services.CONFIG.isBiostimulantEnabled()) {
            tell(player, Component.translatable(MESSAGE_PREFIX + "disabled"));
            return InteractionResult.FAIL;
        }
        if (!isValidTarget(level, pos)) {
            tell(player, Component.translatable(MESSAGE_PREFIX + "invalid_target"));
            return InteractionResult.FAIL;
        }
        if (player instanceof ServerPlayer serverPlayer && isProtected(level, serverPlayer, pos)) {
            tell(player, Component.translatable(MESSAGE_PREFIX + "protected"));
            return InteractionResult.FAIL;
        }

        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer))
            return InteractionResult.sidedSuccess(level.isClientSide());

        BlockPos effective = SublevelPositions.projectOutOfSubLevel(level, pos);
        Optional<SpiceRegionLayout> layout = SpiceRegionLayout.of(serverLevel);
        if (layout.isEmpty()) {
            failHard(serverLevel, pos, serverPlayer);
            consume(serverPlayer, stack);
            return InteractionResult.SUCCESS;
        }

        SpiceRegionResult result = layout.get().resolve(serverLevel.getBiome(effective), effective);
        if (result.spiceless() || result.spice().isEmpty()) {
            failHard(serverLevel, pos, serverPlayer);
            consume(serverPlayer, stack);
            return InteractionResult.SUCCESS;
        }

        Spice spice = result.spice().get();
        int maxTier = Services.CONFIG.getBiostimulantMaxTier();
        if (spice.getTier().ordinal() > maxTier) {
            failHard(serverLevel, pos, serverPlayer);
            consume(serverPlayer, stack);
            return InteractionResult.SUCCESS;
        }

        RandomSource random = serverLevel.getRandom();
        double chance = Services.CONFIG.getBiostimulantSuccessChance(spice.getTier());
        if (random.nextDouble() >= chance) {
            failChance(serverLevel, pos, serverPlayer);
            consume(serverPlayer, stack);
            return InteractionResult.SUCCESS;
        }

        if (!SpiceSatellitePlacement.placePatch(serverLevel, random, pos, spice,
                SpiceSatellitePlacement.BIOSTIMULANT_TRIES, SpiceSatellitePlacement.BIOSTIMULANT_XZ_SPREAD)) {
            failChance(serverLevel, pos, serverPlayer);
            consume(serverPlayer, stack);
            return InteractionResult.SUCCESS;
        }

        succeed(serverLevel, pos, serverPlayer);
        ModCriteriaTriggers.SATELLITE_SPAWNED.get().trigger(serverPlayer);
        consume(serverPlayer, stack);
        return InteractionResult.SUCCESS;
    }

    // #region Validation

    /**
     * @return Whether {@code pos} is spice-growable ground, or aquatic-growable
     *         ground under one block of water with air above that.
     */
    public static boolean isValidTarget(Level level, BlockPos pos) {
        BlockState ground = level.getBlockState(pos);
        if (ground.is(SpicePlantBlock.SPICE_GROWABLE))
            return true;
        if (!ground.is(AquaticSpiceRhizomeBlock.AQUATIC_SPICE_GROWABLE))
            return false;

        BlockPos waterPos = pos.above();
        FluidState fluid = level.getFluidState(waterPos);
        boolean water = fluid.isSource() && fluid.is(AquaticSpiceRhizomeBlock.AQUATIC_SPICE_WATER);
        return water && level.getBlockState(waterPos.above()).isAir();
    }

    private static boolean isProtected(Level level, ServerPlayer player, BlockPos pos) {
        return !level.mayInteract(player, pos)
                || player.blockActionRestricted(level, pos, player.gameMode.getGameModeForPlayer())
                || !Services.PLATFORM.canBreakBlock(player, pos);
    }

    // #region Effects

    private static void succeed(ServerLevel level, BlockPos pos, ServerPlayer player) {
        playParticles(level, pos, ParticleTypes.HAPPY_VILLAGER, 16);
        level.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        tell(player, Component.translatable(MESSAGE_PREFIX + "success"));
    }

    private static void failChance(ServerLevel level, BlockPos pos, ServerPlayer player) {
        playParticles(level, pos, ParticleTypes.SMOKE, 10);
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.6F, 1.2F);
        tell(player, Component.translatable(MESSAGE_PREFIX + "fail"));
    }

    private static void failHard(ServerLevel level, BlockPos pos, ServerPlayer player) {
        playParticles(level, pos, ParticleTypes.SMOKE, 8);
        playParticles(level, pos, ParticleTypes.ANGRY_VILLAGER, 4);
        level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.5F, 1.4F);
        tell(player, Component.translatable(MESSAGE_PREFIX + "unsuitable"));
    }

    private static void playParticles(ServerLevel level, BlockPos pos,
            net.minecraft.core.particles.ParticleOptions particle, int count) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 1.0;
        double z = pos.getZ() + 0.5;
        level.sendParticles(particle, x, y, z, count, 0.35, 0.25, 0.35, 0.02);
    }

    private static void consume(ServerPlayer player, ItemStack stack) {
        if (!player.isCreative())
            stack.shrink(1);
    }

    private static void tell(Player player, Component message) {
        if (player instanceof ServerPlayer serverPlayer)
            serverPlayer.displayClientMessage(message, true);
    }
}
