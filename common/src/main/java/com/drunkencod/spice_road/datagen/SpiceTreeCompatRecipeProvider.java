package com.drunkencod.spice_road.datagen;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.block.SpiceTree;
import com.drunkencod.spice_road.block.SpiceTrees;

/**
 * Datagens optional mod-compat recipes that strip {@link SpiceTree.HarvestPart#BARK}
 * Spice Tree logs and wood into their stripped variant plus the tree's Spice,
 * mirroring what stripping the placed block in-world yields:
 * <ul>
 * <li>Create's Mechanical Saw ({@code create:cutting}). Written to the exact
 * ID of the plain stripping recipe Create generates at runtime for
 * every {@code *_log}/{@code stripped_*_log} pair, so it replaces that recipe
 * instead of competing with it (Create's runtime pack has the lowest
 * priority).</li>
 * <li>Farmer's Delight's Cutting Board ({@code farmersdelight:cutting}).</li>
 * </ul>
 * Each recipe carries both NeoForge and Fabric load conditions, so it's only
 * loaded when the target mod is present. Implemented as a plain
 * {@link DataProvider} writing raw JSON, since neither mod is a compile-time
 * dependency.
 * <p>
 * The Spice count is always 1, since recipes can't read a player's Luck.
 */
public class SpiceTreeCompatRecipeProvider implements DataProvider {

    private final PackOutput.PathProvider recipePathProvider;

    public SpiceTreeCompatRecipeProvider(PackOutput output) {
        this.recipePathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipe");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        List<CompletableFuture<?>> futures = new ArrayList<>();

        SpiceTrees.getRegistered().values().stream()
                .filter(tree -> tree.getHarvestPart() == SpiceTree.HarvestPart.BARK)
                .forEach(tree -> {
                    Item product = tree.getProductItem().get();
                    writeStripRecipes(cachedOutput, futures, tree.getLog().get(), tree.getStrippedLog().get(), product);
                    writeStripRecipes(cachedOutput, futures, tree.getWood().get(), tree.getStrippedWood().get(),
                            product);
                });

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    /**
     * Writes the Create and Farmer's Delight recipes stripping one unstripped
     * block into its stripped counterpart plus the tree's Spice.
     *
     * @param unstripped The log or wood block.
     * @param stripped   The stripped log or stripped wood block.
     * @param product    The Spice dropped alongside.
     */
    private void writeStripRecipes(CachedOutput cachedOutput, List<CompletableFuture<?>> futures, Block unstripped,
            Block stripped, Item product) {
        ResourceLocation log = BuiltInRegistries.BLOCK.getKey(unstripped);
        ResourceLocation strippedLog = BuiltInRegistries.BLOCK.getKey(stripped);
        int count = 1;

        ResourceLocation createId = ResourceLocation.fromNamespaceAndPath("create",
                "cutting/runtime_generated/compat/" + log.getNamespace() + "/" + log.getPath() + "_to_"
                        + strippedLog.getPath());
        futures.add(DataProvider.saveStable(cachedOutput, createCuttingRecipe(log, strippedLog, product, count),
                recipePathProvider.json(createId)));

        ResourceLocation farmersDelightId = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
                "compat/farmersdelight/cutting/" + log.getPath());
        futures.add(DataProvider.saveStable(cachedOutput,
                farmersDelightCuttingRecipe(log, strippedLog, product, count),
                recipePathProvider.json(farmersDelightId)));
    }

    private static JsonObject createCuttingRecipe(ResourceLocation log, ResourceLocation strippedLog, Item product,
            int count) {
        JsonObject recipe = CompatRecipeJson.withModLoadedConditions("create");
        recipe.addProperty("type", "create:cutting");
        recipe.add("ingredients", singleItemIngredient(log));
        recipe.addProperty("processing_time", 50);

        JsonArray results = new JsonArray();
        results.add(CompatRecipeJson.itemStack(strippedLog, 1));
        if (count > 0)
            results.add(CompatRecipeJson.itemStack(BuiltInRegistries.ITEM.getKey(product), count));
        recipe.add("results", results);
        return recipe;
    }

    private static JsonObject farmersDelightCuttingRecipe(ResourceLocation log, ResourceLocation strippedLog,
            Item product, int count) {
        JsonObject recipe = CompatRecipeJson.withModLoadedConditions("farmersdelight");
        recipe.addProperty("type", "farmersdelight:cutting");
        recipe.add("ingredients", singleItemIngredient(log));

        JsonArray results = new JsonArray();
        results.add(wrapItem(CompatRecipeJson.itemStack(strippedLog, 1)));
        if (count > 0)
            results.add(wrapItem(CompatRecipeJson.itemStack(BuiltInRegistries.ITEM.getKey(product), count)));
        recipe.add("result", results);

        JsonObject sound = new JsonObject();
        sound.addProperty("sound_id", "minecraft:item.axe.strip");
        recipe.add("sound", sound);

        JsonObject stripAbility = new JsonObject();
        stripAbility.addProperty("type", "farmersdelight:item_ability");
        stripAbility.addProperty("action", "axe_strip");
        JsonObject axesTag = new JsonObject();
        axesTag.addProperty("tag", "minecraft:axes");
        JsonArray tool = new JsonArray();
        tool.add(stripAbility);
        tool.add(axesTag);
        recipe.add("tool", tool);
        return recipe;
    }

    private static JsonArray singleItemIngredient(ResourceLocation item) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", item.toString());
        JsonArray ingredients = new JsonArray();
        ingredients.add(ingredient);
        return ingredients;
    }

    private static JsonObject wrapItem(JsonObject stack) {
        JsonObject wrapper = new JsonObject();
        wrapper.add("item", stack);
        return wrapper;
    }

    @Override
    public String getName() {
        return "Spice Tree Compat Recipes";
    }
}
