package com.drunkencod.spice_road.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.drunkencod.spice_road.client.GuiTheme;
import com.drunkencod.spice_road.compat.CompatRecipeMod;
import com.drunkencod.spice_road.compat.map.AnalysisWaypoint;
import com.drunkencod.spice_road.compat.map.MapMod;
import com.drunkencod.spice_road.compat.viewer.ViewerCategory;
import com.drunkencod.spice_road.platform.Services;
import com.drunkencod.spice_road.spice.Tier;

/**
 * Every config option the mod has, declared once. Both loaders build their own
 * config representation from this: NeoForge walks it into a
 * {@code ModConfigSpec}, Fabric initializes and clamps its backing fields
 * against it.
 * <p>
 * Adding an option means declaring it here and adding its two strings to
 * {@code lang/en_us.json} - the build fails if either is missing.
 */
public final class ConfigSchema {

    private static final List<ConfigOption<?>> OPTIONS = new ArrayList<>();

    // #region Sections

    /** Spice Region layout and identity. */
    public static final ConfigSection REGION = ConfigSection.root(ConfigFile.SERVER, "region");
    /** Per-tier pick weights of Spices within a Region. */
    public static final ConfigSection REGION_TIER_WEIGHTS = REGION.child("tierWeights");
    /** Finding Spice Regions, and the maps that point at them. */
    public static final ConfigSection SPICE_MAP = ConfigSection.root(ConfigFile.SERVER, "spiceMap");
    /** Cartographer Spice Map offers. */
    public static final ConfigSection SPICE_MAP_TRADES = SPICE_MAP.child("trades");
    /** Per-tier price scaling of Spice Map offers. */
    public static final ConfigSection SPICE_MAP_TRADE_PRICES = SPICE_MAP_TRADES.child("priceMultiplier");
    /** The Spice Trader villager and its houses. */
    public static final ConfigSection SPICE_TRADER = ConfigSection.root(ConfigFile.SERVER, "spiceTrader");
    /** How many loose spices of each Tier the Spice Trader pays one emerald for. */
    public static final ConfigSection SPICE_TRADER_BUY_RATES = SPICE_TRADER.child("buyRate");
    /**
     * How many loose spices of each Tier one emerald buys from the Spice Trader.
     */
    public static final ConfigSection SPICE_TRADER_SELL_RATES = SPICE_TRADER.child("sellRate");
    /** The Spice offers of the vanilla wandering trader. */
    public static final ConfigSection WANDERING_TRADER = ConfigSection.root(ConfigFile.SERVER, "wanderingTrader");
    /** Emerald price of one Planting Item at the wandering trader, per Tier. */
    public static final ConfigSection WANDERING_TRADER_PLANTING_ITEM_PRICES = WANDERING_TRADER
            .child("plantingItemPrice");
    /**
     * How many entries the wandering trader's Spice offers add to its offer
     * pool. Read when trades are registered, so it lives in the common file.
     */
    public static final ConfigSection WANDERING_TRADER_POOL = ConfigSection.root(ConfigFile.COMMON,
            "wanderingTraderPool");
    /** Where and whether players may plant Spices. */
    public static final ConfigSection CULTIVATION = ConfigSection.root(ConfigFile.SERVER, "cultivation");
    /** Per-tier growth pacing of planted Spices. */
    public static final ConfigSection CULTIVATION_GROWTH_SPEED = CULTIVATION.child("growthSpeed");
    /** Harvesting Spice Trees. */
    public static final ConfigSection TREE = ConfigSection.root(ConfigFile.SERVER, "tree");
    /** Per-tier fruiting of Spice Tree leaves. */
    public static final ConfigSection TREE_FRUITING_LEAVES = TREE.child("fruitingLeaves");
    /** Harvesting Spice Vines. */
    public static final ConfigSection VINE = ConfigSection.root(ConfigFile.SERVER, "vine");
    /** Per-tier ripening of Spice Vine segments. */
    public static final ConfigSection VINE_RIPENING_SEGMENTS = VINE.child("ripeningSegments");
    /** How the Luck and Bad Luck of a harvesting player scale Spice drops. */
    public static final ConfigSection HARVEST_LUCK = ConfigSection.root(ConfigFile.SERVER, "harvestLuck");
    /** How stored Spice Profiles turn into the flavor a player actually gets. */
    public static final ConfigSection FLAVOR = ConfigSection.root(ConfigFile.SERVER, "flavor");
    /** What eating seasoned food does. */
    public static final ConfigSection SEASONING = ConfigSection.root(ConfigFile.SERVER, "seasoning");
    /** Lock-in prices on the Seasoning Board, per ring. */
    public static final ConfigSection SEASONING_LOCK_IN_COST = SEASONING.child("lockInCost");
    /** Saturation modifier for seasoned food that ended up without effects. */
    public static final ConfigSection SEASONING_SATURATION_MODIFIER = SEASONING.child("saturationModifier");
    /** Saturation penalty for food that could be seasoned but isn't. */
    public static final ConfigSection SEASONING_UNSEASONED = SEASONING.child("unseasoned");
    /** Bonus saturation for seasoned food in relation to its spice variety. */
    public static final ConfigSection SEASONING_DIVERSITY = SEASONING.child("diversity");
    /** Spice Mixes and their crafting. */
    public static final ConfigSection SPICE_MIX = ConfigSection.root(ConfigFile.SERVER, "spiceMix");
    /** The Drying Rack's speed and sounds. */
    public static final ConfigSection DRYING_RACK = ConfigSection.root(ConfigFile.SERVER, "dryingRack");
    /** Client-side Drying Rack effects. */
    public static final ConfigSection DRYING_RACK_EFFECTS = ConfigSection.root(ConfigFile.CLIENT,
            "dryingRackEffects");
    /** Client-side Spice Rack display. */
    public static final ConfigSection SPICE_RACK = ConfigSection.root(ConfigFile.CLIENT, "spiceRack");
    /** Client-side tooltip display. */
    public static final ConfigSection TOOLTIP = ConfigSection.root(ConfigFile.CLIENT, "tooltip");
    /** Client-side Spice Grinder GUI behavior. */
    public static final ConfigSection GRINDER = ConfigSection.root(ConfigFile.CLIENT, "grinder");
    /** Client-side look shared by all of the mod's GUIs. */
    public static final ConfigSection GUI = ConfigSection.root(ConfigFile.CLIENT, "gui");
    /** Which of the mod's categories Recipe Viewers (JEI, EMI) show. */
    public static final ConfigSection RECIPE_VIEWER = ConfigSection.root(ConfigFile.CLIENT, "recipeViewer");
    /**
     * Which map mods get a waypoint from a finished Soil Analyzer analysis, and
     * what it looks like. Holds one subsection per map mod.
     */
    public static final ConfigSection ANALYSIS_WAYPOINTS = ConfigSection.root(ConfigFile.CLIENT,
            "analysisWaypoints");
    /** Player statistics the mod tracks. */
    public static final ConfigSection STATS = ConfigSection.root(ConfigFile.SERVER, "stats");
    /** The mod's commands. */
    public static final ConfigSection COMMANDS = ConfigSection.root(ConfigFile.SERVER, "commands");
    /** How the Soil Analyzer takes and reports Soil Samples. */
    public static final ConfigSection SOIL_ANALYZER = ConfigSection.root(ConfigFile.SERVER, "soilAnalyzer");
    /**
     * Whether the Soil Analyzer exists and how durable it is. Read when
     * datapacks load and when item components are set up, so it lives in the
     * common file.
     */
    public static final ConfigSection SOIL_ANALYZER_ITEM = ConfigSection.root(ConfigFile.COMMON,
            "soilAnalyzerItem");
    /** How the Biostimulant spawns a satellite patch. */
    public static final ConfigSection BIOSTIMULANT = ConfigSection.root(ConfigFile.SERVER, "biostimulant");
    /** Per-tier placement attempts of the Biostimulant. */
    public static final ConfigSection BIOSTIMULANT_TRIES = BIOSTIMULANT.child("tries");
    /** Per-tier sapling placement attempts of the Biostimulant, for tree Spices. */
    public static final ConfigSection BIOSTIMULANT_TREE_TRIES = BIOSTIMULANT.child("treeTries");
    /**
     * Whether the Biostimulant exists. Read when datapacks load, so it lives
     * in the common file.
     */
    public static final ConfigSection BIOSTIMULANT_ITEM = ConfigSection.root(ConfigFile.COMMON,
            "biostimulantItem");
    /** How the Psychrometer reads the local Climate. */
    public static final ConfigSection PSYCHROMETER = ConfigSection.root(ConfigFile.SERVER, "psychrometer");
    /**
     * Whether the Psychrometer exists and how many readings a soaking lasts.
     * Read when datapacks load and when item components are set up, so it
     * lives in the common file.
     */
    public static final ConfigSection PSYCHROMETER_ITEM = ConfigSection.root(ConfigFile.COMMON,
            "psychrometerItem");
    /**
     * Whether Collapsed Wheelbarrows generate. Read when datapacks load, so it
     * lives in the common file.
     */
    public static final ConfigSection COLLAPSED_WHEELBARROW = ConfigSection.root(ConfigFile.COMMON,
            "collapsedWheelbarrow");
    /** Behavior around other mods' placeable food items. */
    public static final ConfigSection COMPAT = ConfigSection.root(ConfigFile.SERVER, "compat");
    /** Which optional mods get recipes loaded. */
    public static final ConfigSection COMPAT_RECIPES = ConfigSection.root(ConfigFile.COMMON, "compatRecipes");

