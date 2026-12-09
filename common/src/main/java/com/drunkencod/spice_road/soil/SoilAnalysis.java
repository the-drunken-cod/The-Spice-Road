package com.drunkencod.spice_road.soil;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.platform.Services;
import com.drunkencod.spice_road.registry.ModItems;
import com.drunkencod.spice_road.spice.ProcessedSpice;
import com.drunkencod.spice_road.spice.Spice;
import com.drunkencod.spice_road.spice.SpiceProfileRegistry;
import com.drunkencod.spice_road.spice.Tier;
import com.drunkencod.spice_road.spice.region.SpiceRegionLayout;
import com.drunkencod.spice_road.spice.region.SpiceRegionResult;
import com.drunkencod.spice_road.stats.DiscoveredSpices;

/**
 * What a finished set of Soil Samples tells the player: the Spice that
 * resolves at their centroid with the climate found there, if the player has
 * discovered it and it isn't too rare for the analyzer to identify.
 */
public final class SoilAnalysis {

    private static final String KEY_PREFIX = "spice_road.message.soil_analyzer.result.";

    private SoilAnalysis() {
    }

    /** What the analysis can say. */
    public enum Outcome {
        /** The Spice is named. */
        NAMED,
        /** There is a Spice, but the player hasn't discovered it or it is too rare to identify. */
        UNKNOWN,
        /** No Spice grows there. */
        NONE
    }

    /**
     * @param resolved      The Spice that resolved at the centroid, if any.
     * @param maxTierOrdinal The ordinal of the highest {@link Tier} the analyzer identifies.
     * @param discovered    Whether the player has discovered the resolved Spice.
     * @return What to tell the player.
     */
    public static Outcome outcome(Optional<Spice> resolved, int maxTierOrdinal, boolean discovered) {
        if (resolved.isEmpty())
            return Outcome.NONE;
        if (resolved.get().getTier().ordinal() > maxTierOrdinal || !discovered)
            return Outcome.UNKNOWN;
        return Outcome.NAMED;
    }

    /**
     * Picks the item whose tooltip to show for a Spice in an analysis result, so
     * the tooltip has a Spice Profile. Some Spices only have one on their
     * {@link ProcessedSpice} items, not on the raw item. The visible name is the
     * Spice's plain name from {@link Spice#getDisplayName()}, not this item's.
     *
     * @param spice The Spice to show.
     * @return The raw item if it has a Spice Profile, else the first Processed
     *         Spice item that does, else the raw item. {@code null} before
     *         registration.
     */
    public static @Nullable Item tooltipItem(Spice spice) {
        Item raw = ModItems.byId(spice.getId());
        if (raw != null && SpiceProfileRegistry.getDefault(raw).isPresent())
            return raw;
        for (ProcessedSpice processed : ProcessedSpice.bySource(spice)) {
            Item item = processed.getItem();
            if (item != null && SpiceProfileRegistry.getDefault(item).isPresent())
                return item;
        }
        return raw;
    }

    /**
     * @param level   The level the samples were taken in.
     * @param samples A finished set.
     * @return The Spice that resolves at the centroid of {@code samples} with
     *         the climate found there. Empty if no Spice grows there.
     */
    public static Optional<Spice> resolve(ServerLevel level, SoilSamples samples) {
        BlockPos centroid = samples.centroid();
        return SpiceRegionLayout.of(level).map(layout -> {
            SpiceRegionResult result = layout.resolve(level.getBiome(centroid), centroid);
            return result.spice();
        }).flatMap(spice -> spice);
    }

    /**
     * What a finished analysis tells one player.
     *
     * @param outcome What the analysis can say.
     * @param spice   The Spice it names; {@code null} unless {@code outcome} is
     *                {@link Outcome#NAMED}.
     */
    public record Result(Outcome outcome, @Nullable Spice spice) {
    }

    /**
     * Decides what a finished set of samples tells a player, which is all they
     * may learn about the Spice that resolved.
     *
     * @param player   The player who took the samples.
     * @param resolved The result of {@link #resolve}.
     * @return The outcome, and the Spice if it is named. Creative players always
     *         get the Spice's name, whether discovered and whatever its Tier.
     */
    public static Result evaluate(ServerPlayer player, Optional<Spice> resolved) {
        boolean creative = player.isCreative();
        boolean discovered = creative || resolved.isPresent() && DiscoveredSpices.of(player.server).itemsOf(player.getUUID())
                .contains(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, resolved.get().getId()));
        int maxTier = creative ? Tier.EPIC.ordinal() : Services.CONFIG.getSoilAnalyzerMaxIdentifiableTier();
        Outcome outcome = outcome(resolved, maxTier, discovered);
        // Before registration there is no item whose tooltip can stand for the Spice
        if (outcome == Outcome.NAMED
                && (ModItems.byId(resolved.get().getId()) == null || tooltipItem(resolved.get()) == null))
            outcome = Outcome.UNKNOWN;
        return new Result(outcome, outcome == Outcome.NAMED ? resolved.get() : null);
    }

    /**
     * Words what an analysis tells the player.
     *
     * @param result The result of {@link #evaluate}.
     * @return The message to send the player. A named Spice uses its plain name
     *         in brackets, colored by {@link Tier}, and shows the tooltip of the
     *         item that has its Spice Profile on hover.
     */
    public static Component report(Result result) {
        if (result.outcome() == Outcome.NAMED && result.spice() != null) {
            Item tooltipItem = tooltipItem(result.spice());
            if (tooltipItem != null) {
                // Plain Spice name like an item link: [Name] in Tier color; profile item on hover
                MutableComponent name = result.spice().getDisplayName().copy().withStyle(style -> style
                        .withColor(result.spice().getTier().getRarity().color())
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM,
                                new HoverEvent.ItemStackInfo(new ItemStack(tooltipItem)))));
                return Component.translatable(KEY_PREFIX + "found",
                        Component.literal("[").append(name).append("]").withStyle(ChatFormatting.WHITE));
            }
            return Component.translatable(KEY_PREFIX + "unknown");
        }
        return Component.translatable(KEY_PREFIX + (result.outcome() == Outcome.NONE ? "none" : "unknown"));
    }
}
