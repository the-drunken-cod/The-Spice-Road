package com.drunkencod.spice_road.datagen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import com.drunkencod.spice_road.block.SpiceTree;
import com.drunkencod.spice_road.block.SpiceTrees;
import com.drunkencod.spice_road.spice.Spice;

/**
 * Datagens the vanilla-style recipes of every Spice Tree's wooden blocks, each
 * with a recipe-book unlock advancement:
 * <ul>
 * <li>Shapeless recipes converting the log, stripped log, wood and stripped
 * wood into 4 planks. Each tree Spice's target {@link VanillaPlanksType} is
 * looked up in {@link #PLANKS_TYPES}, picked by texture/color resemblance
 * rather than by which vanilla tree it's "meant" to be; a Spice missing from
 * that map defaults to {@link VanillaPlanksType#JUNGLE}, matching the
 * Jungle-based block properties every {@link SpiceTree} log currently
 * copies.</li>
 * <li>Shaped 2x2 recipes crafting 3 wood from 4 logs, and 3 stripped wood from
 * 4 stripped logs.</li>
 * </ul>
 * Plain {@link DataProvider} writing raw JSON, so it runs unchanged on both
 * loaders.
 */
public class SpiceTreeWoodRecipeProvider implements DataProvider {

    /** Each tree Spice's planks type; Spices missing here default to {@link VanillaPlanksType#JUNGLE}. */
    private static final Map<Spice, VanillaPlanksType> PLANKS_TYPES = Map.of(
            Spice.CINNAMON, VanillaPlanksType.ACACIA);

    private final PackOutput.PathProvider recipePathProvider;
    private final PackOutput.PathProvider advancementPathProvider;

    public SpiceTreeWoodRecipeProvider(PackOutput output) {
        this.recipePathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipe");
        this.advancementPathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "advancement");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        List<CompletableFuture<?>> futures = new ArrayList<>();

        SpiceTrees.getRegistered().forEach((spice, tree) -> {
            VanillaPlanksType planksType = PLANKS_TYPES.getOrDefault(spice, VanillaPlanksType.JUNGLE);
            for (Block block : List.of(tree.getLog().get(), tree.getStrippedLog().get(), tree.getWood().get(),
                    tree.getStrippedWood().get()))
                futures.add(writePlanksRecipe(cachedOutput, block, planksType));

            futures.add(writeWoodRecipe(cachedOutput, tree.getLog().get(), tree.getWood().get()));
            futures.add(writeWoodRecipe(cachedOutput, tree.getStrippedLog().get(), tree.getStrippedWood().get()));
        });

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    /**
     * Writes one log-to-planks recipe plus its unlock advancement.
     *
     * @param cachedOutput The datagen output cache.
     * @param log          The log, stripped log, wood or stripped wood block to convert.
     * @param planksType   The vanilla planks type it converts into.
     * @return A future completing once both files are written.
     */
    private CompletableFuture<?> writePlanksRecipe(CachedOutput cachedOutput, Block log, VanillaPlanksType planksType) {
        ResourceLocation logId = BuiltInRegistries.BLOCK.getKey(log);
        ResourceLocation planksId = BuiltInRegistries.ITEM.getKey(planksType.getPlanks());
        ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath(logId.getNamespace(),
                planksId.getPath() + "_from_" + logId.getPath());

        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shapeless");
        recipe.addProperty("category", "building");
        recipe.addProperty("group", "planks");
        JsonArray ingredients = new JsonArray();
        ingredients.add(itemIngredient(logId));
        recipe.add("ingredients", ingredients);
        recipe.add("result", itemStack(planksId, 4));

        return saveRecipe(cachedOutput, recipeId, recipe, logId);
    }

    /**
     * Writes one 2x2 recipe crafting 3 wood from 4 logs, plus its unlock
     * advancement. The recipe is named after the wood block.
     *
     * @param cachedOutput The datagen output cache.
     * @param log          The log (or stripped log) block to craft from.
     * @param wood         The wood (or stripped wood) block it crafts.
     * @return A future completing once both files are written.
     */
    private CompletableFuture<?> writeWoodRecipe(CachedOutput cachedOutput, Block log, Block wood) {
        ResourceLocation logId = BuiltInRegistries.BLOCK.getKey(log);
        ResourceLocation woodId = BuiltInRegistries.BLOCK.getKey(wood);

        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", "building");
        recipe.addProperty("group", "bark");
        JsonArray pattern = new JsonArray();
        pattern.add("##");
        pattern.add("##");
        recipe.add("pattern", pattern);
        JsonObject key = new JsonObject();
        key.add("#", itemIngredient(logId));
        recipe.add("key", key);
        recipe.add("result", itemStack(woodId, 3));

        return saveRecipe(cachedOutput, woodId, recipe, logId);
    }

    /**
     * Saves {@code recipe} and an unlock advancement granting it once the
     * player has {@code triggerItem}.
     *
     * @return A future completing once both files are written.
     */
    private CompletableFuture<?> saveRecipe(CachedOutput cachedOutput, ResourceLocation recipeId, JsonObject recipe,
            ResourceLocation triggerItem) {
        CompletableFuture<?> recipeFuture = DataProvider.saveStable(cachedOutput, recipe,
                recipePathProvider.json(recipeId));
        CompletableFuture<?> advancementFuture = DataProvider.saveStable(cachedOutput,
                unlockAdvancement(recipeId, triggerItem),
                advancementPathProvider.json(recipeId.withPrefix("recipes/building_blocks/")));
        return CompletableFuture.allOf(recipeFuture, advancementFuture);
    }

    private static JsonObject itemIngredient(ResourceLocation item) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", item.toString());
        return ingredient;
    }

    private static JsonObject itemStack(ResourceLocation item, int count) {
        JsonObject result = new JsonObject();
        result.addProperty("id", item.toString());
        result.addProperty("count", count);
        return result;
    }

    /**
     * @param recipeId    The recipe's ID, granted as a reward.
     * @param triggerItem The item whose presence in inventory unlocks the recipe.
     * @return The {@code minecraft:recipes/root}-parented unlock advancement.
     */
    private static JsonObject unlockAdvancement(ResourceLocation recipeId, ResourceLocation triggerItem) {
        JsonObject advancement = new JsonObject();
        advancement.addProperty("parent", "minecraft:recipes/root");

        JsonObject rewards = new JsonObject();
        JsonArray recipes = new JsonArray();
        recipes.add(recipeId.toString());
        rewards.add("recipes", recipes);
        advancement.add("rewards", rewards);

        JsonObject itemPredicate = new JsonObject();
        itemPredicate.addProperty("items", triggerItem.toString());
        JsonArray items = new JsonArray();
        items.add(itemPredicate);
        JsonObject conditions = new JsonObject();
        conditions.add("items", items);
        JsonObject hasLog = new JsonObject();
        hasLog.addProperty("trigger", "minecraft:inventory_changed");
        hasLog.add("conditions", conditions);
        JsonObject criteria = new JsonObject();
        criteria.add("has_log", hasLog);
        advancement.add("criteria", criteria);

        JsonArray requirement = new JsonArray();
        requirement.add("has_log");
        JsonArray requirements = new JsonArray();
        requirements.add(requirement);
        advancement.add("requirements", requirements);

        return advancement;
    }

    @Override
    public String getName() {
        return "Spice Tree Wood Recipes";
    }
}
