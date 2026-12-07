package com.drunkencod.spice_road;

import com.drunkencod.spice_road.advancement.FoodEatenAdvancements;
import com.drunkencod.spice_road.advancement.ModCriteriaTriggers;
import com.drunkencod.spice_road.block.SpicePlants;
import com.drunkencod.spice_road.block.SpiceTrees;
import com.drunkencod.spice_road.block.SpiceVines;
import com.drunkencod.spice_road.item.ProcessedSpiceItems;
import com.drunkencod.spice_road.mix.MixPresetReloadListener;
import com.drunkencod.spice_road.platform.Services;
import com.drunkencod.spice_road.registry.ModBlockEntities;
import com.drunkencod.spice_road.registry.ModBlocks;
import com.drunkencod.spice_road.registry.ModDataComponents;
import com.drunkencod.spice_road.registry.ModLootConditions;
import com.drunkencod.spice_road.registry.ModLootFunctions;
import com.drunkencod.spice_road.registry.ModMapDecorations;
import com.drunkencod.spice_road.registry.ModPotPatterns;
import com.drunkencod.spice_road.registry.ModItems;
import com.drunkencod.spice_road.registry.ModMenus;
import com.drunkencod.spice_road.registry.ModMobEffects;
import com.drunkencod.spice_road.registry.ModRecipeSerializers;
import com.drunkencod.spice_road.registry.ModRecipeTypes;
import com.drunkencod.spice_road.registry.ModSounds;
import com.drunkencod.spice_road.registry.ModVillagers;
import com.drunkencod.spice_road.spice.SpiceProfileReloadListener;
import com.drunkencod.spice_road.villager.trader.SpiceTradeReloadListener;
import com.drunkencod.spice_road.villager.trader.WanderingTradeReloadListener;
import com.drunkencod.spice_road.spice.board.BoardLayoutReloadListener;
import com.drunkencod.spice_road.spice.dimension.SpiceDimensionReloadListener;
import com.drunkencod.spice_road.spice.effect.SeasoningEffectApplier;
import com.drunkencod.spice_road.spice.effect.SeasoningEffectReloadListener;
import com.drunkencod.spice_road.stats.ModStats;
import com.drunkencod.spice_road.tooltip.SpiceProfileTooltips;
import com.drunkencod.spice_road.worldgen.ModFeatures;
import com.drunkencod.spice_road.worldgen.ModPlacementModifiers;
import com.drunkencod.spice_road.worldgen.ModTreeDecorators;

/**
 * Loader-independent mod initialization, called from each loader's entry
 * point.
 */
public class SpiceRoad {

    /**
     * Registers all blocks, items, and other registry entries, plus the
     * datapack reload listeners and tooltips. Called from each loader's mod
     * constructor/initializer.
     */
    public static void init() {
        ModDataComponents.register();
        ModMobEffects.register();
        ModMenus.register();
        ModItems.registerGrinder();
        ModItems.registerSoilAnalyzer();
        ModItems.registerBiostimulant();
        ModItems.registerPsychrometers();
        ModItems.registerSpiceMixes();
        ModItems.registerPotterySherds();
        ModBlocks.register();
        ModBlockEntities.register();
        ModVillagers.register();
        ModSounds.register();
        ModRecipeTypes.register();
        ModRecipeSerializers.register();
        Services.REGISTRY.registerReloadListener(SpiceProfileReloadListener.ID, new SpiceProfileReloadListener());
        Services.REGISTRY.registerReloadListener(MixPresetReloadListener.ID, new MixPresetReloadListener());
        Services.REGISTRY.registerReloadListener(SpiceTradeReloadListener.ID, new SpiceTradeReloadListener());
        Services.REGISTRY.registerReloadListener(WanderingTradeReloadListener.ID,
                new WanderingTradeReloadListener());
        Services.REGISTRY.registerReloadListener(SeasoningEffectReloadListener.ID,
                new SeasoningEffectReloadListener());
        Services.REGISTRY.registerReloadListener(BoardLayoutReloadListener.ID, new BoardLayoutReloadListener());
        Services.REGISTRY.registerReloadListener(SpiceDimensionReloadListener.ID,
                new SpiceDimensionReloadListener());
        SpiceProfileTooltips.register();
        SpicePlants.bootstrap();
        SpiceTrees.bootstrap();
        SpiceVines.bootstrap();
        ProcessedSpiceItems.bootstrap();
        ModFeatures.register();
        ModTreeDecorators.register();
        ModPlacementModifiers.register();
        ModLootConditions.register();
        ModLootFunctions.register();
        ModMapDecorations.register();
        ModPotPatterns.register();
        ModCriteriaTriggers.register();
        FoodEatenAdvancements.register();
        SeasoningEffectApplier.register();
        ModStats.register();
    }

    /**
     * Setup that needs every block/item to already be registered. Called once
     * registries are populated (after {@link #init()} on Fabric, during
     * {@code FMLCommonSetupEvent} on NeoForge).
     */
    public static void commonSetup() {
        SpiceTrees.registerFlammability();
        SpiceVines.registerFlammability();
        ModStats.bootstrap();
    }
}
