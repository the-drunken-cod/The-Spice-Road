package com.drunkencod.spice_road.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.block.SpiceTree;
import com.drunkencod.spice_road.block.SpiceTrees;
import com.drunkencod.spice_road.block.SpiceVines;
import com.drunkencod.spice_road.datagen.ItemModelHelper;
import com.drunkencod.spice_road.grinder.SpiceGrinderItem;
import com.drunkencod.spice_road.item.BiostimulantItem;
import com.drunkencod.spice_road.item.JarItem;
import com.drunkencod.spice_road.mix.MixPresetRegistry;
import com.drunkencod.spice_road.mix.SpiceMixItem;
import com.drunkencod.spice_road.mix.SpiceMixes;
import com.drunkencod.spice_road.platform.Services;
import com.drunkencod.spice_road.psychrometer.PsychrometerItem;
import com.drunkencod.spice_road.soil.SoilAnalyzerItem;
import com.drunkencod.spice_road.spice.ProcessedSpice;
import com.drunkencod.spice_road.spice.Spice;

/**
 * Central item registry helpers: creative tab contents and item lookup.
 * <p>
 * Items are registered using
 * {@link IRegistryHelper#registerItem(String, Supplier)};
 * items that need a flat item model are queued via
 * {@link com.drunkencod.spice_road.datagen.ItemModelHelper#addFlatItem}.
 */
public class ModItems {

    /** The Spice Grinder, which opens the seasoning GUI. */
    public static Supplier<SpiceGrinderItem> SPICE_GRINDER;

    /** The Soil Analyzer, which tells what Spice grows in the soil around it. */
    public static Supplier<SoilAnalyzerItem> SOIL_ANALYZER;

    /** The Biostimulant, which may spawn a satellite patch of the local Spice. */
    public static Supplier<BiostimulantItem> BIOSTIMULANT;

    /** The Psychrometer before it is soaked in water, which can't measure yet. */
    public static Supplier<PsychrometerItem> DRY_PSYCHROMETER;

    /** The soaked Psychrometer, which tells the local Climate. */
    public static Supplier<PsychrometerItem> SOAKED_PSYCHROMETER;

    /** The empty jar, the base of every Spice Mix. */
    public static Supplier<Item> JAR;

    /** A jar filled with spices. */
    public static Supplier<SpiceMixItem> SPICE_MIX;

    /** The pottery sherd with the spice pattern, found in a Collapsed Wheelbarrow's suspicious gravel. */
    public static Supplier<Item> SPICE_POTTERY_SHERD;