    // #region Region

    /** Approximate edge length of a Spice Region cell, in blocks. */
    public static final ConfigOption<Double> REGION_CELL_SCALE = add(
            ConfigOption.ofDouble(REGION, "cellScale", 400.0, 64.0, 1_000_000.0));

    /** Salt mixed into the world seed when resolving Spice Regions. */
    public static final ConfigOption<Long> REGION_SALT = add(
            ConfigOption.ofLong(REGION, "salt", () -> 0L, Long.MIN_VALUE, Long.MAX_VALUE)
                    .restart(ConfigOption.Restart.WORLD));

    /** How strongly Region generation favors common Spices over rarer ones. */
    public static final ConfigOption<Double> REGION_CLUSTERING_STRENGTH = add(ConfigOption.ofDouble(REGION,
            "clusteringStrength", () -> Services.PLATFORM.isDedicatedServer() ? 1.5 : 0.9, 0.0, 10.0));

    /** Chance of a Spice Region containing no Spices at all. */
    public static final ConfigOption<Double> REGION_SPICELESS_CHANCE = add(
            ConfigOption.ofDouble(REGION, "spicelessChance", 0.1, 0.0, 1.0).restart(ConfigOption.Restart.WORLD));

    /**
     * Base pick weight per {@link Tier} when a Spice Region resolves its Spice,
     * before the clustering strength is applied.
     */
    public static final Map<Tier, ConfigOption<Double>> REGION_TIER_WEIGHT = perTier(REGION_TIER_WEIGHTS, 2.5, 2.0,
            1.75, 1.5, 0.0, 100.0);

    // #region Spice Map

    /** Search radius, in cells, for {@code /locate} and Spice Map loot. */
    public static final ConfigOption<Integer> SPICE_MAP_SEARCH_RADIUS_CELLS = add(
            ConfigOption.ofInt(SPICE_MAP, "searchRadiusCells", 28, 1, 1000));

    /** Search radius, in cells, for cartographer Spice Map offers. */
    public static final ConfigOption<Integer> SPICE_MAP_VILLAGER_SEARCH_RADIUS_CELLS = add(
            ConfigOption.ofInt(SPICE_MAP, "villagerSearchRadiusCells", 14, 1, 1000));

    /** Whether Spice Maps can generate as chest loot. */
    public static final ConfigOption<Boolean> SPICE_MAP_LOOT_ENABLED = add(
            ConfigOption.ofBoolean(SPICE_MAP, "lootEnabled", true));

