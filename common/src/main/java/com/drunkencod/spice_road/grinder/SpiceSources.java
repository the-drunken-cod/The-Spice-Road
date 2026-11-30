package com.drunkencod.spice_road.grinder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import com.drunkencod.spice_road.block.SpiceBlockTags;
import com.drunkencod.spice_road.mix.SpiceMixes;
import com.drunkencod.spice_road.platform.Services;
import com.drunkencod.spice_road.registry.ModItems;
import com.drunkencod.spice_road.spice.SpiceProfileRegistry;

/**
 * Where a player's spices (loose, or in Spice Mixes) come from while using the
 * Spice Grinder, counted in uses (a loose spice has one, a Spice Mix as many as
 * it has left): their own
 * inventory first, then the block entities of blocks in
 * {@link SpiceBlockTags#SPICE_STORAGE} within the configured radius, nearest
 * first. Storage is read from the block entity's saved NBT (see
 * {@link ItemListNbt}), so any block that saves its items in a list works
 * without code for it, and spices are taken through the block entity's
 * {@link Container} when it is one, or by editing that NBT otherwise.
 * <p>
 * An instance is a snapshot of what is nearby when it was made; make a new one
 * for every action.
 */
public final class SpiceSources {

    /** Most storage blocks looked at, so a crowded base can't make a scan expensive. */
    public static final int MAX_STORAGES = 64;

    private final ServerPlayer player;
    private final HolderLookup.Provider registries;
    private final List<BlockEntity> storages;

    private SpiceSources(ServerPlayer player, List<BlockEntity> storages) {
        this.player = player;
        this.registries = player.serverLevel().registryAccess();
        this.storages = storages;
    }

    /**
     * @param player A player.
     * @return A snapshot of the player's inventory and the spice storage near them.
     */
    public static SpiceSources of(ServerPlayer player) {
        return new SpiceSources(player, nearbyStorages(player));
    }

