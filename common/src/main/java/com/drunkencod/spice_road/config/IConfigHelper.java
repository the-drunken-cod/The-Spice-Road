package com.drunkencod.spice_road.config;

import com.drunkencod.spice_road.client.GuiTheme;
import com.drunkencod.spice_road.compat.CompatRecipeMod;
import com.drunkencod.spice_road.compat.map.MapMod;
import com.drunkencod.spice_road.compat.viewer.ViewerCategory;
import com.drunkencod.spice_road.soil.SoilAnalysis;
import com.drunkencod.spice_road.spice.Tier;

/**
 * Cross-loader config service interface.
 * <p>
 * Add config entries here as interface methods, then implement them in
 * {@code NeoForgeConfigHelper} (using {@code ModConfigSpec}) and
 * {@code FabricConfigHelper} (using Cloth Config / AutoConfig).
 *
 * <p>
 * Config is loaded via
 * {@link com.drunkencod.spice_road.platform.Services#CONFIG}.
 */
public interface IConfigHelper {

    /**
     * The (approximate) edge length of a Spice Region cell, in blocks. See
     * {@code com.drunkencod.spice_road.spice.region.SpiceRegionResolver#resolveCell}.
     *
     * @return The configured cell scale, in blocks.
     */
    double getSpiceRegionCellScale();

    /**
     * Salt mixed into the world seed when resolving Spice Regions, so region
     * layout can differ between worlds sharing the same seed. Defaults to a
     * random value when the config is first created.
     * <p>
     * <b>Affects world generation:</b> changing it reshuffles every Spice
     * Region, including in already generated chunks.
     *
     * @return The configured Spice Region salt.
     */
    long getSpiceRegionSalt();

    /**
     * How strongly Spice Region generation favors common Spices over rarer
     * ones. Defaults differ between singleplayer (integrated) and dedicated
     * servers - see {@code IPlatformHelper#isDedicatedServer()} - since the
     * clustering is meant to encourage travel/trade, which matters more on
     * shared servers. See
     * {@code com.drunkencod.spice_road.spice.region.SpiceRegionResolver#resolveSpice}.
     *
     * @return The configured clustering strength exponent.
     */
    double getSpiceRegionClusteringStrength();

    /**
     * Chance of a Spice Region being a Spiceless Region, containing no Spices
     * at all. See
     * {@code com.drunkencod.spice_road.spice.region.SpiceRegionResolver#isSpiceless}.
     * <p>
     * <b>Affects world generation:</b> changing it turns more regions
     * spiceless or restores some, including in already generated chunks.
     *
     * @return The configured chance, from {@code 0.0} to {@code 1.0}.
     */
    double getSpiceRegionSpicelessChance();

    /**
     * Base pick weight of a Spice of {@code tier} when a Spice Region resolves
     * its Spice, before {@link #getSpiceRegionClusteringStrength()} is applied
     * as an exponent. Higher weights make that tier's Spices more common.
     * <p>
     * <b>Affects world generation:</b> changing it reshuffles which Spice
     * grows where, including in already generated chunks.
     *
     * @param tier The tier of the Spice being weighed.
     * @return The configured weight.
     */
    double getSpiceRegionTierWeight(Tier tier);

    /**
     * Maximum distance, in Spice Region cells, searched for a Region Heart by
     * {@code /locate spice}, {@code /locate spice_climate},
     * {@code /locate spice_tier}, and by Spice Map
     * loot. Measured in cells so changing {@link #getSpiceRegionCellScale()}
     * doesn't change how many hearts are within reach.
     *
     * @return The configured search radius, in cells.
     */
    int getSpiceMapSearchRadiusCells();

    /**
     * Maximum distance, in Spice Region cells, a cartographer searches for a
     * Region Heart when offering a Spice Map. Kept separate from
     * {@link #getSpiceMapSearchRadiusCells()} so trading halls can be balanced
     * on their own.
     *
     * @return The configured villager search radius, in cells.
     */
    int getSpiceMapVillagerSearchRadiusCells();