    /** Whether cartographers offer Spice Map trades. */
    public static final ConfigOption<Boolean> SPICE_MAP_TRADES_ENABLED = add(
            ConfigOption.ofBoolean(SPICE_MAP_TRADES, "enabled", true));

    /** Base emerald price of a Spice Map trade, before the tier multiplier. */
    public static final ConfigOption<Integer> SPICE_MAP_BASE_PRICE = add(
            ConfigOption.ofInt(SPICE_MAP_TRADES, "basePrice", 16, 1, 128));

    /** Spice Map price multiplier per {@link Tier}. */
    public static final Map<Tier, ConfigOption<Double>> SPICE_MAP_PRICE_MULTIPLIER = perTier(SPICE_MAP_TRADE_PRICES,
            1.0, 1.33, 1.67, 2.0, 1.0, 2.0);

    // #region Spice Trader

    /**
     * Whether Spice Trader houses are added to the vanilla village house pools
     * when a server starts.
     */
    public static final ConfigOption<Boolean> SPICE_TRADER_VILLAGE_HOUSES = add(
            ConfigOption.ofBoolean(SPICE_TRADER, "villageHouses", true).restart(ConfigOption.Restart.WORLD));

    /**
     * Multiplier on the emerald value of every loose spice and Mix Preset the
     * Spice Trader deals in, both what it pays and what it charges.
     */
    public static final ConfigOption<Double> SPICE_TRADER_PRICE_MULTIPLIER = add(
            ConfigOption.ofDouble(SPICE_TRADER, "priceMultiplier", 1.0, 0.05, 20.0));

    /** Loose spices of a {@link Tier} the Spice Trader pays one emerald for. */
    public static final Map<Tier, ConfigOption<Double>> SPICE_TRADER_BUY_RATE = perTier(SPICE_TRADER_BUY_RATES,
            16.0, 10.0, 6.0, 3.0, 0.05, 64.0);

    /** Loose spices of a {@link Tier} one emerald buys from the Spice Trader. */
    public static final Map<Tier, ConfigOption<Double>> SPICE_TRADER_SELL_RATE = perTier(SPICE_TRADER_SELL_RATES,
            4.0, 2.0, 1.0, 0.5, 0.05, 64.0);

    // #region Wandering Trader

    /** Whether the wandering trader may offer Planting Items and Spice Mixes. */
    public static final ConfigOption<Boolean> WANDERING_TRADER_ENABLED = add(
            ConfigOption.ofBoolean(WANDERING_TRADER, "enabled", true));

    /**
     * Chance that the Planting Item offer is made when vanilla draws it among
     * the wandering trader's offers.
     */
    public static final ConfigOption<Double> WANDERING_TRADER_PLANTING_ITEM_CHANCE = add(
            ConfigOption.ofDouble(WANDERING_TRADER, "plantingItemChance", 1.0, 0.0, 1.0));

    /**
     * Chance that the Spice Mix offer is made when vanilla draws it among the
     * wandering trader's offers.
     */
    public static final ConfigOption<Double> WANDERING_TRADER_MIX_CHANCE = add(
            ConfigOption.ofDouble(WANDERING_TRADER, "mixChance", 1.0, 0.0, 1.0));

    /**
     * Multiplier on the Spice Trader's price of a Spice Mix, for the wandering
     * trader's Spice Mix offer.
     */
    public static final ConfigOption<Double> WANDERING_TRADER_MIX_PRICE_MULTIPLIER = add(
            ConfigOption.ofDouble(WANDERING_TRADER, "mixPriceMultiplier", 1.0, 0.05, 20.0));

    /**
     * Emeralds one Planting Item of a {@link Tier} costs at the wandering trader.
     */
    public static final Map<Tier, ConfigOption<Double>> WANDERING_TRADER_PLANTING_ITEM_PRICE = perTier(
            WANDERING_TRADER_PLANTING_ITEM_PRICES, 3.0, 5.0, 10.0, 20.0, 1.0, 64.0);

    /**
     * How many entries the wandering trader's Planting Item offer adds to its
     * offer pool; more entries make it more likely to be drawn. {@code 0}
     * adds none.
     */
    public static final ConfigOption<Integer> WANDERING_TRADER_PLANTING_ITEM_ENTRIES = add(
            ConfigOption.ofInt(WANDERING_TRADER_POOL, "plantingItemEntries", 1, 0, 64)
                    .restart(ConfigOption.Restart.GAME));

    /**
     * How many entries the wandering trader's Spice Mix offer adds to its
     * offer pool; more entries make it more likely to be drawn. {@code 0} adds
     * none.
     */
    public static final ConfigOption<Integer> WANDERING_TRADER_MIX_ENTRIES = add(
            ConfigOption.ofInt(WANDERING_TRADER_POOL, "mixEntries", 3, 0, 64).restart(ConfigOption.Restart.GAME));

    // #region Cultivation

    /** Whether planting a Spice requires a Region that supports it. */
    public static final ConfigOption<Boolean> CULTIVATION_REGION_PLANTING_RESTRICTED = add(
            ConfigOption.ofBoolean(CULTIVATION, "regionPlantingRestricted", true));

    /** Harvest difficulty at or below which a Spice may be planted anywhere. */
    public static final ConfigOption<Integer> CULTIVATION_HARDY_HARVEST_DIFFICULTY = add(
            ConfigOption.ofInt(CULTIVATION, "hardyHarvestDifficulty", 3, 1, 5));

    /** Whether Aquatic Spices only grow while waterlogged. */
    public static final ConfigOption<Boolean> CULTIVATION_AQUATIC_REQUIRES_WATER = add(
            ConfigOption.ofBoolean(CULTIVATION, "aquaticRequiresWater", true));

    /**
     * Whether flowing water passes through Aquatic Spice plants instead of being
     * blocked by them.
     */
    public static final ConfigOption<Boolean> CULTIVATION_AQUATIC_FLOW_THROUGH = add(
            ConfigOption.ofBoolean(CULTIVATION, "aquaticFlowThrough", true));

    /** Whether bees may pollinate Spice plants that aren't ripe yet. */
    public static final ConfigOption<Boolean> CULTIVATION_BEES_POLLINATE_UNRIPE = add(
            ConfigOption.ofBoolean(CULTIVATION, "beesPollinateUnripe", false));