    /**
     * Registers the Spice Grinder, with a flat item model. Must be called during
     * mod initialization (see {@code SpiceRoad#init()}).
     */
    public static void registerGrinder() {
        SPICE_GRINDER = Services.REGISTRY.registerItem("spice_grinder",
                () -> new SpiceGrinderItem(ModBlocks.SPICE_GRINDER.get()));
        ItemModelHelper.addFlatItem("spice_grinder", ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
                "item/spice_grinder"));
    }

    /**
     * Registers the Soil Analyzer, with a flat item model. Its durability is
     * not set here but through {@link SoilAnalyzerItem#configuredDurability}, since
     * the common config isn't loaded yet when items are registered on NeoForge.
     * Must be called during mod initialization (see {@code SpiceRoad#init()}).
     */
    public static void registerSoilAnalyzer() {
        SOIL_ANALYZER = Services.REGISTRY.registerItem("soil_analyzer", SoilAnalyzerItem::new);
        ItemModelHelper.addFlatItem("soil_analyzer", ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
                "item/soil_analyzer"));
    }

    /**
     * Registers the Biostimulant, with a flat item model. Must be called during
     * mod initialization (see {@code SpiceRoad#init()}).
     */
    public static void registerBiostimulant() {
        BIOSTIMULANT = Services.REGISTRY.registerItem("biostimulant", BiostimulantItem::new);
        ItemModelHelper.addFlatItem("biostimulant", ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
                "item/biostimulant"));
    }

    /**
     * Registers the dry and the soaked Psychrometer, with flat item models. The
     * soaked one's durability is not set here but through
     * {@link PsychrometerItem#configuredDurability}, since the common config isn't
     * loaded yet when items are registered on NeoForge. Must be called during mod
     * initialization (see {@code SpiceRoad#init()}).
     */
    public static void registerPsychrometers() {
        DRY_PSYCHROMETER = Services.REGISTRY.registerItem("dry_psychrometer", () -> new PsychrometerItem(false));
        SOAKED_PSYCHROMETER = Services.REGISTRY.registerItem("soaked_psychrometer",
                () -> new PsychrometerItem(true));
        ItemModelHelper.addFlatItem("dry_psychrometer", ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
                "item/dry_psychrometer"));
        ItemModelHelper.addFlatItem("soaked_psychrometer", ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
                "item/soaked_psychrometer"));
    }

    /**
     * Registers the empty jar, with a flat item model, and the Spice Mix, whose
     * model (with one override per Mix Preset) is datagenned separately. Must be
     * called during mod initialization (see {@code SpiceRoad#init()}).
     */
    public static void registerSpiceMixes() {
        JAR = Services.REGISTRY.registerItem("jar", () -> new JarItem(new Item.Properties()));
        ItemModelHelper.addFlatItem("jar", ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "item/jar"));
        SPICE_MIX = Services.REGISTRY.registerItem("spice_mix",
                () -> new SpiceMixItem(new Item.Properties().craftRemainder(JAR.get())));
    }

    /**
     * Registers the Spice Pottery Sherd, with a flat item model. Its pattern is
     * {@link ModPotPatterns#SPICE}. Must be called during mod initialization (see
     * {@code SpiceRoad#init()}).
     */
    public static void registerPotterySherds() {
        SPICE_POTTERY_SHERD = Services.REGISTRY.registerItem("spice_pottery_sherd",
                () -> new Item(new Item.Properties()));
        ItemModelHelper.addFlatItem("spice_pottery_sherd", ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
                "item/spice_pottery_sherd"));
    }

    // #region creative tabs

    /**
     * Fills the generic creative tab.
     *
     * @param output The tab's item output.
     */
    public static void populateGenericTab(CreativeModeTab.Output output) {
        // spice grinder
        output.accept(SPICE_GRINDER.get().getDefaultInstance());
        // soil analyzer
        output.accept(SOIL_ANALYZER.get().getDefaultInstance());
        // biostimulant
        output.accept(BIOSTIMULANT.get().getDefaultInstance());
        // psychrometers
        output.accept(DRY_PSYCHROMETER.get().getDefaultInstance());
        output.accept(SOAKED_PSYCHROMETER.get().getDefaultInstance());
        // pottery sherds
        output.accept(SPICE_POTTERY_SHERD.get().getDefaultInstance());
        // blockentities
        ModBlocks.DRYING_RACK_ITEMS.values().forEach(rack -> output.accept(rack.get().getDefaultInstance()));
        ModBlocks.SPICE_RACK_ITEMS.values().forEach(rack -> output.accept(rack.get().getDefaultInstance()));
        // spice mixes
        output.accept(JAR.get().getDefaultInstance());
        MixPresetRegistry.getAll().forEach((id, preset) -> SpiceMixes.ofPreset(id, preset)
                .ifPresent(stack -> output.accept(stack)));
    }

    /**
     * Fills the spices creative tab with every {@link Spice}'s seeds, tree
     * blocks, vine, raw item and Processed Spice items, in enum order.
     *
     * @param output The tab's item output.
     */
    public static void populateSpicesTab(CreativeModeTab.Output output) {
        for (Spice spice : Spice.values()) {
            Item spiceSeeds = Spice.getSeedsById(spice.getId());
            Item spiceRaw = byId(spice.getId());

            if (spiceRaw != null)
                output.accept(spiceRaw.getDefaultInstance());

            for (ProcessedSpice processed : ProcessedSpice.bySource(spice)) {
                Item processedItem = processed.getItem();
                if (processedItem != null)
                    output.accept(processedItem.getDefaultInstance());
            }

            if (spiceSeeds != null)
                output.accept(spiceSeeds.getDefaultInstance());

            SpiceTree tree = SpiceTrees.getRegistered().get(spice);
            if (tree != null)
                tree.getBlockItems().forEach(item -> output.accept(item.getDefaultInstance()));

            SpiceVines.RegisteredSpiceVine vine = SpiceVines.getRegistered().get(spice);
            if (vine != null)
                output.accept(vine.vineItem().get().getDefaultInstance());
        }
    }

    // #region Item byPath

    /** Returns the item with the given registry ID path */
    public static @Nullable Item byPath(String path) {
        ResourceLocation itemId = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, path);
        return BuiltInRegistries.ITEM.getOptional(itemId).orElse(null);
    }

    /**
     * Returns the spice road item with the given enum ID from the registry, if it
     * exists.
     */
    public static @Nullable Item byId(String id) {
        return ModItems.byPath(id);
    }
}