    /**
     * Whether cartographers offer Spice Map trades. Only affects offers
     * generated from now on.
     *
     * @return Whether Spice Map trades are enabled.
     */
    boolean isSpiceMapTradesEnabled();

    /**
     * Base emerald price of a Spice Map trade, before the per-{@link Tier}
     * multiplier (see {@link #getSpiceMapPriceMultiplier(Tier)}).
     *
     * @return The configured base price, in emeralds.
     */
    int getSpiceMapBasePrice();

    /**
     * Multiplier applied to {@link #getSpiceMapBasePrice()} for Spice Maps of
     * the given {@link Tier}, between {@code 1.0} and {@code 2.0}.
     *
     * @param tier The mapped Spice's {@link Tier}.
     * @return The configured price multiplier for that tier.
     */
    double getSpiceMapPriceMultiplier(Tier tier);

    /**
     * Whether Spice Trader houses are added to the village house pools when a
     * server starts.
     *
     * @return Whether the houses are added.
     */
    boolean isSpiceTraderVillageHousesEnabled();

    /**
     * Multiplier on the emerald value of every loose spice and Mix Preset the
     * Spice Trader deals in, both what it pays and what it charges. Read
     * whenever an offer is generated.
     *
     * @return The configured multiplier.
     */
    double getSpiceTraderPriceMultiplier();

    /**
     * @param tier A {@link Tier}.
     * @return How many loose spices of that Tier the Spice Trader pays one
     *         emerald for, before the price multiplier.
     */
    double getSpiceTraderBuyRate(Tier tier);

    /**
     * @param tier A {@link Tier}.
     * @return How many loose spices of that Tier one emerald buys from the
     *         Spice Trader, before the price multiplier.
     */
    double getSpiceTraderSellRate(Tier tier);

    /**
     * Whether the wandering trader may offer Planting Items and Spice Mixes.
     * Read whenever an offer is generated.
     *
     * @return Whether the offers are enabled.
     */
    boolean isWanderingTraderEnabled();

    /**
     * @return The chance, from {@code 0.0} to {@code 1.0}, that the wandering
     *         trader's Planting Item offer is made when it is drawn.
     */
    double getWanderingTraderPlantingItemChance();

    /**
     * @return The chance, from {@code 0.0} to {@code 1.0}, that the wandering
     *         trader's Spice Mix offer is made when it is drawn.
     */
    double getWanderingTraderMixChance();

    /**
     * @return The multiplier on the Spice Trader's price of a Spice Mix, for
     *         the wandering trader's Spice Mix offer.
     */
    double getWanderingTraderMixPriceMultiplier();

    /**
     * @param tier A {@link Tier}.
     * @return How many emeralds one Planting Item of that Tier costs at the
     *         wandering trader, before rounding to whole emeralds.
     */
    double getWanderingTraderPlantingItemPrice(Tier tier);

    /**
     * How many entries the wandering trader's Planting Item offer adds to its
     * offer pool. Read when trades are registered, so a change needs a
     * restart (Fabric) or a datapack reload (NeoForge).
     *
     * @return The number of entries, {@code 0} or more.
     */
    int getWanderingTraderPlantingItemEntries();

    /**
     * How many entries the wandering trader's Spice Mix offer adds to its
     * offer pool. Read when trades are registered, like
     * {@link #getWanderingTraderPlantingItemEntries()}.
     *
     * @return The number of entries, {@code 0} or more.
     */
    int getWanderingTraderMixEntries();

    /**
     * Whether Spice Maps can generate as chest loot. Read whenever loot is
     * rolled, so toggling it needs no {@code /reload}.
     *
     * @return Whether Spice Map loot is enabled.
     */
    boolean isSpiceMapLootEnabled();

