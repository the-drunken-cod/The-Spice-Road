package com.drunkencod.spice_road.registry;

import java.util.function.Supplier;

import net.minecraft.sounds.SoundEvent;

import com.drunkencod.spice_road.platform.Services;

/**
 * Custom {@link SoundEvent}s, via {@link Services#REGISTRY}. What they play is
 * defined in {@code sounds.json}.
 */
public final class ModSounds {
    /** An item is hung onto a Drying Rack. */
    public static final Supplier<SoundEvent> DRYING_RACK_ADD_ITEM = Services.REGISTRY
            .registerSoundEvent("block.drying_rack.add_item");

    /** An item is taken from a Drying Rack. */
    public static final Supplier<SoundEvent> DRYING_RACK_REMOVE_ITEM = Services.REGISTRY
            .registerSoundEvent("block.drying_rack.remove_item");

    /** An item is added to a Spice Rack. */
    public static final Supplier<SoundEvent> SPICE_RACK_ADD_ITEM = Services.REGISTRY
            .registerSoundEvent("block.spice_rack.add_item");

    /** A Spice Trader works at its Spice Rack. */
    public static final Supplier<SoundEvent> SPICE_TRADER_WORK = Services.REGISTRY
            .registerSoundEvent("entity.villager.work_spice_trader");

    /** The Soil Analyzer finishes taking a sample. */
    public static final Supplier<SoundEvent> SOIL_ANALYZER_FINISH_SAMPLING = Services.REGISTRY
            .registerSoundEvent("item.soil_analyzer.finish_sampling");

    /** The Psychrometer finishes taking a reading. */
    public static final Supplier<SoundEvent> PSYCHROMETER_FINISH_MEASURING = Services.REGISTRY
            .registerSoundEvent("item.psychrometer.finish_measuring");

    /** The Soaked Psychrometer dries into a Dry Psychrometer. */
    public static final Supplier<SoundEvent> PSYCHROMETER_DRY_OUT = Services.REGISTRY
            .registerSoundEvent("item.psychrometer.dry_out");

    private ModSounds() {
    }

    /**
     * No-op other than forcing this class (and therefore its static
     * initializers) to load.
     */
    public static void register() {
    }
}