    private static List<BlockEntity> nearbyStorages(ServerPlayer player) {
        int radius = Services.CONFIG.getSeasoningStorageRadius();
        if (radius <= 0)
            return List.of();
        ServerLevel level = player.serverLevel();
        BlockPos center = player.blockPosition();
        double radiusSq = (double) radius * radius;
        List<BlockEntity> found = new ArrayList<>();
        for (int chunkX = (center.getX() - radius) >> 4; chunkX <= (center.getX() + radius) >> 4; chunkX++) {
            for (int chunkZ = (center.getZ() - radius) >> 4; chunkZ <= (center.getZ() + radius) >> 4; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null)
                    continue;
                for (BlockEntity entity : chunk.getBlockEntities().values()) {
                    if (entity.getBlockState().is(SpiceBlockTags.SPICE_STORAGE)
                            && entity.getBlockPos().distToCenterSqr(player.position()) <= radiusSq)
                        found.add(entity);
                }
            }
        }
        found.sort(Comparator.comparingDouble(entity -> entity.getBlockPos().distToCenterSqr(player.position())));
        return found.size() > MAX_STORAGES ? found.subList(0, MAX_STORAGES) : found;
    }

    /**
     * One kind of loose spice or Spice Mix, with how many uses each item of it
     * has. Also used to pick exactly those items.
     *
     * @param spice The loose spice or kind of mix.
     * @param uses  How many uses one item has left; always one for a loose
     *              spice.
     */
    private record Held(GrinderSpice spice, int uses) {

        /**
         * @param held What an item is.
         * @return Whether {@code this} picks it, being the same kind with the
         *         same uses.
         */
        boolean picks(Held held) {
            return equals(held);
        }
    }

    /**
     * @return How many uses of each loose Spice Item and each kind of Spice
     *         Mix the player's inventory and the nearby storage hold together.
     *         A loose spice is one use.
     */
    public Map<GrinderSpice, Integer> available() {
        Map<GrinderSpice, Integer> total = new LinkedHashMap<>();
        boolean cheating = GrinderCheatMode.isEnabled(player.getUUID());
        Inventory inventory = player.getInventory();
        for (ItemStack stack : inventoryStacks(inventory))
            heldOf(stack).ifPresent(held -> total.merge(held.spice(), stack.getCount() * held.uses(), Integer::sum));
        for (BlockEntity storage : storages) {
            for (CompoundTag entry : ItemListNbt.entries(storage.saveWithoutMetadata(registries)))
                heldOf(entry).ifPresent(held -> total.merge(held.spice(), ItemListNbt.countOf(entry) * held.uses(),
                        Integer::sum));
        }
        if (cheating) {
            for (Item item : SpiceProfileRegistry.getAll().keySet())
                total.put(GrinderSpice.loose(item), GrinderCheatMode.STOCK);
        }
        return total;
    }

    /**
     * @param spice A loose spice or a kind of mix.
     * @return How many uses of it the player's inventory and the nearby storage hold together.
     */
    public int count(GrinderSpice spice) {
        return available().getOrDefault(spice, 0);
    }

    /**
     * Takes uses of spices and mixes, from the inventory first and then from
     * the nearest storage. A mix is taken a jar at a time, partly used ones
     * first, and what is left of a jar after the uses taken from it (the mix
     * with fewer uses, or the empty jar) is handed back to the player. All or
     * nothing: if anything can't be taken, everything that was already taken
     * from storage is put back and nothing is taken or handed back. A player
     * in {@linkplain GrinderCheatMode cheat mode} takes no loose spices, only
     * mixes.
     *
     * @param amounts How many uses of each loose spice and kind of mix to take.
     * @return Whether it was all taken.
     */
    public boolean consume(Map<GrinderSpice, Integer> amounts) {
        if (GrinderCheatMode.isEnabled(player.getUUID())) {
            Map<GrinderSpice, Integer> mixes = new LinkedHashMap<>(amounts);
            mixes.keySet().removeIf(spice -> spice.mix().isEmpty());
            amounts = mixes;
        }
        Map<GrinderSpice, Integer> available = available();
        for (Map.Entry<GrinderSpice, Integer> amount : amounts.entrySet()) {
            if (available.getOrDefault(amount.getKey(), 0) < amount.getValue())
                return false;
        }

        Map<BlockEntity, CompoundTag> originals = new LinkedHashMap<>();
        Map<Held, Integer> fromInventory = new LinkedHashMap<>();
        List<ItemStack> handedBack = new ArrayList<>();
        for (Map.Entry<GrinderSpice, Integer> amount : amounts.entrySet()) {
            GrinderSpice spice = amount.getKey();
            if (amount.getValue() <= 0)
                continue;
            MixUsePlanner.Plan plan = MixUsePlanner.plan(jarsOf(spice), amount.getValue());
            if (plan == null) {
                revert(originals);
                return false;
            }
            for (MixUsePlanner.Take take : plan.takes()) {
                Held held = new Held(spice, take.uses());
                if (take.source() == INVENTORY) {
                    fromInventory.merge(held, take.count(), Integer::sum);
                } else if (takeFromStorage(storages.get(take.source() - 1), held, take.count(),
                        originals) != take.count()) {
                    revert(originals);
                    return false;
                }
            }
            if (spice.mix().isPresent())
                plan.leftovers().forEach((uses, count) -> handedBack.addAll(jarsLeft(spice, uses, count)));
        }
        fromInventory.forEach(this::removeFromInventory);
        handedBack.forEach(stack -> player.getInventory().placeItemBackInInventory(stack));
        return true;
    }

    /**
     * @param spice A loose spice or a kind of mix.
     * @return Where its items are, as groups of jars with the same number of
     *         uses, the inventory first and then the storages nearest first.
     *         A loose spice has one use per item.
     */
    private List<MixUsePlanner.Jars> jarsOf(GrinderSpice spice) {
        List<MixUsePlanner.Jars> groups = new ArrayList<>();
        Map<Integer, Integer> inInventory = new LinkedHashMap<>();
        for (ItemStack stack : inventoryStacks(player.getInventory())) {
            heldOf(stack).filter(held -> held.spice().equals(spice))
                    .ifPresent(held -> inInventory.merge(held.uses(), stack.getCount(), Integer::sum));
        }
        inInventory.forEach((uses, count) -> groups.add(new MixUsePlanner.Jars(INVENTORY, uses, count)));
        for (int i = 0; i < storages.size(); i++) {
            Map<Integer, Integer> inStorage = new LinkedHashMap<>();
            for (CompoundTag entry : ItemListNbt.entries(storages.get(i).saveWithoutMetadata(registries))) {
                heldOf(entry).filter(held -> held.spice().equals(spice))
                        .ifPresent(held -> inStorage.merge(held.uses(), ItemListNbt.countOf(entry), Integer::sum));
            }
            int source = i + 1;
            inStorage.forEach((uses, count) -> groups.add(new MixUsePlanner.Jars(source, uses, count)));
        }
        return groups;
    }

    /**
     * @param spice A kind of mix.
     * @param uses  How many uses each jar has left, zero for an empty jar.
     * @param count How many jars.
     * @return Stacks of {@code count} such jars.
     */
    private static List<ItemStack> jarsLeft(GrinderSpice spice, int uses, int count) {
        ItemStack one = SpiceMixes.withUses(spice.displayStack(), uses);
        List<ItemStack> stacks = new ArrayList<>();
        int left = count;
        while (left > 0) {
            int size = Math.min(left, one.getMaxStackSize());
            stacks.add(one.copyWithCount(size));
            left -= size;
        }
        return stacks;
    }

    // #region Storage

    /** Which place of a {@link MixUsePlanner.Jars} is the inventory; storage {@code i} is {@code i + 1}. */
    private static final int INVENTORY = 0;

    /**
     * @param stack A stack.
     * @return What it is to the Grinder, if it is a spice or a filled Spice Mix.
     */
    private static Optional<Held> heldOf(ItemStack stack) {
        return GrinderSpice.of(stack)
                .map(spice -> new Held(spice, spice.mix().isPresent() ? SpiceMixes.usesOf(stack) : 1));
    }

    /**
     * Reads what a saved item entry would be to the Grinder. Only Spice Mix
     * entries are parsed as whole stacks, since only they need their
     * components; anything else is judged by its ID.
     */
    private Optional<Held> heldOf(CompoundTag entry) {
        Item item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse(entry.getString("id"))).orElse(null);
        if (item == null)
            return Optional.empty();
        if (item == ModItems.SPICE_MIX.get())
            return ItemStack.parse(registries, entry).flatMap(SpiceSources::heldOf);
        return SpiceProfileRegistry.getDefault(item).isPresent()
                ? Optional.of(new Held(GrinderSpice.loose(item), 1))
                : Optional.empty();
    }

    /** @return How many items {@code pick} picks among the saved entries. */
    private int storedCount(CompoundTag saved, Held pick) {
        int count = 0;
        for (CompoundTag entry : ItemListNbt.entries(saved)) {
            if (heldOf(entry).filter(pick::picks).isPresent())
                count += ItemListNbt.countOf(entry);
        }
        return count;
    }

    /** @return How many items were taken, or {@code -1} if the storage didn't take them and was left as it was. */
    private int takeFromStorage(BlockEntity storage, Held pick, int wanted,
            Map<BlockEntity, CompoundTag> originals) {
        CompoundTag before = storage.saveWithoutMetadata(registries);
        int stored = storedCount(before, pick);
        int take = Math.min(stored, wanted);
        if (take <= 0)
            return 0;
        originals.putIfAbsent(storage, before.copy());

        if (storage instanceof Container container) {
            takeFromContainer(container, pick, take);
        } else {
            CompoundTag edited = before.copy();
            ItemListNbt.remove(edited, entry -> heldOf(entry).filter(pick::picks).isPresent(), take);
            storage.loadWithComponents(edited, registries);
        }
        storage.setChanged();
        int after = storedCount(storage.saveWithoutMetadata(registries), pick);
        if (after != stored - take) {
            revert(originals);
            return -1;
        }
        if (storage.getLevel() != null)
            storage.getLevel().sendBlockUpdated(storage.getBlockPos(), storage.getBlockState(),
                    storage.getBlockState(), 3);
        return take;
    }

    private static void takeFromContainer(Container container, Held pick, int amount) {
        int left = amount;
        for (int slot = 0; slot < container.getContainerSize() && left > 0; slot++) {
            ItemStack stack = container.getItem(slot);
            if (heldOf(stack).filter(pick::picks).isPresent())
                left -= container.removeItem(slot, Math.min(left, stack.getCount())).getCount();
        }
    }

    private void revert(Map<BlockEntity, CompoundTag> originals) {
        originals.forEach((storage, original) -> {
            storage.loadWithComponents(original, registries);
            storage.setChanged();
            if (storage.getLevel() != null)
                storage.getLevel().sendBlockUpdated(storage.getBlockPos(), storage.getBlockState(),
                        storage.getBlockState(), 3);
        });
    }

    // #region Inventory

    private static List<ItemStack> inventoryStacks(Inventory inventory) {
        List<ItemStack> stacks = new ArrayList<>(inventory.items);
        stacks.addAll(inventory.offhand);
        return stacks;
    }

    /** Removes {@code amount} items picked by {@code pick} from the inventory. */
    private void removeFromInventory(Held pick, int amount) {
        int left = amount;
        for (ItemStack stack : inventoryStacks(player.getInventory())) {
            if (left <= 0)
                break;
            if (heldOf(stack).filter(pick::picks).isPresent()) {
                int taken = Math.min(left, stack.getCount());
                stack.shrink(taken);
                left -= taken;
            }
        }
    }
}