    /**
     * Whether Spice Region support gates player planting of
     * {@code CROP} Spice Plants (see
     * {@code com.drunkencod.spice_road.block.SpiceCropBlock#canSurvive}).
     * When {@code false}, a Spice's seeds can be planted anywhere the ground
     * itself allows (farmland), regardless of Spice Region/Climate. Spices at
     * or below {@link #getSpiceHardyHarvestDifficulty()} are always exempt
     * from this gate.
     *
     * @return Whether the Spice Region planting restriction is active.
     */
    boolean isSpiceRegionPlantingRestricted();

    /**
     * The harvest/cultivation difficulty (see {@code Spice#getHarvestDifficulty()})
     * at or below which a Spice is considered "hardy" and can be planted
     * anywhere the ground allows, bypassing the Spice Region check described
     * at {@link #isSpiceRegionPlantingRestricted()}.
     *
     * @return The configured hardy harvest-difficulty threshold, 1-5.
     */
    int getSpiceHardyHarvestDifficulty();

    /**
     * Whether an Aquatic Spice's plant is stunted while not waterlogged. When
     * {@code false}, it grows the same wet or dry. Read live at tick-time.
     *
     * @return Whether Aquatic Spices need water to grow.
     */
    boolean isAquaticSpiceWaterRequired();

    /**
     * Whether flowing water passes through an Aquatic Spice's plant as if it
     * weren't there, via a mixin on vanilla fluid ticking. When {@code false},
     * that mixin does nothing, flowing water can't enter the plant, and
     * planting it into flowing water waterlogs it with a source instead - an
     * escape hatch for mods that change fluid ticking themselves. A plant
     * still holding flowing water when this is turned off is washed away by
     * its water's next update.
     *
     * @return Whether flowing water passes through Aquatic Spice plants.
     */
    boolean isAquaticSpiceFlowThroughEnabled();

    /**
     * Whether bees treat Spice plants in {@code #minecraft:flowers} as flowers
     * at any growth stage, instead of only once ripe. Read live whenever a bee
     * checks a flower.
     *
     * @return Whether bees may pollinate unripe Spice plants.
     */
    boolean isUnripeSpicePollinationAllowed();

    /**
     * Growth-speed multiplier for Spice Plants, vines and fruiting leaves
     * of the given {@link Tier} (see {@code Spice#getTier()}), applied on top of
     * vanilla's farmland/light-based growth odds - {@code 1.0} takes about as long
     * to fully grow as vanilla wheat, whatever the block's number of growth
     * stages, {@code < 1.0} slows growth down, {@code > 1.0} speeds it up. Read
     * live at tick-time (see {@code SpicePlantBlock#randomTick}).
     *
     * @param tier The Spice's {@link Tier}.
     * @return The configured growth-speed multiplier for that tier.
     */
    double getSpicePlantGrowthSpeedMultiplier(Tier tier);

    /**
     * Fraction ({@code 0.0}-{@code 1.0}) of air-exposed, naturally grown
     * leaves of a fruiting Spice Tree of the given {@link Tier} that are able
     * to bear fruit. Which leaves are fruit-bearing is a deterministic
     * function of world seed and position, so changing this value takes
     * effect live without re-growing trees.
     *
     * @param tier The Spice's {@link Tier}.
     * @return The configured fruiting leaves fraction for that tier.
     */
    double getSpiceTreeFruitingLeavesChance(Tier tier);

    /**
     * Fraction ({@code 0.0}-{@code 1.0}) of a Spice Vine's segments of the
     * given {@link Tier} that are able to ripen. Which segments can ripen is a
     * deterministic function of world seed and position, so changing this
     * value takes effect live without regrowing vines.
     *
     * @param tier The Spice's {@link Tier}.
     * @return The configured ripening segments fraction for that tier.
     */
    double getSpiceVineRipeningSegmentsChance(Tier tier);

    /**
     * Highest Luck level (in either direction) that still changes Spice drops;
     * a harvesting player's Luck is clamped to it. Read live at harvest time.
     *
     * @return The configured Harvest Luck cap, in levels.
     */
    int getHarvestLuckMaxLevel();

