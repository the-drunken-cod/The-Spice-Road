package com.drunkencod.spice_road.spice;

import java.util.Arrays;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.registry.ModItems;

/**
 * One member per Processed Spice: an item made from a {@link Spice} by a
 * {@link ProcessingMethod}, e.g. dried nutmeg. It's its own item with its own
 * ID and Spice Profile. A Spice may have several Processed Spices or none, and
 * their names don't have to follow the raw item's.
 * <p>
 * Each member gets an item registered under {@link #getId()}; its profile
 * comes from a {@code spice_profile} JSON like any other Spice Item's.
 */
public enum ProcessedSpice {
    DRIED_ALLSPICE("dried_allspice", Spice.ALLSPICE, ProcessingMethod.DRYING),
    DRIED_CLOVE("dried_clove", Spice.CLOVE, ProcessingMethod.DRYING),
    DRIED_FENUGREEK("dried_fenugreek", Spice.FENUGREEK, ProcessingMethod.DRYING),
    DRIED_LONG_PEPPER("dried_long_pepper", Spice.LONG_PEPPER, ProcessingMethod.DRYING),
    DRIED_MUSTARD("dried_mustard", Spice.MUSTARD, ProcessingMethod.DRYING),
    DRIED_NUTMEG("dried_nutmeg", Spice.NUTMEG, ProcessingMethod.DRYING),
    DRIED_STAR_ANISE("dried_star_anise", Spice.STAR_ANISE, ProcessingMethod.DRYING),
    DRIED_TONKA("dried_tonka", Spice.TONKA, ProcessingMethod.DRYING);

    private final String id;
    private final Spice source;
    private final ProcessingMethod method;

    ProcessedSpice(String id, Spice source, ProcessingMethod method) {
        this.id = id;
        this.source = source;
        this.method = method;
    }

    /**
     * @return The registry path of this Processed Spice's item, e.g.
     *         {@code "dried_nutmeg"}.
     */
    public String getId() {
        return id;
    }

    /** @return The Spice this is made from. */
    public Spice getSource() {
        return source;
    }

    /** @return How this is made from {@link #getSource()}. */
    public ProcessingMethod getMethod() {
        return method;
    }

    /** @return The {@link Tier} of {@link #getSource()}. */
    public Tier getTier() {
        return source.getTier();
    }

    /**
     * @return This Processed Spice's registered item, or {@code null} before
     *         registration.
     */
    public @Nullable Item getItem() {
        return ModItems.byPath(id);
    }

    /**
     * @param source A Spice.
     * @return Every Processed Spice made from {@code source}, in enum order.
     */
    public static List<ProcessedSpice> bySource(Spice source) {
        return Arrays.stream(values()).filter(processed -> processed.source == source).toList();
    }

    /**
     * @param source A Spice.
     * @return The item tag {@code spice_road:spice/<id>} holding {@code source}'s
     *         raw item and all of its Processed Spices, so a Mix Preset slot can
     *         take either; {@code null} if {@code source} has no Processed Spice.
     */
    public static @Nullable TagKey<Item> variantTag(Spice source) {
        if (bySource(source).isEmpty())
            return null;
        return TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "spice/" + source.getId()));
    }
}
