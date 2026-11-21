package com.drunkencod.spice_road.stats;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import com.drunkencod.spice_road.advancement.ModCriteriaTriggers;
import com.drunkencod.spice_road.block.SpiceHarvesting;
import com.drunkencod.spice_road.block.SpiceTree;
import com.drunkencod.spice_road.block.SpiceTrees;
import com.drunkencod.spice_road.block.SpiceVines;
import com.drunkencod.spice_road.platform.Services;
import com.drunkencod.spice_road.registry.ModItems;
import com.drunkencod.spice_road.spice.Spice;

/**
 * Notices Spices entering players' inventories, by scanning every player's
 * inventory at a configurable interval for the planting item of a Spice (its
 * seeds, cuttings, sapling or vine segment). Raw Spices don't count, as they
 * can be traded for without ever finding the Spice. Keeps
 * {@link ModStats#SPICES_DISCOVERED} in step with {@link DiscoveredSpices}, tells
 * a player's client when their set grows, fires
 * {@link ModCriteriaTriggers#SPICE_DISCOVERED} for what they have discovered,
 * and {@link ModCriteriaTriggers#ALL_SPICES_DISCOVERED} once they have
 * discovered them all.
 */
public final class DiscoveredSpiceTracker {

    /** Planting item to the ID of the raw item of its Spice. Built on first use, once registries are complete. */
    private static volatile @Nullable Map<Item, ResourceLocation> plantingItems;

    private DiscoveredSpiceTracker() {
    }

    /**
     * Called at the end of every server tick by the loaders.
     *
     * @param server The server.
     */
    public static void onServerTick(MinecraftServer server) {
        int interval = Services.CONFIG.getStatsDiscoveryScanIntervalTicks();
        if (interval <= 0 || server.getTickCount() % interval != 0)
            return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (SpiceHarvesting.isConnectedPlayer(player))
                scan(player);
        }
    }

    /**
     * Records the Spice of every planting item in the player's inventory and
     * tops {@link ModStats#SPICES_DISCOVERED} up to the number of Spices
     * discovered, so the stat recovers if the player's stats were reset. Fires
     * {@link ModCriteriaTriggers#ALL_SPICES_DISCOVERED} if that covers every
     * Spice; checked on every scan rather than only when something new turns
     * up, so a player who already discovered them all before the advancement
     * existed, or before it was reloaded, still gets it.
     *
     * @param player The player to scan.
     */
    static void scan(ServerPlayer player) {
        DiscoveredSpices discovered = DiscoveredSpices.of(player.server);
        Map<Item, ResourceLocation> planting = plantingItems();
        Inventory inventory = player.getInventory();
        boolean discoveredNew = false;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            ResourceLocation spice = stack.isEmpty() ? null : planting.get(stack.getItem());
            if (spice != null)
                discoveredNew |= discovered.add(player.getUUID(), spice);
        }
        if (discoveredNew)
            Services.NETWORK.sendToPlayer(player, DiscoveredSpicesSync.of(player));
        int missing = discovered.count(player.getUUID()) - ModStats.get(player, ModStats.SPICES_DISCOVERED);
        if (missing > 0)
            player.awardStat(ModStats.SPICES_DISCOVERED, missing);
        Set<ResourceLocation> items = discovered.itemsOf(player.getUUID());
        if (!items.isEmpty())
            ModCriteriaTriggers.SPICE_DISCOVERED.get().trigger(player, items);
        if (discovered.hasDiscoveredAll(player.getUUID(), Set.copyOf(planting.values())))
            ModCriteriaTriggers.ALL_SPICES_DISCOVERED.get().trigger(player);
    }

    /**
     * @return Every planting item of every {@link Spice}, mapped to the ID of
     *         that Spice's raw item, which is how discoveries are recorded.
     */
    private static Map<Item, ResourceLocation> plantingItems() {
        Map<Item, ResourceLocation> map = plantingItems;
        if (map != null)
            return map;

        Map<Item, ResourceLocation> built = new HashMap<>();
        for (Spice spice : Spice.values()) {
            Item raw = ModItems.byId(spice.getId());
            if (raw == null)
                continue;

            ResourceLocation rawId = BuiltInRegistries.ITEM.getKey(raw);
            Item seeds = Spice.getSeedsById(spice.getId());
            if (seeds != null)
                built.put(seeds, rawId);
            SpiceTree tree = SpiceTrees.getRegistered().get(spice);
            if (tree != null)
                built.put(tree.getSaplingItem().get(), rawId);
            SpiceVines.RegisteredSpiceVine vine = SpiceVines.getRegistered().get(spice);
            if (vine != null)
                built.put(vine.vineItem().get(), rawId);
        }
        map = Map.copyOf(built);
        plantingItems = map;
        return map;
    }
}