    /**
     * Chance of Harvest Luck changing the Spice yield per level of Luck: a
     * harvest has a chance of {@code bonus * |luck|} to yield one extra item
     * per whole level of Luck, or, with Bad Luck, no item at all. {@code 0.0}
     * turns the effect off.
     *
     * @return The configured yield change chance per Luck level.
     */
    double getHarvestLuckYieldBonus();

    /**
     * How much each level of Harvest Luck changes the chance of a mature
     * plant also dropping its seed: the chance is multiplied by
     * {@code 1 + bonus * luck}. {@code 0.0} turns the effect off.
     *
     * @return The configured seed drop chance bonus per Luck level.
     */
    double getHarvestLuckSeedChanceBonus();

    /**
     * Magnitude each axis of an Effective Profile saturates towards, giving
     * diminishing returns when stacking many spices. Stored profiles are never
     * capped.
     *
     * @return The configured flavor soft cap.
     */
    double getFlavorSoftCap();

    /**
     * Magnitude any non-zero axis of an Effective Profile counts as at least,
     * so a tiny share of a spice is still noticeable.
     *
     * @return The configured minimum axis magnitude.
     */
    double getFlavorMinimumAxisValue();

    /**
     * Factor the weaker of the positive and negative flavor contributions on an
     * axis is multiplied by before they are added up for a Spice Mix, so mixes
     * with opposing components are less contradictory. {@code 1} disables it.
     *
     * @return The configured opposing flavor factor.
     */
    double getFlavorMixOpposingFactor();

    /**
     * Most distinct Seasoning Effects a single food can hold; duplicates merge
     * into one effect of a higher level instead.
     *
     * @return The configured maximum number of effects per food.
     */
    int getSeasoningMaxEffects();

    /**
     * Multiplier applied to the duration of every Seasoning Effect when its
     * food is eaten, on top of each effect's own base duration.
     *
     * @return The configured Seasoning Effect duration multiplier.
     */
    double getSeasoningEffectDurationMultiplier();

    /**
     * Salt mixed into the world seed when building Seasoning Boards, so
     * different packs and servers can get different boards from the same seed.
     *
     * @return The configured board salt.
     */
    long getSeasoningBoardSalt();

    /**
     * @return The points one step on the Seasoning Board costs, paid from the
     *         axis its direction is bound to.
     */
    double getSeasoningStepCost();

    /**
     * @param ring The ring of the effect cell, {@code 2} to {@code 4}.
     * @return The points locking in an effect cell of that ring costs, paid
     *         from the axis of its zone.
     */
    double getSeasoningLockInCost(int ring);

    /**
     * @return The most spices of all kinds that count towards one food's
     *         points; a food keeps its true amounts, only the excess is
     *         ignored.
     */
    int getSeasoningMaxSpices();

    /**
     * @return The most spices of one kind that count towards one food's points.
     */
    int getSeasoningMaxSpicesPerKind();

    /**
     * @return The radius in blocks around the player within which the Spice
     *         Grinder also takes spices from blocks in the spice storage tag;
     *         {@code 0} turns it off and uses only the player's inventory.
     */
    int getSeasoningStorageRadius();

    /**
     * @return The most effect cells the server remembers a player locked in,
     *         so they show their content on later runs on the same board; the
     *         oldest is forgotten first. {@code 0} remembers nothing.
     */
    int getSeasoningDiscoveryLimit();

    /**
     * @return Whether the bonus saturation of seasoned food may exceed the
     *         food level, which vanilla caps saturation at.
     */
    boolean getSeasoningBypassSaturationCap();

    /**
     * @return How far above the food level saturation may go while the cap
     *         bypass is enabled.
     */
    double getSeasoningSaturationOvercap();

    /**
     * @return The lower end of the saturation modifier a seasoned food without
     *         effects gets at a full dose of spice; may be negative.
     */
    double getSeasoningSaturationModifierMin();

