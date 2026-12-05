package com.drunkencod.spice_road.soil;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;

import com.drunkencod.spice_road.registry.ModDataComponents;
import com.drunkencod.spice_road.registry.ModRecipeSerializers;

/**
 * A shapeless recipe that clears the {@link SoilSamples} of a Soil Analyzer,
 * written like {@code minecraft:crafting_shapeless}. It differs in two ways: it
 * only matches while the Soil Analyzer holds samples, so it can't be used to
 * repair it; and the result is the same item with everything but the samples
 * kept, like its damage, enchantments and name.
 */
public class SoilSamplesClearRecipe extends ShapelessRecipe {

    /**
     * @param group       The recipe book group.
     * @param category    The recipe book category.
     * @param result      The Soil Analyzer, for recipe viewers.
     * @param ingredients The Soil Analyzer.
     */
    public SoilSamplesClearRecipe(String group, CraftingBookCategory category, ItemStack result,
            NonNullList<Ingredient> ingredients) {
        super(group, category, result, ingredients);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (!super.matches(input, level))
            return false;
        for (ItemStack stack : input.items()) {
            if (stack.has(ModDataComponents.SOIL_SAMPLES.get()))
                return true;
        }
        return false;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        for (ItemStack stack : input.items()) {
            if (stack.has(ModDataComponents.SOIL_SAMPLES.get())) {
                ItemStack result = stack.copyWithCount(1);
                result.remove(ModDataComponents.SOIL_SAMPLES.get());
                return result;
            }
        }
        return super.assemble(input, registries);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.SOIL_SAMPLES_CLEAR.get();
    }

    /** Reads and sends the recipe exactly like a shapeless one. */
    public static class Serializer implements RecipeSerializer<SoilSamplesClearRecipe> {

        private static final MapCodec<SoilSamplesClearRecipe> CODEC = RecipeSerializer.SHAPELESS_RECIPE.codec()
                .xmap(Serializer::from, recipe -> recipe);

        private static final StreamCodec<RegistryFriendlyByteBuf, SoilSamplesClearRecipe> STREAM_CODEC = RecipeSerializer.SHAPELESS_RECIPE
                .streamCodec().map(Serializer::from, recipe -> recipe);

        private static SoilSamplesClearRecipe from(ShapelessRecipe recipe) {
            return new SoilSamplesClearRecipe(recipe.getGroup(), recipe.category(),
                    recipe.getResultItem(RegistryAccess.EMPTY), recipe.getIngredients());
        }

        @Override
        public MapCodec<SoilSamplesClearRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SoilSamplesClearRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