    /** Growth-speed multiplier of planted Spices per {@link Tier}. */
    public static final Map<Tier, ConfigOption<Double>> CULTIVATION_GROWTH_SPEED_MULTIPLIER = perTier(
            CULTIVATION_GROWTH_SPEED, 1.25, 1.05, 0.9, 0.75, 0.01, 100.0);

    // #region Harvesting

    /**
     * Fraction of a fruiting Spice Tree's leaves that bear fruit, per {@link Tier}.
     */
    public static final Map<Tier, ConfigOption<Double>> TREE_FRUITING_LEAVES_CHANCE = perTier(TREE_FRUITING_LEAVES,
            0.325, 0.275, 0.225, 0.175, 0.0, 1.0);

    /** Fraction of a Spice Vine's segments that can ripen, per {@link Tier}. */
    public static final Map<Tier, ConfigOption<Double>> VINE_RIPENING_SEGMENTS_CHANCE = perTier(
            VINE_RIPENING_SEGMENTS, 0.35, 0.3, 0.25, 0.2, 0.0, 1.0);

    // #region Harvest Luck

    /** Luck level beyond which more (or less) Luck stops changing Spice drops. */
    public static final ConfigOption<Integer> HARVEST_LUCK_MAX_LEVEL = add(
            ConfigOption.ofInt(HARVEST_LUCK, "maxLevel", 3, 0, 10));

    /** Chance of extra (or, with Bad Luck, no) Spice per level of Luck. */
    public static final ConfigOption<Double> HARVEST_LUCK_YIELD_BONUS = add(
            ConfigOption.ofDouble(HARVEST_LUCK, "yieldBonus", 0.15, 0.0, 1.0));

    // #region Flavor

    /** Magnitude each flavor axis saturates towards when read. */
    public static final ConfigOption<Double> FLAVOR_SOFT_CAP = add(
            ConfigOption.ofDouble(FLAVOR, "softCap", 15.0, 0.1, 1000.0));

    /** Magnitude any non-zero flavor axis counts as at least. */
    public static final ConfigOption<Double> FLAVOR_MINIMUM_AXIS_VALUE = add(
            ConfigOption.ofDouble(FLAVOR, "minimumAxisValue", 0.05, 0.0, 1.0));

    /**
     * Factor the weaker of two opposing flavors on an axis is multiplied by in a
     * Spice Mix.
     */
    public static final ConfigOption<Double> FLAVOR_MIX_OPPOSING_FACTOR = add(
            ConfigOption.ofDouble(FLAVOR, "mixOpposingFactor", 0.5, 0.0, 1.0));

    // #region Seasoning

    /** Most distinct Seasoning Effects one food can hold. */
    public static final ConfigOption<Integer> SEASONING_MAX_EFFECTS = add(
            ConfigOption.ofInt(SEASONING, "maxEffects", 6, 1, 16));

    /** Multiplier on the duration of every Seasoning Effect. */
    public static final ConfigOption<Double> SEASONING_EFFECT_DURATION_MULTIPLIER = add(
            ConfigOption.ofDouble(SEASONING, "effectDurationMultiplier", 1.0, 0.0, 100.0));

    /** Salt mixed into the world seed when building Seasoning Boards. */
    public static final ConfigOption<Long> SEASONING_BOARD_SALT = add(
            ConfigOption.ofLong(SEASONING, "boardSalt", () -> 0L, Long.MIN_VALUE, Long.MAX_VALUE)
                    .restart(ConfigOption.Restart.WORLD));

    /** Points a step on the Seasoning Board costs. */
    public static final ConfigOption<Double> SEASONING_STEP_COST = add(
            ConfigOption.ofDouble(SEASONING, "stepCost", 0.5, 0.01, 100.0));

    /** Points locking in an effect cell of ring 2 costs. */
    public static final ConfigOption<Double> SEASONING_LOCK_IN_COST_RING_2 = add(
            ConfigOption.ofDouble(SEASONING_LOCK_IN_COST, "ring2", 1.0, 0.0, 100.0));

    /** Points locking in an effect cell of ring 3 costs. */
    public static final ConfigOption<Double> SEASONING_LOCK_IN_COST_RING_3 = add(
            ConfigOption.ofDouble(SEASONING_LOCK_IN_COST, "ring3", 1.5, 0.0, 100.0));

    /** Points locking in an effect cell of ring 4 costs. */
    public static final ConfigOption<Double> SEASONING_LOCK_IN_COST_RING_4 = add(
            ConfigOption.ofDouble(SEASONING_LOCK_IN_COST, "ring4", 2.0, 0.0, 100.0));

    /** Most spices of all kinds that count towards one food's points. */
    public static final ConfigOption<Integer> SEASONING_MAX_SPICES = add(
            ConfigOption.ofInt(SEASONING, "maxSpices", 24, 1, 1000));

    /** Most spices of one kind that count towards one food's points. */
    public static final ConfigOption<Integer> SEASONING_MAX_SPICES_PER_KIND = add(
            ConfigOption.ofInt(SEASONING, "maxSpicesPerKind", 4, 1, 64));

    /**
     * Radius, in blocks, around the player within which the Spice Grinder takes
     * spices from spice storage.
     */
    public static final ConfigOption<Integer> SEASONING_STORAGE_RADIUS = add(
            ConfigOption.ofInt(SEASONING, "storageRadius", 12, 0, 32));

    /** Most locked-in effect cells remembered per player. */
    public static final ConfigOption<Integer> SEASONING_DISCOVERY_LIMIT = add(
            ConfigOption.ofInt(SEASONING, "discoveryLimit", 512, 0, 100_000));

    /** Whether bonus saturation of seasoned food may exceed the food level. */
    public static final ConfigOption<Boolean> SEASONING_BYPASS_SATURATION_CAP = add(
            ConfigOption.ofBoolean(SEASONING, "bypassSaturationCap", true));

