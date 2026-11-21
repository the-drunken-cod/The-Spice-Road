package com.drunkencod.spice_road.stats;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import com.drunkencod.spice_road.Constants;

/**
 * The world's record of which raw Spice items each player has discovered, saved
 * with the world (in the overworld's data storage, like {@code CellDiscoveries}).
 * Keyed by item ID rather than by the {@code Spice} enum. The
 * {@code spices_discovered} stat only counts them; a counter can't tell whether
 * a Spice is new, so this set decides that.
 */
public final class DiscoveredSpices extends SavedData {

    /** Kept from before discoveries were called that, so existing worlds keep their data. */
    private static final String NAME = Constants.MOD_ID + "_spice_findings";

    private static final SavedData.Factory<DiscoveredSpices> FACTORY = new SavedData.Factory<>(DiscoveredSpices::new,
            DiscoveredSpices::load, DataFixTypes.LEVEL);

    private final Map<UUID, Set<ResourceLocation>> discovered = new HashMap<>();

    private record PlayerDiscoveries(UUID player, List<String> spices) {

        private static final Codec<PlayerDiscoveries> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("player").forGetter(PlayerDiscoveries::player),
                Codec.STRING.listOf().fieldOf("spices").forGetter(PlayerDiscoveries::spices))
                .apply(instance, PlayerDiscoveries::new));
    }

    /**
     * @param server The server.
     * @return The world's discovered Spices, created empty if there are none yet.
     */
    public static DiscoveredSpices of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    /**
     * @param id A saved or synced item ID. One without a namespace is a
     *           built-in Spice's bare ID, e.g. {@code "cinnamon"}, as older
     *           worlds saved them.
     * @return The item ID, or {@code null} if {@code id} isn't a valid one.
     */
    static @Nullable ResourceLocation parseId(String id) {
        return id.indexOf(ResourceLocation.NAMESPACE_SEPARATOR) < 0
                ? ResourceLocation.tryBuild(Constants.MOD_ID, id)
                : ResourceLocation.tryParse(id);
    }

    private static DiscoveredSpices load(CompoundTag tag, HolderLookup.Provider registries) {
        DiscoveredSpices loaded = new DiscoveredSpices();
        for (Tag saved : tag.getList("players", Tag.TAG_COMPOUND)) {
            PlayerDiscoveries.CODEC.parse(NbtOps.INSTANCE, saved).resultOrPartial(
                    error -> Constants.LOG.error("Couldn't load a player's discovered Spices: {}", error))
                    .ifPresent(player -> {
                        for (String id : player.spices()) {
                            ResourceLocation item = parseId(id);
                            if (item != null)
                                loaded.discovered.computeIfAbsent(player.player(), uuid -> new HashSet<>()).add(item);
                        }
                    });
        }
        return loaded;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag players = new ListTag();
        discovered.forEach((player, items) -> {
            if (!items.isEmpty())
                players.add(PlayerDiscoveries.CODEC.encodeStart(NbtOps.INSTANCE,
                        new PlayerDiscoveries(player, items.stream().sorted().map(ResourceLocation::toString).toList()))
                        .getOrThrow());
        });
        tag.put("players", players);
        return tag;
    }

    /**
     * Remembers that a player discovered a Spice.
     *
     * @param player A player's UUID.
     * @param item   The ID of the Spice's raw item.
     * @return Whether it was new to that player.
     */
    public boolean add(UUID player, ResourceLocation item) {
        boolean added = discovered.computeIfAbsent(player, uuid -> new HashSet<>()).add(item);
        if (added)
            setDirty();
        return added;
    }

    /**
     * Forgets every Spice a player has discovered.
     *
     * @param player A player's UUID.
     * @return How many Spices that player had discovered.
     */
    public int clear(UUID player) {
        Set<ResourceLocation> items = discovered.remove(player);
        if (items == null || items.isEmpty())
            return 0;
        setDirty();
        return items.size();
    }

    /**
     * @param player A player's UUID.
     * @return The IDs of the Spices that player has discovered; a copy.
     */
    public Set<ResourceLocation> itemsOf(UUID player) {
        Set<ResourceLocation> items = discovered.get(player);
        return items == null ? new HashSet<>() : new HashSet<>(items);
    }

    /**
     * @param player A player's UUID.
     * @param items  The IDs of the Spices to look for.
     * @return Whether that player has discovered every one of them; {@code false}
     *         if {@code items} is empty.
     */
    public boolean hasDiscoveredAll(UUID player, Collection<ResourceLocation> items) {
        Set<ResourceLocation> have = discovered.get(player);
        return !items.isEmpty() && have != null && have.containsAll(items);
    }

    /**
     * @param player A player's UUID.
     * @return How many different Spices that player has discovered.
     */
    public int count(UUID player) {
        Set<ResourceLocation> items = discovered.get(player);
        return items == null ? 0 : items.size();
    }
}
