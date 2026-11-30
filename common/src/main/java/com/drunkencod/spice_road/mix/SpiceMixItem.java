package com.drunkencod.spice_road.mix;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.drunkencod.spice_road.advancement.ModCriteriaTriggers;

/**
 * A jar filled with spices - see {@link SpiceMix}. Named after its Mix Preset
 * if it has one. Its tooltip, which lists what it holds, is contributed by the
 * global spice tooltips. It has several uses (see
 * {@link SpiceMixes#usesOf}), which a bar like a damaged tool's shows once one
 * is spent. Every use as a crafting ingredient leaves the mix with one use
 * fewer, and the empty jar after its last. Taking one from the crafting grid
 * fires {@link ModCriteriaTriggers#SPICE_MIX_CRAFTED}.
 */
public class SpiceMixItem extends Item {

    /** Color ({@code 0xRRGGBB}) of the bar showing the uses left. */
    private static final int BAR_COLOR = 0xE0A030;

    /** Width in pixels of the full bar, like a tool's durability bar. */
    private static final int BAR_WIDTH = 13;

    /** @param properties Item properties, with the empty jar as fallback crafting remainder. */
    public SpiceMixItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        super.onCraftedBy(stack, level, player);
        if (player instanceof ServerPlayer serverPlayer)
            ModCriteriaTriggers.SPICE_MIX_CRAFTED.get().trigger(serverPlayer, stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        return SpiceMixes.contentsOf(stack).flatMap(SpiceMix::preset)
                .<Component>map(id -> Component.translatable(SpiceMixes.presetTranslationKey(id)))
                .orElseGet(() -> super.getName(stack));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return SpiceMixes.usesOf(stack) < SpiceMixes.maxUses();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int max = Math.max(1, SpiceMixes.maxUses());
        return Mth.clamp(Math.round((float) BAR_WIDTH * SpiceMixes.usesOf(stack) / max), 1, BAR_WIDTH);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    // #region Crafting remainder

    /**
     * NeoForge's stack-sensitive crafting remainder, which overrides the
     * extension method of the same name. Declared without {@code @Override}
     * as this class is compiled for both loaders.
     *
     * @param stack The mix being used up as an ingredient.
     * @return The mix with one use fewer, or an empty jar.
     */
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return SpiceMixes.afterUse(stack);
    }

    /**
     * NeoForge's stack-sensitive crafting remainder check, see
     * {@link #getCraftingRemainingItem(ItemStack)}.
     *
     * @param stack The mix being used up as an ingredient.
     * @return {@code true}, as there is always at least the empty jar.
     */
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    /**
     * Fabric's equivalent of {@link #getCraftingRemainingItem(ItemStack)}.
     *
     * @param stack The mix being used up as an ingredient.
     * @return The mix with one use fewer, or an empty jar.
     */
    public ItemStack getRecipeRemainder(ItemStack stack) {
        return SpiceMixes.afterUse(stack);
    }
}