    /** How far bonus saturation may exceed the food level. */
    public static final ConfigOption<Double> SEASONING_SATURATION_OVERCAP = add(
            ConfigOption.ofDouble(SEASONING, "saturationOvercap", 10.0, 0.0, 100.0));

    /** Lower end of the saturation modifier of a seasoned food without effects. */
    public static final ConfigOption<Double> SEASONING_SATURATION_MODIFIER_MIN = add(
            ConfigOption.ofDouble(SEASONING_SATURATION_MODIFIER, "minSaturation", 1.0, -20.0, 20.0));

    /** Upper end of the saturation modifier of a seasoned food without effects. */
    public static final ConfigOption<Double> SEASONING_SATURATION_MODIFIER_MAX = add(
            ConfigOption.ofDouble(SEASONING_SATURATION_MODIFIER, "maxSaturation", 5.0, -20.0, 20.0));

    /** Spices per food that earn the full saturation modifier. */
    public static final ConfigOption<Double> SEASONING_SATURATION_MODIFIER_FULL_DOSE = add(
            ConfigOption.ofDouble(SEASONING_SATURATION_MODIFIER, "fullDose", 10.0, 0.1, 1000.0));

    /** Whether food that could be seasoned but isn't loses saturation. */
    public static final ConfigOption<Boolean> SEASONING_UNSEASONED_ENABLED = add(
            ConfigOption.ofBoolean(SEASONING_UNSEASONED, "enabled", false));

    /** Multiplier on the saturation of food that could be seasoned but isn't. */
    public static final ConfigOption<Double> SEASONING_UNSEASONED_SATURATION_MULTIPLIER = add(
            ConfigOption.ofDouble(SEASONING_UNSEASONED, "saturationMultiplier", 0.5, 0.0, 1.0));

    /** Bonus saturation of a seasoned food made with a single kind of spice. */
    public static final ConfigOption<Double> SEASONING_DIVERSITY_MIN_SATURATION = add(
            ConfigOption.ofDouble(SEASONING_DIVERSITY, "minSaturation", 0.0, 0.0, 20.0));

    /** Bonus saturation of a seasoned food at full spice diversity. */
    public static final ConfigOption<Double> SEASONING_DIVERSITY_MAX_SATURATION = add(
            ConfigOption.ofDouble(SEASONING_DIVERSITY, "maxSaturation", 4.0, 0.0, 20.0));

    /** Kinds of spice per food that earn the full diversity bonus. */
    public static final ConfigOption<Integer> SEASONING_DIVERSITY_FULL_DIVERSITY = add(
            ConfigOption.ofInt(SEASONING_DIVERSITY, "fullDiversity", 10, 1, 100));

    // #region Spice Mix

    /** Most spices of all kinds one Spice Mix holds. */
    public static final ConfigOption<Integer> SPICE_MIX_CAPACITY = add(
            ConfigOption.ofInt(SPICE_MIX, "capacity", 8, 1, 64));

    /**
     * How many times a freshly crafted Spice Mix can be used before its jar is
     * empty.
     */
    public static final ConfigOption<Integer> SPICE_MIX_USES = add(
            ConfigOption.ofInt(SPICE_MIX, "uses", 4, 1, 64));

    // #region Drying Rack

    /** Multiplier on how fast every Drying Rack dries. */
    public static final ConfigOption<Double> DRYING_RACK_SPEED_MULTIPLIER = add(
            ConfigOption.ofDouble(DRYING_RACK, "speedMultiplier", 1.0, 0.01, 100.0));

    /**
     * Extra speed multiplier, on top of {@link #DRYING_RACK_SPEED_MULTIPLIER},
     * while a Drying Rack is heated.
     */
    public static final ConfigOption<Double> DRYING_RACK_HEATED_SPEED_MULTIPLIER = add(
            ConfigOption.ofDouble(DRYING_RACK, "heatedSpeedMultiplier", 1.33, 0.01, 100.0));

    /** Whether the Drying Rack plays sounds when items are put in or taken out. */
    public static final ConfigOption<Boolean> DRYING_RACK_SOUNDS = add(
            ConfigOption.ofBoolean(DRYING_RACK, "sounds", true));

    /** Whether a drying and a finished Drying Rack show particles. */
    public static final ConfigOption<Boolean> DRYING_RACK_PARTICLES = add(
            ConfigOption.ofBoolean(DRYING_RACK_EFFECTS, "particles", true));

    // #region Spice Rack

    /** Whether Spice Racks draw the items they hold. */
    public static final ConfigOption<Boolean> SPICE_RACK_RENDER_ITEMS = add(
            ConfigOption.ofBoolean(SPICE_RACK, "renderItems", true));

    /**
     * How close, in blocks, the camera has to be for a Spice Rack to draw its
     * items.
     */
    public static final ConfigOption<Integer> SPICE_RACK_ITEM_RENDER_DISTANCE = add(
            ConfigOption.ofInt(SPICE_RACK, "itemRenderDistance", 24, 1, 128));

    // #region GUI

    /** The look of the mod's GUIs: their background, slots and text color. */
    public static final ConfigOption<GuiTheme> GUI_THEME = add(ConfigOption.ofEnum(GUI, "theme", GuiTheme.LIGHT));

    /** Whether GUIs show the {@code [?]} label that explains them on hover. */
    public static final ConfigOption<Boolean> SHOW_HELP_LABELS = add(
            ConfigOption.ofBoolean(GUI, "showHelpLabels", true));

    /**
     * Segments of the progress bar shown while using the Soil Analyzer or the
     * Psychrometer.
     */
    public static final ConfigOption<Integer> USE_PROGRESS_BAR_LENGTH = add(
            ConfigOption.ofInt(GUI, "useProgressBarLength", 8, 2, 40));

    // #region Tooltip

    /** Whether Flavor Axis tooltips show both pole labels of each axis. */
    public static final ConfigOption<Boolean> TOOLTIP_SHOW_BOTH_AXIS_LABELS = add(
            ConfigOption.ofBoolean(TOOLTIP, "showBothAxisLabels", false));