    /**
     * @return The upper end of the saturation modifier a seasoned food without
     *         effects gets at a full dose of spice; may be negative.
     */
    double getSeasoningSaturationModifierMax();

    /**
     * @return How many spices per food earn the full saturation modifier;
     *         fewer earn a proportional share.
     */
    double getSeasoningSaturationModifierFullDose();

    /**
     * @return Whether food that could be seasoned but isn't loses saturation
     *         when eaten.
     */
    boolean getSeasoningUnseasonedEnabled();

    /**
     * @return The multiplier on the saturation of food that could be seasoned
     *         but isn't, while the unseasoned penalty is enabled.
     */
    double getSeasoningUnseasonedSaturationMultiplier();

    /**
     * @return The bonus saturation a seasoned food made with a single kind of
     *         spice gives.
     */
    double getSeasoningDiversityMinSaturation();

    /**
     * @return The bonus saturation a seasoned food gives at full spice
     *         diversity.
     */
    double getSeasoningDiversityMaxSaturation();

    /**
     * @return How many different kinds of spice per food earn the full
     *         diversity bonus; fewer earn a proportional share.
     */
    int getSeasoningDiversityFullDiversity();

    /**
     * Client-side. The look the mod's GUIs are drawn in.
     *
     * @return The configured theme.
     */
    GuiTheme getGuiTheme();

    /**
     * Client-side. Whether GUIs show the {@code [?]} label that explains them on
     * hover.
     *
     * @return Whether the help labels are shown.
     */
    boolean isShowHelpLabels();

    /**
     * Client-side. Segments of the progress bar shown above the hotbar while
     * using the Soil Analyzer or the Psychrometer.
     *
     * @return The configured number of bar segments.
     */
    int getUseProgressBarLength();

    /**
     * Client-side. How long the Spice Grinder GUI waits after a movement key
     * for a second one, so two keys pressed almost together make a diagonal step.
     *
     * @return The configured input buffer in milliseconds.
     */
    int getGrinderInputBufferMs();

    /**
     * Client-side. Whether the Spice Grinder's movement and lock-in buttons are
     * outlined in the color of their Flavor Axis.
     *
     * @return Whether the button outlines are colored.
     */
    boolean isGrinderPadOutlineColored();

    /**
     * Client-side. Steps left at or below which a Spice Grinder movement button
     * turns yellow.
     *
     * @return The threshold, or {@code 0} if the color is disabled.
     */
    int getGrinderPadYellowSteps();

    /**
     * Client-side. Steps left at or below which a Spice Grinder movement button
     * turns red.
     *
     * @return The threshold, or {@code 0} if the color is disabled.
     */
    int getGrinderPadRedSteps();

    /**
     * Client-side. Whether Flavor Axis tooltips show both pole labels of each
     * axis (e.g. {@code [Spicy / Cooling]}), emphasizing the one matching the
     * value's sign, instead of only the matching one.
     *
     * @return Whether both Flavor Axis labels are shown.
     */
    boolean isTooltipBothAxisLabelsShown();

    /**
     * Client-side. Whether Flavor Axis tooltips draw a progress bar next to
     * each label and put the label in brackets, instead of only the label (and
     * value).
     *
     * @return Whether Flavor Axis progress bars and brackets are shown.
     */
    boolean isTooltipBarsShown();

    /**
     * Client-side. Whether Flavor Axis tooltips show each axis' score,
     * multiplied by 10, after its label (e.g. {@code [Spicy: 5]}).
     *
     * @return Whether Flavor Axis values are shown.
     */
    boolean isTooltipAxisValueShown();

    /**
     * Client-side. Whether tooltip content that normally requires holding
     * Shift is always shown instead.
     *
     * @return Whether Shift-gated tooltips are always shown.
     */
    boolean isTooltipShiftBypassed();

