package com.drunkencod.spice_road.psychrometer;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;

import com.drunkencod.spice_road.registry.ModRecipeSerializers;

/**
 * A shapeless recipe that soaks a Dry Psychrometer, written like
 * {@code minecraft:crafting_shapeless}. It differs in two ways: a potion among
 * the ingredients only counts while it is a plain water bottle, so the water
 * container ingredient can simply be {@code #spice_road:water_containers}; and
 * the enchantments and name of the Dry Psychrometer carry over to the result.
 */
public class PsychrometerSoakRecipe extends ShapelessRecipe {

    /**
     * @param group       The recipe book group.
     * @param category    The recipe book category.
     * @param result      The soaked Psychrometer.
     * @param ingredients The Dry Psychrometer and the water container.
     */
    public PsychrometerSoakRecipe(String group, CraftingBookCategory category, ItemStack result,
            NonNullList<Ingredient> ingredients) {
        super(group, category, result, ingredients);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (!super.matches(input, level))
            return false;
        for (ItemStack stack : input.items()) {
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            if (contents != null && !contents.is(Potions.WATER))
                return false;
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack result = super.assemble(input, registries);
        for (ItemStack stack : input.items()) {
            if (stack.getItem() instanceof PsychrometerItem)
                return PsychrometerItem.carryOver(stack, result);
        }
        return result;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = super.getRemainingItems(input);
        for (int slot = 0; slot < remaining.size(); slot++) {
            if (remaining.get(slot).isEmpty() && input.getItem(slot).is(Items.POTION))
                remaining.set(slot, new ItemStack(Items.GLASS_BOTTLE));
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.PSYCHROMETER_SOAK.get();
    }

    /** Reads and sends the recipe exactly like a shapeless one. */
    public static class Serializer implements RecipeSerializer<PsychrometerSoakRecipe> {

        private static final MapCodec<PsychrometerSoakRecipe> CODEC = RecipeSerializer.SHAPELESS_RECIPE.codec()
                .xmap(Serializer::from, recipe -> recipe);

        private static final StreamCodec<RegistryFriendlyByteBuf, PsychrometerSoakRecipe> STREAM_CODEC = RecipeSerializer.SHAPELESS_RECIPE
                .streamCodec().map(Serializer::from, recipe -> recipe);

        private static PsychrometerSoakRecipe from(ShapelessRecipe recipe) {
            return new PsychrometerSoakRecipe(recipe.getGroup(), recipe.category(),
                    recipe.getResultItem(RegistryAccess.EMPTY), recipe.getIngredients());
        }

        @Override
        public MapCodec<PsychrometerSoakRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, PsychrometerSoakRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