    /** Whether Flavor Axis tooltips draw progress bars and label brackets. */
    public static final ConfigOption<Boolean> TOOLTIP_SHOW_BARS = add(
            ConfigOption.ofBoolean(TOOLTIP, "showBars", true));

    /** Whether Flavor Axis tooltips show each axis' score. */
    public static final ConfigOption<Boolean> TOOLTIP_SHOW_AXIS_VALUES = add(
            ConfigOption.ofBoolean(TOOLTIP, "showAxisValues", false));

    /** Whether Shift-gated tooltip content is always shown. */
    public static final ConfigOption<Boolean> TOOLTIP_ALWAYS_SHOW_SHIFT_CONTENT = add(
            ConfigOption.ofBoolean(TOOLTIP, "alwaysShowShiftContent", false));

    /** Whether the bars of Flavor Axis tooltips grow from zero when shown. */
    public static final ConfigOption<Boolean> TOOLTIP_ANIMATE_AXES = add(
            ConfigOption.ofBoolean(TOOLTIP, "animateAxes", true));

    /**
     * Whether the Spice Grinder's movement buttons are outlined in their axis'
     * color.
     */
    public static final ConfigOption<Boolean> GRINDER_COLORED_PAD_OUTLINES = add(
            ConfigOption.ofBoolean(GRINDER, "coloredPadOutlines", true));

    /**
     * Milliseconds the Spice Grinder GUI waits for a second movement key to make a
     * diagonal step.
     */
    public static final ConfigOption<Integer> GRINDER_INPUT_BUFFER_MS = add(
            ConfigOption.ofInt(GRINDER, "inputBufferMs", 100, 0, 500));

    /**
     * Steps left at or below which a Spice Grinder movement button turns yellow;
     * {@code 0} disables the color.
     */
    public static final ConfigOption<Integer> GRINDER_PAD_YELLOW_STEPS = add(
            ConfigOption.ofInt(GRINDER, "padYellowSteps", 3, 0, 20));

    /**
     * Steps left at or below which a Spice Grinder movement button turns red;
     * {@code 0} disables the color.
     */
    public static final ConfigOption<Integer> GRINDER_PAD_RED_STEPS = add(
            ConfigOption.ofInt(GRINDER, "padRedSteps", 1, 0, 20));

    /** Duration, in milliseconds, of the Flavor Axis tooltip bar animation. */
    public static final ConfigOption<Integer> TOOLTIP_ANIMATION_DURATION_MS = add(
            ConfigOption.ofInt(TOOLTIP, "animationDurationMs", 600, 50, 5000));

    // #region Stats

    /**
     * Ticks between checks of each player's inventory for newly discovered Spices.
     */
    public static final ConfigOption<Integer> STATS_DISCOVERY_SCAN_INTERVAL_TICKS = add(
            ConfigOption.ofInt(STATS, "discoveryScanIntervalTicks", 100, 0, 1200));

    // #region Commands

    /** Whether players without operator permission may reset their own progress. */
    public static final ConfigOption<Boolean> COMMANDS_ALLOW_PLAYER_RESET = add(
            ConfigOption.ofBoolean(COMMANDS, "allowPlayerReset", true));

    /**
     * Largest radius, in cells, {@code /spice_road admin sample_spices} accepts.
     */
    public static final ConfigOption<Integer> COMMANDS_SAMPLE_MAX_RADIUS_CELLS = add(
            ConfigOption.ofInt(COMMANDS, "sampleMaxRadiusCells", 60, 1, 1000));

    /**
     * Time, in milliseconds, after which {@code sample_spices} stops and reports
     * what it has.
     */
    public static final ConfigOption<Integer> COMMANDS_SAMPLE_TIME_BUDGET_MS = add(
            ConfigOption.ofInt(COMMANDS, "sampleTimeBudgetMs", 5000, 100, 30_000));

    // #region Soil Analyzer

    /** Seconds a player holds the Soil Analyzer on a block to take one sample. */
    public static final ConfigOption<Double> SOIL_ANALYZER_SAMPLE_SECONDS = add(
            ConfigOption.ofDouble(SOIL_ANALYZER, "sampleSeconds", 5.0, 0.5, 120.0));

    /** How many Soil Samples complete an analysis. */
    public static final ConfigOption<Integer> SOIL_ANALYZER_SAMPLES_REQUIRED = add(
            ConfigOption.ofInt(SOIL_ANALYZER, "samplesRequired", 3, 1, 8));

    /** Blocks every new Soil Sample must keep from the earlier ones. */
    public static final ConfigOption<Integer> SOIL_ANALYZER_MIN_SAMPLE_DISTANCE = add(
            ConfigOption.ofInt(SOIL_ANALYZER, "minSampleDistance", 4, 0, 256));

    /** Blocks all Soil Samples of one analysis must stay within of the first. */
    public static final ConfigOption<Integer> SOIL_ANALYZER_MAX_SAMPLE_SPAN = add(
            ConfigOption.ofInt(SOIL_ANALYZER, "maxSampleSpan", 64, 1, 1024));

    /**
     * Index of the highest {@link Tier} the Soil Analyzer can identify, in
     * ordinal order (0 common, 1 uncommon, 2 rare, 3 epic).
     */
    public static final ConfigOption<Integer> SOIL_ANALYZER_MAX_IDENTIFIABLE_TIER = add(
            ConfigOption.ofInt(SOIL_ANALYZER, "maxIdentifiableTier", Tier.EPIC.ordinal(), 0, Tier.EPIC.ordinal()));

    /** Whether the Soil Analyzer works and its recipe loads. */
    public static final ConfigOption<Boolean> SOIL_ANALYZER_ENABLED = add(
            ConfigOption.ofBoolean(SOIL_ANALYZER_ITEM, "enabled", true));

    /** Soil Samples one Soil Analyzer survives; {@code 0} makes it unbreakable. */
    public static final ConfigOption<Integer> SOIL_ANALYZER_DURABILITY = add(
            ConfigOption.ofInt(SOIL_ANALYZER_ITEM, "durability", 65, 0, 4096)
                    .restart(ConfigOption.Restart.GAME));

    // #region Biostimulant