    /**
     * Client-side. Whether Flavor Axis tooltips grow their bars from zero
     * whenever they appear, instead of showing them immediately. The numbers
     * are never animated.
     *
     * @return Whether Flavor Axis tooltips are animated.
     */
    boolean isTooltipAnimated();

    /**
     * Client-side.
     *
     * @return The duration, in milliseconds, of the Flavor Axis tooltip bar
     *         animation.
     */
    int getTooltipAnimationDurationMs();

    /**
     * Whether placing an {@link net.minecraft.world.item.ItemStack} carrying a
     * {@code spice_road:spice_profile} override as a block that isn't a
     * {@code BlockEntity} requires sneaking, so the override isn't silently
     * discarded by an accidental right-click (e.g. a Farmer's Delight-style
     * placeable food). When {@code false}, such stacks place as normal without
     * sneaking, same as vanilla.
     *
     * @return Whether sneaking is required to place a flavored food stack.
     */
    boolean isSneakRequiredToPlaceFlavoredFood();

    /**
     * Whether the datagenned recipes for an optional mod are loaded. Part of
     * the common config, so it's readable before any world exists, but only
     * consulted when datapacks load: toggling it needs a {@code /reload}.
     *
     * @param mod The mod the recipes are for.
     * @return Whether its recipes are enabled.
     */
    boolean isCompatRecipeEnabled(CompatRecipeMod mod);

    /**
     * Client-side. Only consulted when a Recipe Viewer (re)loads.
     *
     * @param category One of the mod's Recipe Viewer categories.
     * @return Whether Recipe Viewers show it.
     */
    boolean isRecipeViewerCategoryEnabled(ViewerCategory category);

    /**
     * @return Ticks between checks of each player's inventory for newly discovered
     *         Spices; {@code 0} turns tracking discovered Spices off.
     */
    int getStatsDiscoveryScanIntervalTicks();

    /**
     * @return Whether players without operator permission may reset their own
     *         discovered Spices and unlocked cells with {@code /spice_road reset}.
     */
    boolean isCommandPlayerResetAllowed();

    /**
     * @return The largest radius, in Spice Region cells, that
     *         {@code /spice_road admin sample_spices} accepts.
     */
    int getCommandSampleMaxRadiusCells();

    /**
     * @return The time, in milliseconds, after which
     *         {@code /spice_road admin sample_spices} stops walking cells and
     *         reports what it has so far.
     */
    int getCommandSampleTimeBudgetMs();

    /**
     * @return Seconds a player holds the Soil Analyzer on a block to take one
     *         Soil Sample.
     */
    double getSoilAnalyzerSampleSeconds();

    /**
     * @return How many Soil Samples complete an analysis.
     */
    int getSoilAnalyzerSamplesRequired();

    /**
     * @return Blocks every new Soil Sample must keep from the earlier ones.
     */
    int getSoilAnalyzerMinSampleDistance();

    /**
     * @return Blocks all Soil Samples of one analysis must stay within of the
     *         first.
     */
    int getSoilAnalyzerMaxSampleSpan();

    /**
     * @return The ordinal of the highest Tier the Soil Analyzer can identify;
     *         Spices above it always read as unknown.
     */
    int getSoilAnalyzerMaxIdentifiableTier();

    /**
     * Part of the common config, so it's readable before any world exists, but
     * only consulted when datapacks load (the recipe) and while the item is
     * used.
     *
     * @return Whether the Soil Analyzer works and its recipe loads.
     */
    boolean isSoilAnalyzerEnabled();

    /**
     * Part of the common config. Read once when item components are set up,
     * so changing it needs a restart.
     *
     * @return Soil Samples one Soil Analyzer survives, or {@code 0} if it is
     *         unbreakable.
     */
    int getSoilAnalyzerDurability();

    /**
     * @return The ordinal of the highest Tier the Biostimulant can spawn;
     *         Spices above it always fail distinctly.
     */
    int getBiostimulantMaxTier();

