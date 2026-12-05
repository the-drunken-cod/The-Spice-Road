package com.drunkencod.spice_road.registry;

import java.util.function.Supplier;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

import com.drunkencod.spice_road.drying.DryingRecipe;
import com.drunkencod.spice_road.mix.SpiceMixRecipe;
import com.drunkencod.spice_road.platform.Services;
import com.drunkencod.spice_road.psychrometer.PsychrometerSoakRecipe;
import com.drunkencod.spice_road.rack.WoodRackRecipe;
import com.drunkencod.spice_road.soil.SoilSamplesClearRecipe;

/**
 * Custom {@link RecipeSerializer}s, via {@link Services#REGISTRY}.
 */
public final class ModRecipeSerializers {

    /**
     * Crafting a Spice Mix from a jar and loose spices - see
     * {@link SpiceMixRecipe}. Recipe type {@code spice_road:crafting_special_spice_mix}.
     */
    public static final Supplier<RecipeSerializer<SpiceMixRecipe>> SPICE_MIX = Services.REGISTRY
            .registerRecipeSerializer("crafting_special_spice_mix",
                    () -> new SimpleCraftingRecipeSerializer<>(SpiceMixRecipe::new));

    /**
     * Drying an item on a Drying Rack - see {@link DryingRecipe}. Serializer
     * ID {@code spice_road:drying}.
     */
    public static final Supplier<RecipeSerializer<DryingRecipe>> DRYING = Services.REGISTRY
            .registerRecipeSerializer("drying", DryingRecipe.Serializer::new);

    /**
     * Crafting a Spice Rack or Drying Rack of the wood of a slab - see
     * {@link WoodRackRecipe}. Serializer ID {@code spice_road:crafting_wood_rack}.
     */
    public static final Supplier<RecipeSerializer<WoodRackRecipe>> WOOD_RACK = Services.REGISTRY
            .registerRecipeSerializer("crafting_wood_rack", WoodRackRecipe.Serializer::new);

    /**
     * Soaking a Dry Psychrometer with a water container - see
     * {@link PsychrometerSoakRecipe}. Serializer ID
     * {@code spice_road:crafting_soak_psychrometer}.
     */
    public static final Supplier<RecipeSerializer<PsychrometerSoakRecipe>> PSYCHROMETER_SOAK = Services.REGISTRY
            .registerRecipeSerializer("crafting_soak_psychrometer", PsychrometerSoakRecipe.Serializer::new);

    /**
     * Clearing the samples of a Soil Analyzer - see
     * {@link SoilSamplesClearRecipe}. Serializer ID
     * {@code spice_road:crafting_clear_soil_samples}.
     */
    public static final Supplier<RecipeSerializer<SoilSamplesClearRecipe>> SOIL_SAMPLES_CLEAR = Services.REGISTRY
            .registerRecipeSerializer("crafting_clear_soil_samples", SoilSamplesClearRecipe.Serializer::new);

    private ModRecipeSerializers() {
    }

    /**
     * No-op other than forcing this class (and therefore its static
     * initializers) to load.
     */
    public static void register() {
    }
}