    /**
     * Index of the highest {@link Tier} the Biostimulant can spawn, in ordinal
     * order (0 common, 1 uncommon, 2 rare, 3 epic).
     */
    public static final ConfigOption<Integer> BIOSTIMULANT_MAX_TIER = add(
            ConfigOption.ofInt(BIOSTIMULANT, "maxTier", Tier.EPIC.ordinal(), 0, Tier.EPIC.ordinal()));

    /**
     * How many plants a Biostimulant use tries to place, per Spice Tier. Each
     * try picks a random spot, so fewer can end up placed. Tree Spices use
     * {@link #BIOSTIMULANT_TREE_TRIES_BY_TIER} instead, and vines always place
     * exactly one.
     */
    public static final Map<Tier, ConfigOption<Integer>> BIOSTIMULANT_TRIES_BY_TIER = perTierInt(
            BIOSTIMULANT_TRIES, 12, 8, 4, 2, 1, 64);

    /**
     * How many saplings a Biostimulant use tries to place for a tree Spice, per
     * Spice Tier. Each try looks for a spot that fits a sapling, so fewer can
     * end up placed.
     */
    public static final Map<Tier, ConfigOption<Integer>> BIOSTIMULANT_TREE_TRIES_BY_TIER = perTierInt(
            BIOSTIMULANT_TREE_TRIES, 4, 3, 2, 1, 1, 64);

    /** Whether the Biostimulant works and its recipe loads. */
    public static final ConfigOption<Boolean> BIOSTIMULANT_ENABLED = add(
            ConfigOption.ofBoolean(BIOSTIMULANT_ITEM, "enabled", true));

    // #region Psychrometer

    /** Seconds a player holds a soaked Psychrometer up to take one reading. */
    public static final ConfigOption<Double> PSYCHROMETER_SAMPLE_SECONDS = add(
            ConfigOption.ofDouble(PSYCHROMETER, "sampleSeconds", 8.0, 0.5, 360.0));

    /**
     * Whether the Psychrometer only reads above the world generation surface and
     * water level, or with only air above the player up to it, so caves and the
     * inside of mountains can't be measured.
     */
    public static final ConfigOption<Boolean> PSYCHROMETER_REQUIRE_SURFACE = add(
            ConfigOption.ofBoolean(PSYCHROMETER, "requireSurface", true));

    /** Whether the Psychrometer works and its recipes load. */
    public static final ConfigOption<Boolean> PSYCHROMETER_ENABLED = add(
            ConfigOption.ofBoolean(PSYCHROMETER_ITEM, "enabled", true));

    /**
     * Readings one soaking of a Psychrometer lasts; {@code 0} makes it stay
     * soaked forever.
     */
    public static final ConfigOption<Integer> PSYCHROMETER_DURABILITY = add(
            ConfigOption.ofInt(PSYCHROMETER_ITEM, "durability", 4, 0, 4096)
                    .restart(ConfigOption.Restart.GAME));

    // #region Collapsed Wheelbarrow

    /** Whether Collapsed Wheelbarrows generate in newly generated chunks. */
    public static final ConfigOption<Boolean> COLLAPSED_WHEELBARROW_ENABLED = add(
            ConfigOption.ofBoolean(COLLAPSED_WHEELBARROW, "enabled", true));

    // #region Compat

    /**
     * Whether placing a Spice Profile override as a non-block-entity block requires
     * sneaking.
     */
    public static final ConfigOption<Boolean> COMPAT_SNEAK_TO_PLACE_FLAVORED_FOOD = add(
            ConfigOption.ofBoolean(COMPAT, "sneakToPlaceFlavoredFood", true));

    // #region Compat Recipes

    /**
     * Whether the recipes datagenned for each {@link CompatRecipeMod} are loaded,
     * keyed by its mod ID. Read whenever datapacks load.
     */
    public static final Map<CompatRecipeMod, ConfigOption<Boolean>> COMPAT_RECIPES_ENABLED = compatRecipeToggles();

    // #region Recipe Viewer

    /**
     * Whether Recipe Viewers show each {@link ViewerCategory}, keyed by its
     * config key. Read whenever a viewer (re)loads.
     */
    public static final Map<ViewerCategory, ConfigOption<Boolean>> RECIPE_VIEWER_CATEGORIES = recipeViewerToggles();

    // #region Analysis Waypoints

    /**
     * The options of one {@link MapMod}'s Analysis Waypoints. All but the toggle
     * live in a section of their own named after the map mod's config key; the
     * toggle sits one level up, next to the sections.
     *
     * @param section           The map mod's section.
     * @param enabled           Whether waypoints are created in the map mod at
     *                          all. Keyed by the map mod's config key followed by
     *                          {@code Enabled}.
     * @param createDiscovered  Whether an analysis that names its Spice leaves a
     *                          waypoint.
     * @param createUnknown     Whether an analysis that finds a Spice the player
     *                          can't identify leaves a waypoint.
     * @param createNone        Whether an analysis that finds no Spice leaves a
     *                          waypoint.
     * @param namePattern       The name of a waypoint, where {@code %s} stands for
     *                          the Spice's name, "Unknown" or "None".
     * @param enabledOnCreation Whether a new waypoint is shown right away rather
     *                          than hidden.
     */
    public record AnalysisWaypointOptions(ConfigSection section, ConfigOption<Boolean> enabled,
            ConfigOption<Boolean> createDiscovered, ConfigOption<Boolean> createUnknown,
            ConfigOption<Boolean> createNone, ConfigOption<String> namePattern,
            ConfigOption<Boolean> enabledOnCreation) {
    }

    /** The Analysis Waypoint options of each {@link MapMod}. */
    public static final Map<MapMod, AnalysisWaypointOptions> ANALYSIS_WAYPOINT_OPTIONS = analysisWaypointOptions();

    private ConfigSchema() {
    }

    // #region Lookup

    /**
     * @param file The config file to list.
     * @return That file's options, in the order they should appear in it.
     */
    public static List<ConfigOption<?>> options(ConfigFile file) {
        return OPTIONS.stream().filter(option -> option.getSection().getFile() == file).toList();
    }