    /**
     * @param tier The Tier of the Spice resolving at the use site.
     * @return Chance {@code 0.0}-{@code 1.0} that a Biostimulant use succeeds.
     */
    double getBiostimulantSuccessChance(Tier tier);

    /**
     * Part of the common config, so it's readable before any world exists, but
     * only consulted when datapacks load (the recipe) and while the item is
     * used.
     *
     * @return Whether the Biostimulant works and its recipe loads.
     */
    boolean isBiostimulantEnabled();

    /**
     * @return Seconds a player holds a soaked Psychrometer up to take one
     *         reading.
     */
    double getPsychrometerSampleSeconds();

    /**
     * @return Whether the Psychrometer only reads above the world generation
     *         surface and water level.
     */
    boolean isPsychrometerSurfaceRequired();

    /**
     * Part of the common config, so it's readable before any world exists, but
     * only consulted when datapacks load (the recipes) and while the item is
     * used.
     *
     * @return Whether the Psychrometer works and its recipes load.
     */
    boolean isPsychrometerEnabled();

    /**
     * Part of the common config. Read once when item components are set up,
     * so changing it needs a restart.
     *
     * @return Readings one soaking of a Psychrometer lasts, or {@code 0} if it
     *         never dries.
     */
    int getPsychrometerDurability();

    /**
     * Part of the common config, so it's readable before any world exists, but
     * only consulted when datapacks load (the structure set).
     *
     * @return Whether Collapsed Wheelbarrows generate.
     */
    boolean isCollapsedWheelbarrowEnabled();

    /**
     * @return The most spices of all kinds one Spice Mix holds.
     */
    int getSpiceMixCapacity();

    /**
     * @return How many times a freshly crafted Spice Mix can be used before
     *         its jar is empty.
     */
    int getSpiceMixUses();

    /**
     * @return The multiplier on how fast every Drying Rack dries.
     */
    double getDryingRackSpeedMultiplier();

    /**
     * @return The extra multiplier, on top of
     *         {@link #getDryingRackSpeedMultiplier()}, while a Drying Rack is
     *         heated.
     */
    double getDryingRackHeatedSpeedMultiplier();

    /**
     * @return Whether the Drying Rack plays sounds when items are put in or
     *         taken out.
     */
    boolean areDryingRackSoundsEnabled();

    /**
     * Client-side.
     *
     * @return Whether a drying and a finished Drying Rack show particles.
     */
    boolean areDryingRackParticlesEnabled();

    /**
     * Client-side.
     *
     * @return Whether Spice Racks draw the items they hold.
     */
    boolean areSpiceRackItemsRendered();

    /**
     * Client-side.
     *
     * @return How close, in blocks, the camera has to be for a Spice Rack to
     *         draw its items.
     */
    int getSpiceRackItemRenderDistance();

    /**
     * Client-side.
     *
     * @param map     A supported map mod.
     * @param outcome What a finished Soil Analyzer analysis told the player.
     * @return Whether that result leaves an Analysis Waypoint in the map mod.
     */
    boolean isAnalysisWaypointCreated(MapMod map, SoilAnalysis.Outcome outcome);

    /**
     * Client-side.
     *
     * @param map A supported map mod.
     * @return The name pattern of Analysis Waypoints in the map mod, where
     *         {@code %s} stands for the Spice's name, "Unknown" or "None". May be
     *         blank if hand-edited.
     */
    String getAnalysisWaypointNamePattern(MapMod map);

    /**
     * Client-side.
     *
     * @param map A supported map mod.
     * @return Whether a new Analysis Waypoint is shown right away rather than
     *         hidden in the map mod.
     */
    boolean isAnalysisWaypointEnabledOnCreation(MapMod map);

    /**
     * Client-side.
     *
     * @param map A supported map mod.
     * @return Whether Analysis Waypoints are created in it.
     */
    boolean isAnalysisWaypointMapEnabled(MapMod map);
}
