package com.drunkencod.spice_road.grinder;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import com.drunkencod.spice_road.mix.SpiceMix;
import com.drunkencod.spice_road.mix.SpiceMixes;
import com.drunkencod.spice_road.registry.ModDataComponents;
import com.drunkencod.spice_road.registry.ModItems;
import com.drunkencod.spice_road.spice.SpiceProfileRegistry;

/**
 * One kind of thing the Spice Grinder can add to a food: a loose Spice Item, or
 * a Spice Mix with particular contents. Mixes with different contents are
 * different kinds, even though they are the same item, and so are mixes with
 * different custom names (like when renamed in an anvil). How many uses a mix
 * has left doesn't make it a different kind.
 *
 * @param item The Spice Item, or the Spice Mix item for a mix.
 * @param mix  What the mix holds, empty for a loose spice.
 * @param name The custom name of the mix, empty if it has none and for a loose
 *             spice.
 */
public record GrinderSpice(Item item, Optional<SpiceMix> mix, Optional<Component> name) {

    /** Network codec. */
    public static final StreamCodec<RegistryFriendlyByteBuf, GrinderSpice> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.ITEM), GrinderSpice::item,
            ByteBufCodecs.optional(SpiceMix.STREAM_CODEC), GrinderSpice::mix,
            ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC), GrinderSpice::name,
            GrinderSpice::new);

    /**
     * @param item A Spice Item.
     * @return It as a loose spice.
     */
    public static GrinderSpice loose(Item item) {
        return new GrinderSpice(item, Optional.empty(), Optional.empty());
    }

    /**
     * @param stack A stack.
     * @return What the Grinder would add from it: a mix if it is a filled Spice
     *         Mix, a loose spice if it is a Spice Item, or nothing otherwise.
     */
    public static Optional<GrinderSpice> of(ItemStack stack) {
        if (stack.isEmpty())
            return Optional.empty();
        SpiceMix mix = stack.get(ModDataComponents.SPICE_MIX.get());
        if (mix != null)
            return Optional.of(new GrinderSpice(stack.getItem(), Optional.of(mix),
                    Optional.ofNullable(stack.get(DataComponents.CUSTOM_NAME))));
        if (SpiceProfileRegistry.getDefault(stack.getItem()).isPresent())
            return Optional.of(loose(stack.getItem()));
        return Optional.empty();
    }

    /**
     * @param counts How many of each kind.
     * @return How many of each Spice Item those hold together.
     */
    public static Map<Item, Integer> expand(Map<GrinderSpice, Integer> counts) {
        Map<Item, Integer> spices = new LinkedHashMap<>();
        counts.forEach((spice, count) -> spice.perUnit()
                .forEach((item, amount) -> spices.merge(item, amount * count, Integer::sum)));
        return spices;
    }

    /** @return Whether it is valid to add: a Spice Item, or a Spice Mix item holding spices. */
    public boolean isValid() {
        return mix.map(contents -> item == ModItems.SPICE_MIX.get() && !contents.spices().isEmpty())
                .orElseGet(() -> SpiceProfileRegistry.getDefault(item).isPresent());
    }

    /** @return How many of each Spice Item one of it holds. */
    public Map<Item, Integer> perUnit() {
        return mix.map(SpiceMix::spices).orElseGet(() -> Map.of(item, 1));
    }

    /** @return A stack of one, for showing it, with the custom name it has. */
    public ItemStack displayStack() {
        ItemStack stack = mix.map(SpiceMixes::stackOf).orElseGet(item::getDefaultInstance);
        name.ifPresent(custom -> stack.set(DataComponents.CUSTOM_NAME, custom));
        return stack;
    }
}