    /** @return Every option of every file, in declaration order. */
    public static List<ConfigOption<?>> options() {
        return Collections.unmodifiableList(OPTIONS);
    }

    /**
     * @param file The config file to list.
     * @return Every section of that file, including nested ones, in the order
     *         they are first used.
     */
    public static Set<ConfigSection> sections(ConfigFile file) {
        Set<ConfigSection> found = new LinkedHashSet<>();
        for (ConfigOption<?> option : options(file))
            addWithAncestors(found, option.getSection());
        return found;
    }

    /**
     * @param file       The config file the path belongs to.
     * @param dottedPath A dotted option path, e.g. {@code "cooking.varianceMin"}.
     * @return The matching option, or {@code null} if the file has none.
     */
    public static ConfigOption<?> option(ConfigFile file, String dottedPath) {
        return options(file).stream()
                .filter(option -> option.getDottedPath().equals(dottedPath))
                .findFirst()
                .orElse(null);
    }

    /**
     * @param file       The config file the path belongs to.
     * @param dottedPath A dotted section path, e.g. {@code "spiceMap.trades"}.
     * @return The matching section, or {@code null} if the file has none.
     */
    public static ConfigSection section(ConfigFile file, String dottedPath) {
        return sections(file).stream()
                .filter(section -> section.getDottedPath().equals(dottedPath))
                .findFirst()
                .orElse(null);
    }

    private static void addWithAncestors(Set<ConfigSection> found, ConfigSection section) {
        if (section.getParent() != null)
            addWithAncestors(found, section.getParent());
        found.add(section);
    }

    private static <T extends Comparable<T>> ConfigOption<T> add(ConfigOption<T> option) {
        OPTIONS.add(option);
        return option;
    }

    /**
     * Declares one enabled-by-default toggle per {@link CompatRecipeMod}, keyed by
     * its mod ID.
     *
     * @return The declared options, by mod.
     */
    private static Map<CompatRecipeMod, ConfigOption<Boolean>> compatRecipeToggles() {
        Map<CompatRecipeMod, ConfigOption<Boolean>> byMod = new EnumMap<>(CompatRecipeMod.class);
        for (CompatRecipeMod mod : CompatRecipeMod.values())
            byMod.put(mod, add(ConfigOption.ofBoolean(COMPAT_RECIPES, mod.getModId(), true)));
        return Collections.unmodifiableMap(byMod);
    }

    /**
     * Declares a section of Analysis Waypoint options per {@link MapMod}, keyed by
     * its config key.
     *
     * @return The declared options, by map mod.
     */
    private static Map<MapMod, AnalysisWaypointOptions> analysisWaypointOptions() {
        Map<MapMod, AnalysisWaypointOptions> byMap = new EnumMap<>(MapMod.class);
        for (MapMod map : MapMod.values()) {
            ConfigSection section = ANALYSIS_WAYPOINTS.child(map.getConfigKey());
            byMap.put(map, new AnalysisWaypointOptions(section,
                    add(ConfigOption.ofBoolean(ANALYSIS_WAYPOINTS, map.getConfigKey() + "Enabled", true)),
                    add(ConfigOption.ofBoolean(section, "createDiscovered", true)),
                    add(ConfigOption.ofBoolean(section, "createUnknown", true)),
                    add(ConfigOption.ofBoolean(section, "createNone", false)),
                    add(ConfigOption.ofString(section, "namePattern", AnalysisWaypoint.DEFAULT_NAME_PATTERN)),
                    add(ConfigOption.ofBoolean(section, "enabledOnCreation", true))));
        }
        return Collections.unmodifiableMap(byMap);
    }

    private static Map<ViewerCategory, ConfigOption<Boolean>> recipeViewerToggles() {
        Map<ViewerCategory, ConfigOption<Boolean>> byCategory = new EnumMap<>(ViewerCategory.class);
        for (ViewerCategory category : ViewerCategory.values())
            byCategory.put(category, add(ConfigOption.ofBoolean(RECIPE_VIEWER, category.getConfigKey(), true)));
        return Collections.unmodifiableMap(byCategory);
    }

    /**
     * Declares one option per {@link Tier} in the given section, keyed by the
     * tier's lowercase name.
     *
     * @param section  The section holding the four options.
     * @param common   The COMMON tier's default.
     * @param uncommon The UNCOMMON tier's default.
     * @param rare     The RARE tier's default.
     * @param epic     The EPIC tier's default.
     * @param min      The lowest accepted value, inclusive.
     * @param max      The highest accepted value, inclusive.
     * @return The declared options, by tier.
     */
    private static Map<Tier, ConfigOption<Double>> perTier(ConfigSection section, double common, double uncommon,
            double rare, double epic, double min, double max) {
        Map<Tier, ConfigOption<Double>> byTier = new EnumMap<>(Tier.class);
        double[] defaults = { common, uncommon, rare, epic };
        for (Tier tier : Tier.values())
            byTier.put(tier,
                    add(ConfigOption.ofDouble(section, tier.getSerializedName(), defaults[tier.ordinal()], min, max)));
        return Collections.unmodifiableMap(byTier);
    }

    /**
     * Integer counterpart of {@link #perTier}.
     *
     * @param section  The section holding the four options.
     * @param common   The COMMON tier's default.
     * @param uncommon The UNCOMMON tier's default.
     * @param rare     The RARE tier's default.
     * @param epic     The EPIC tier's default.
     * @param min      The lowest accepted value, inclusive.
     * @param max      The highest accepted value, inclusive.
     * @return The declared options, by tier.
     */
    private static Map<Tier, ConfigOption<Integer>> perTierInt(ConfigSection section, int common, int uncommon,
            int rare, int epic, int min, int max) {
        Map<Tier, ConfigOption<Integer>> byTier = new EnumMap<>(Tier.class);
        int[] defaults = { common, uncommon, rare, epic };
        for (Tier tier : Tier.values())
            byTier.put(tier,
                    add(ConfigOption.ofInt(section, tier.getSerializedName(), defaults[tier.ordinal()], min, max)));
        return Collections.unmodifiableMap(byTier);
    }
}
