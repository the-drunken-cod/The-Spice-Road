package com.drunkencod.spice_road.config;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.client.GuiTheme;
import com.drunkencod.spice_road.compat.CompatRecipeMod;
import com.drunkencod.spice_road.compat.map.MapMod;
import com.drunkencod.spice_road.compat.viewer.ViewerCategory;
import com.drunkencod.spice_road.soil.SoilAnalysis;
import com.drunkencod.spice_road.spice.Tier;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.autoconfig.serializer.ConfigSerializer;
import me.shedaniel.autoconfig.serializer.PartitioningSerializer;

/**
 * Fabric implementation of {@link IConfigHelper}, backed by Cloth Config's
 * AutoConfig with one file per {@link ConfigFile}.
 * <p>
 * The config classes are storage only: every default comes from
 * {@link ConfigSchema}, and {@code validatePostLoad} clamps each field to the
 * schema's range, since AutoConfig enforces no bounds of its own. Comments are
 * written by {@link CommentedJsonConfigSerializer}.
 */
public class FabricConfigHelper implements IConfigHelper {

    // #region Registration

    /**
     * Registers the config with AutoConfig. Must be called during mod
     * initialization, before any config value is read.
     * <p>
     * The two files are registered as one partitioned config so that ModMenu -
     * which allows a mod only a single screen - can reach both of them, as one
     * category each. Each partition still gets its own file, under
     * {@code config/spice_road/}.
     */
    public void register() {
        ConfigSerializer.Factory<ConfigData> partitions = (definition,
                configClass) -> new CommentedJsonConfigSerializer<>(
                        definition, configClass, fileOf(configClass));
        AutoConfig.register(SpiceRoadConfigData.class, PartitioningSerializer.wrap(partitions));
    }

    /**
     * @param configClass One of the partition classes.
     * @return The schema file whose options back it.
     */
    private static ConfigFile fileOf(Class<?> configClass) {
        if (configClass == ClientConfigData.class) {
            return ConfigFile.CLIENT;
        }
        return configClass == CommonConfigData.class ? ConfigFile.COMMON : ConfigFile.SERVER;
    }

    /**
     * @return The config screen factory ModMenu opens, covering both partitions.
     */
    public static Class<SpiceRoadConfigData> getConfigClass() {
        return SpiceRoadConfigData.class;
    }

    private static ServerConfigData server() {
        return AutoConfig.getConfigHolder(SpiceRoadConfigData.class).getConfig().server;
    }

    private static ClientConfigData client() {
        return AutoConfig.getConfigHolder(SpiceRoadConfigData.class).getConfig().client;
    }

    private static CommonConfigData common() {
        return AutoConfig.getConfigHolder(SpiceRoadConfigData.class).getConfig().common;
    }

    /**
     * Resolves a SERVER-file option, preferring a value received via
     * {@link ConfigSync} - see {@link ConfigSyncOverride} - over the local
     * config file.
     *
     * @param <T>    The option's value type.
     * @param option The option being read.
     * @param local  The value currently in the local config file.
     * @return The synced value if one is active, else {@code local}.
     */
    private static <T extends Comparable<T>> T value(ConfigOption<T> option, T local) {
        T synced = ConfigSyncOverride.get(option);
        return synced != null ? synced : local;
    }

    // #region IConfigHelper implementation

    @Override
    public double getSpiceRegionCellScale() {
        return value(ConfigSchema.REGION_CELL_SCALE, server().region.cellScale);
    }

    @Override
    public long getSpiceRegionSalt() {
        return value(ConfigSchema.REGION_SALT, server().region.salt);
    }

    @Override
    public double getSpiceRegionClusteringStrength() {
        return value(ConfigSchema.REGION_CLUSTERING_STRENGTH, server().region.clusteringStrength);
    }

    @Override
    public double getSpiceRegionSpicelessChance() {
        return value(ConfigSchema.REGION_SPICELESS_CHANCE, server().region.spicelessChance);
    }

    @Override
    public double getSpiceRegionTierWeight(Tier tier) {
        return value(ConfigSchema.REGION_TIER_WEIGHT.get(tier), server().region.tierWeights.of(tier));
    }

    @Override
    public int getSpiceMapSearchRadiusCells() {
        return value(ConfigSchema.SPICE_MAP_SEARCH_RADIUS_CELLS, server().spiceMap.searchRadiusCells);
    }

    @Override
    public int getSpiceMapVillagerSearchRadiusCells() {
        return value(ConfigSchema.SPICE_MAP_VILLAGER_SEARCH_RADIUS_CELLS, server().spiceMap.villagerSearchRadiusCells);
    }

    @Override
    public boolean isSpiceMapTradesEnabled() {
        return value(ConfigSchema.SPICE_MAP_TRADES_ENABLED, server().spiceMap.trades.enabled);
    }

    @Override
    public int getSpiceMapBasePrice() {
        return value(ConfigSchema.SPICE_MAP_BASE_PRICE, server().spiceMap.trades.basePrice);
    }

    @Override
    public double getSpiceMapPriceMultiplier(Tier tier) {
        return value(ConfigSchema.SPICE_MAP_PRICE_MULTIPLIER.get(tier),
                server().spiceMap.trades.priceMultiplier.of(tier));
    }

    @Override
    public boolean isSpiceTraderVillageHousesEnabled() {
        return value(ConfigSchema.SPICE_TRADER_VILLAGE_HOUSES, server().spiceTrader.villageHouses);
    }

    @Override
    public double getSpiceTraderPriceMultiplier() {
        return value(ConfigSchema.SPICE_TRADER_PRICE_MULTIPLIER, server().spiceTrader.priceMultiplier);
    }

    @Override
    public double getSpiceTraderBuyRate(Tier tier) {
        return value(ConfigSchema.SPICE_TRADER_BUY_RATE.get(tier), server().spiceTrader.buyRate.of(tier));
    }

    @Override
    public double getSpiceTraderSellRate(Tier tier) {
        return value(ConfigSchema.SPICE_TRADER_SELL_RATE.get(tier), server().spiceTrader.sellRate.of(tier));
    }

    @Override
    public boolean isWanderingTraderEnabled() {
        return value(ConfigSchema.WANDERING_TRADER_ENABLED, server().wanderingTrader.enabled);
    }

    @Override
    public double getWanderingTraderPlantingItemChance() {
        return value(ConfigSchema.WANDERING_TRADER_PLANTING_ITEM_CHANCE, server().wanderingTrader.plantingItemChance);
    }

    @Override
    public double getWanderingTraderMixChance() {
        return value(ConfigSchema.WANDERING_TRADER_MIX_CHANCE, server().wanderingTrader.mixChance);
    }

    @Override
    public double getWanderingTraderMixPriceMultiplier() {
        return value(ConfigSchema.WANDERING_TRADER_MIX_PRICE_MULTIPLIER,
                server().wanderingTrader.mixPriceMultiplier);
    }

    @Override
    public double getWanderingTraderPlantingItemPrice(Tier tier) {
        return value(ConfigSchema.WANDERING_TRADER_PLANTING_ITEM_PRICE.get(tier),
                server().wanderingTrader.plantingItemPrice.of(tier));
    }

    @Override
    public int getWanderingTraderPlantingItemEntries() {
        return common().wanderingTraderPool.plantingItemEntries;
    }

    @Override
    public int getWanderingTraderMixEntries() {
        return common().wanderingTraderPool.mixEntries;
    }

    @Override
    public boolean isSpiceMapLootEnabled() {
        return value(ConfigSchema.SPICE_MAP_LOOT_ENABLED, server().spiceMap.lootEnabled);
    }

    @Override
    public boolean isSpiceRegionPlantingRestricted() {
        return value(ConfigSchema.CULTIVATION_REGION_PLANTING_RESTRICTED,
                server().cultivation.regionPlantingRestricted);
    }

    @Override
    public int getSpiceHardyHarvestDifficulty() {
        return value(ConfigSchema.CULTIVATION_HARDY_HARVEST_DIFFICULTY, server().cultivation.hardyHarvestDifficulty);
    }

    @Override
    public boolean isAquaticSpiceWaterRequired() {
        return value(ConfigSchema.CULTIVATION_AQUATIC_REQUIRES_WATER, server().cultivation.aquaticRequiresWater);
    }

    @Override
    public boolean isAquaticSpiceFlowThroughEnabled() {
        return value(ConfigSchema.CULTIVATION_AQUATIC_FLOW_THROUGH, server().cultivation.aquaticFlowThrough);
    }

    @Override
    public boolean isUnripeSpicePollinationAllowed() {
        return value(ConfigSchema.CULTIVATION_BEES_POLLINATE_UNRIPE, server().cultivation.beesPollinateUnripe);
    }

    @Override
    public double getSpicePlantGrowthSpeedMultiplier(Tier tier) {
        return value(ConfigSchema.CULTIVATION_GROWTH_SPEED_MULTIPLIER.get(tier),
                server().cultivation.growthSpeed.of(tier));
    }

    @Override
    public double getSpiceTreeFruitingLeavesChance(Tier tier) {
        return value(ConfigSchema.TREE_FRUITING_LEAVES_CHANCE.get(tier), server().tree.fruitingLeaves.of(tier));
    }

    @Override
    public double getSpiceVineRipeningSegmentsChance(Tier tier) {
        return value(ConfigSchema.VINE_RIPENING_SEGMENTS_CHANCE.get(tier), server().vine.ripeningSegments.of(tier));
    }

    @Override
    public int getHarvestLuckMaxLevel() {
        return value(ConfigSchema.HARVEST_LUCK_MAX_LEVEL, server().harvestLuck.maxLevel);
    }

    @Override
    public double getHarvestLuckYieldBonus() {
        return value(ConfigSchema.HARVEST_LUCK_YIELD_BONUS, server().harvestLuck.yieldBonus);
    }

    @Override
    public double getFlavorSoftCap() {
        return value(ConfigSchema.FLAVOR_SOFT_CAP, server().flavor.softCap);
    }

    @Override
    public double getFlavorMinimumAxisValue() {
        return value(ConfigSchema.FLAVOR_MINIMUM_AXIS_VALUE, server().flavor.minimumAxisValue);
    }

    @Override
    public double getFlavorMixOpposingFactor() {
        return value(ConfigSchema.FLAVOR_MIX_OPPOSING_FACTOR, server().flavor.mixOpposingFactor);
    }

    @Override
    public int getSeasoningMaxEffects() {
        return value(ConfigSchema.SEASONING_MAX_EFFECTS, server().seasoning.maxEffects);
    }

    @Override
    public double getSeasoningEffectDurationMultiplier() {
        return value(ConfigSchema.SEASONING_EFFECT_DURATION_MULTIPLIER, server().seasoning.effectDurationMultiplier);
    }

    @Override
    public long getSeasoningBoardSalt() {
        return value(ConfigSchema.SEASONING_BOARD_SALT, server().seasoning.boardSalt);
    }

    @Override
    public double getSeasoningStepCost() {
        return value(ConfigSchema.SEASONING_STEP_COST, server().seasoning.stepCost);
    }

    @Override
    public double getSeasoningLockInCost(int ring) {
        ServerConfigData.Seasoning.LockInCost cost = server().seasoning.lockInCost;
        return switch (ring) {
            case 2 -> value(ConfigSchema.SEASONING_LOCK_IN_COST_RING_2, cost.ring2);
            case 3 -> value(ConfigSchema.SEASONING_LOCK_IN_COST_RING_3, cost.ring3);
            default -> value(ConfigSchema.SEASONING_LOCK_IN_COST_RING_4, cost.ring4);
        };
    }

    @Override
    public int getSeasoningMaxSpices() {
        return value(ConfigSchema.SEASONING_MAX_SPICES, server().seasoning.maxSpices);
    }

    @Override
    public int getSeasoningMaxSpicesPerKind() {
        return value(ConfigSchema.SEASONING_MAX_SPICES_PER_KIND, server().seasoning.maxSpicesPerKind);
    }

    @Override
    public int getSeasoningStorageRadius() {
        return value(ConfigSchema.SEASONING_STORAGE_RADIUS, server().seasoning.storageRadius);
    }

    @Override
    public int getSeasoningDiscoveryLimit() {
        return value(ConfigSchema.SEASONING_DISCOVERY_LIMIT, server().seasoning.discoveryLimit);
    }

    @Override
    public boolean getSeasoningBypassSaturationCap() {
        return value(ConfigSchema.SEASONING_BYPASS_SATURATION_CAP, server().seasoning.bypassSaturationCap);
    }

    @Override
    public double getSeasoningSaturationOvercap() {
        return value(ConfigSchema.SEASONING_SATURATION_OVERCAP, server().seasoning.saturationOvercap);
    }

    @Override
    public double getSeasoningSaturationModifierMin() {
        return value(ConfigSchema.SEASONING_SATURATION_MODIFIER_MIN,
                server().seasoning.saturationModifier.minSaturation);
    }

    @Override
    public double getSeasoningSaturationModifierMax() {
        return value(ConfigSchema.SEASONING_SATURATION_MODIFIER_MAX,
                server().seasoning.saturationModifier.maxSaturation);
    }

    @Override
    public double getSeasoningSaturationModifierFullDose() {
        return value(ConfigSchema.SEASONING_SATURATION_MODIFIER_FULL_DOSE,
                server().seasoning.saturationModifier.fullDose);
    }

    @Override
    public boolean getSeasoningUnseasonedEnabled() {
        return value(ConfigSchema.SEASONING_UNSEASONED_ENABLED, server().seasoning.unseasoned.enabled);
    }

    @Override
    public double getSeasoningUnseasonedSaturationMultiplier() {
        return value(ConfigSchema.SEASONING_UNSEASONED_SATURATION_MULTIPLIER,
                server().seasoning.unseasoned.saturationMultiplier);
    }

    @Override
    public double getSeasoningDiversityMinSaturation() {
        return value(ConfigSchema.SEASONING_DIVERSITY_MIN_SATURATION, server().seasoning.diversity.minSaturation);
    }

    @Override
    public double getSeasoningDiversityMaxSaturation() {
        return value(ConfigSchema.SEASONING_DIVERSITY_MAX_SATURATION, server().seasoning.diversity.maxSaturation);
    }

    @Override
    public int getSeasoningDiversityFullDiversity() {
        return value(ConfigSchema.SEASONING_DIVERSITY_FULL_DIVERSITY, server().seasoning.diversity.fullDiversity);
    }

    @Override
    public GuiTheme getGuiTheme() {
        return client().gui.theme;
    }

    @Override
    public boolean isShowHelpLabels() {
        return client().gui.showHelpLabels;
    }

    @Override
    public int getUseProgressBarLength() {
        return client().gui.useProgressBarLength;
    }

    @Override
    public int getGrinderInputBufferMs() {
        return client().grinder.inputBufferMs;
    }

    @Override
    public boolean isGrinderPadOutlineColored() {
        return client().grinder.coloredPadOutlines;
    }

    @Override
    public int getGrinderPadYellowSteps() {
        return client().grinder.padYellowSteps;
    }

    @Override
    public int getGrinderPadRedSteps() {
        return client().grinder.padRedSteps;
    }

    @Override
    public boolean isTooltipBothAxisLabelsShown() {
        return client().tooltip.showBothAxisLabels;
    }

    @Override
    public boolean isTooltipBarsShown() {
        return client().tooltip.showBars;
    }

    @Override
    public boolean isTooltipAxisValueShown() {
        return client().tooltip.showAxisValues;
    }

    @Override
    public boolean isTooltipShiftBypassed() {
        return client().tooltip.alwaysShowShiftContent;
    }

    @Override
    public boolean isTooltipAnimated() {
        return client().tooltip.animateAxes;
    }

    @Override
    public int getTooltipAnimationDurationMs() {
        return client().tooltip.animationDurationMs;
    }

    @Override
    public boolean isSneakRequiredToPlaceFlavoredFood() {
        return value(ConfigSchema.COMPAT_SNEAK_TO_PLACE_FLAVORED_FOOD, server().compat.sneakToPlaceFlavoredFood);
    }

    @Override
    public boolean isCompatRecipeEnabled(CompatRecipeMod mod) {
        CommonConfigData.CompatRecipes recipes = common().compatRecipes;
        return switch (mod) {
            case BOTANY_POTS -> recipes.botanypots;
            case IMMERSIVE_ENGINEERING -> recipes.immersiveengineering;
        };
    }

    @Override
    public boolean isRecipeViewerCategoryEnabled(ViewerCategory category) {
        ClientConfigData.RecipeViewer viewer = client().recipeViewer;
        return switch (category) {
            case SPICE_PROFILE -> viewer.spiceProfile;
            case SPICE_ORIGIN -> viewer.spiceOrigin;
            case SPICE_DESCRIPTION -> viewer.spiceDescription;
            case DRYING -> viewer.drying;
        };
    }

    @Override
    public int getStatsDiscoveryScanIntervalTicks() {
        return value(ConfigSchema.STATS_DISCOVERY_SCAN_INTERVAL_TICKS, server().stats.discoveryScanIntervalTicks);
    }

    @Override
    public boolean isCommandPlayerResetAllowed() {
        return value(ConfigSchema.COMMANDS_ALLOW_PLAYER_RESET, server().commands.allowPlayerReset);
    }

    @Override
    public int getCommandSampleMaxRadiusCells() {
        return value(ConfigSchema.COMMANDS_SAMPLE_MAX_RADIUS_CELLS, server().commands.sampleMaxRadiusCells);
    }

    @Override
    public int getCommandSampleTimeBudgetMs() {
        return value(ConfigSchema.COMMANDS_SAMPLE_TIME_BUDGET_MS, server().commands.sampleTimeBudgetMs);
    }

    @Override
    public double getSoilAnalyzerSampleSeconds() {
        return value(ConfigSchema.SOIL_ANALYZER_SAMPLE_SECONDS, server().soilAnalyzer.sampleSeconds);
    }

    @Override
    public int getSoilAnalyzerSamplesRequired() {
        return value(ConfigSchema.SOIL_ANALYZER_SAMPLES_REQUIRED, server().soilAnalyzer.samplesRequired);
    }

    @Override
    public int getSoilAnalyzerMinSampleDistance() {
        return value(ConfigSchema.SOIL_ANALYZER_MIN_SAMPLE_DISTANCE, server().soilAnalyzer.minSampleDistance);
    }

    @Override
    public int getSoilAnalyzerMaxSampleSpan() {
        return value(ConfigSchema.SOIL_ANALYZER_MAX_SAMPLE_SPAN, server().soilAnalyzer.maxSampleSpan);
    }

    @Override
    public int getSoilAnalyzerMaxIdentifiableTier() {
        return value(ConfigSchema.SOIL_ANALYZER_MAX_IDENTIFIABLE_TIER, server().soilAnalyzer.maxIdentifiableTier);
    }

    @Override
    public boolean isSoilAnalyzerEnabled() {
        return common().soilAnalyzerItem.enabled;
    }

    @Override
    public int getSoilAnalyzerDurability() {
        return common().soilAnalyzerItem.durability;
    }

    @Override
    public int getBiostimulantMaxTier() {
        return value(ConfigSchema.BIOSTIMULANT_MAX_TIER, server().biostimulant.maxTier);
    }

    @Override
    public int getBiostimulantTries(Tier tier) {
        return value(ConfigSchema.BIOSTIMULANT_TRIES_BY_TIER.get(tier),
                server().biostimulant.tries.of(tier));
    }

    @Override
    public int getBiostimulantTreeTries(Tier tier) {
        return value(ConfigSchema.BIOSTIMULANT_TREE_TRIES_BY_TIER.get(tier),
                server().biostimulant.treeTries.of(tier));
    }

    @Override
    public boolean isBiostimulantEnabled() {
        return common().biostimulantItem.enabled;
    }

    @Override
    public double getPsychrometerSampleSeconds() {
        return value(ConfigSchema.PSYCHROMETER_SAMPLE_SECONDS, server().psychrometer.sampleSeconds);
    }

    @Override
    public boolean isPsychrometerSurfaceRequired() {
        return value(ConfigSchema.PSYCHROMETER_REQUIRE_SURFACE, server().psychrometer.requireSurface);
    }

    @Override
    public boolean isPsychrometerEnabled() {
        return common().psychrometerItem.enabled;
    }

    @Override
    public int getPsychrometerDurability() {
        return common().psychrometerItem.durability;
    }

    @Override
    public boolean isCollapsedWheelbarrowEnabled() {
        return common().collapsedWheelbarrow.enabled;
    }

    @Override
    public int getSpiceMixCapacity() {
        return value(ConfigSchema.SPICE_MIX_CAPACITY, server().spiceMix.capacity);
    }

    @Override
    public int getSpiceMixUses() {
        return value(ConfigSchema.SPICE_MIX_USES, server().spiceMix.uses);
    }

    @Override
    public double getDryingRackSpeedMultiplier() {
        return value(ConfigSchema.DRYING_RACK_SPEED_MULTIPLIER, server().dryingRack.speedMultiplier);
    }

    @Override
    public double getDryingRackHeatedSpeedMultiplier() {
        return value(ConfigSchema.DRYING_RACK_HEATED_SPEED_MULTIPLIER, server().dryingRack.heatedSpeedMultiplier);
    }

    @Override
    public boolean areDryingRackSoundsEnabled() {
        return value(ConfigSchema.DRYING_RACK_SOUNDS, server().dryingRack.sounds);
    }

    @Override
    public boolean areDryingRackParticlesEnabled() {
        return client().dryingRackEffects.particles;
    }

    @Override
    public boolean areSpiceRackItemsRendered() {
        return client().spiceRack.renderItems;
    }

    @Override
    public int getSpiceRackItemRenderDistance() {
        return client().spiceRack.itemRenderDistance;
    }

    @Override
    public boolean isAnalysisWaypointCreated(MapMod map, SoilAnalysis.Outcome outcome) {
        ClientConfigData.MapWaypoints waypoints = client().analysisWaypoints.of(map);
        return switch (outcome) {
            case NAMED -> waypoints.createDiscovered;
            case UNKNOWN -> waypoints.createUnknown;
            case NONE -> waypoints.createNone;
        };
    }

    @Override
    public String getAnalysisWaypointNamePattern(MapMod map) {
        return client().analysisWaypoints.of(map).namePattern;
    }

    @Override
    public boolean isAnalysisWaypointEnabledOnCreation(MapMod map) {
        return client().analysisWaypoints.of(map).enabledOnCreation;
    }

    @Override
    public boolean isAnalysisWaypointMapEnabled(MapMod map) {
        return client().analysisWaypoints.isEnabled(map);
    }

    // #region Clamping

    /**
     * Moves every field of a loaded config back inside the range its schema
     * entry declares. AutoConfig has no notion of bounds, so without this a
     * hand-edited file could feed nonsense (a negative flavor soft cap, say)
     * straight into gameplay code.
     *
     * @param root The freshly loaded config object.
     * @param file The schema file describing it.
     */
    private static void clampToSchema(Object root, ConfigFile file) {
        for (ConfigOption<?> entry : ConfigSchema.options(file)) {
            try {
                clampOne(root, entry);
            } catch (ReflectiveOperationException | RuntimeException e) {
                Constants.LOG.error("Could not range-check config option {}", entry.getDottedPath(), e);
            }
        }
    }

    private static <T extends Comparable<T>> void clampOne(Object root,
            ConfigOption<T> entry) throws ReflectiveOperationException {
        boolean bounded = entry.getMin() != null && entry.getMax() != null;
        if (!bounded && !entry.getType().isEnum()) {
            return;
        }
        Object owner = ownerFor(root, entry);
        Field field = fieldOf(owner, entry.getKey());
        T current = entry.getType().cast(field.get(owner));
        // An enum constant that no longer exists is read back as null.
        T clamped = entry.clamp(current);
        if (!clamped.equals(current)) {
            Constants.LOG.warn("Config option {} was {}, clamped to {}", entry.getDottedPath(), current, clamped);
            field.set(owner, clamped);
        }
    }

    /**
     * @param root  The config object an option's section path is relative to.
     * @param entry The option to resolve the owning section object for.
     * @return The nested section object that directly declares {@code entry}'s
     *         field.
     */
    private static Object ownerFor(Object root, ConfigOption<?> entry) throws ReflectiveOperationException {
        Object owner = root;
        for (String name : entry.getSection().getPath()) {
            owner = fieldOf(owner, name).get(owner);
        }
        return owner;
    }

    private static Field fieldOf(Object owner, String name) throws NoSuchFieldException {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    // #region Sync

    /**
     * @return Every SERVER-file option's current local value, keyed by its
     *         dotted path, for {@link ConfigSync} to send on join.
     */
    static Map<String, Object> currentServerValues() {
        Map<String, Object> values = new HashMap<>();
        for (ConfigOption<?> option : ConfigSchema.options(ConfigFile.SERVER)) {
            try {
                Object owner = ownerFor(server(), option);
                values.put(option.getDottedPath(), fieldOf(owner, option.getKey()).get(owner));
            } catch (ReflectiveOperationException e) {
                Constants.LOG.error("Could not read config option {} for sync", option.getDottedPath(), e);
            }
        }
        return values;
    }

    // #region Config data classes

    /**
     * The whole config, as the single unit ModMenu opens. Each partition below
     * is written to its own file; see {@link #register()}.
     */
    @Config(name = Constants.MOD_ID)
    public static class SpiceRoadConfigData extends PartitioningSerializer.GlobalData {
        @ConfigEntry.Category("server")
        @ConfigEntry.Gui.TransitiveObject
        public ServerConfigData server = new ServerConfigData();
        @ConfigEntry.Category("common")
        @ConfigEntry.Gui.TransitiveObject
        public CommonConfigData common = new CommonConfigData();
        @ConfigEntry.Category("client")
        @ConfigEntry.Gui.TransitiveObject
        public ClientConfigData client = new ClientConfigData();
    }

    /** Gameplay values, mirroring {@code spice_road-server.toml} on NeoForge. */
    @Config(name = "server")
    public static class ServerConfigData implements ConfigData {

        @ConfigEntry.Gui.CollapsibleObject
        public Region region = new Region();
        @ConfigEntry.Gui.CollapsibleObject
        public SpiceMap spiceMap = new SpiceMap();
        @ConfigEntry.Gui.CollapsibleObject
        public SpiceTrader spiceTrader = new SpiceTrader();
        @ConfigEntry.Gui.CollapsibleObject
        public WanderingTrader wanderingTrader = new WanderingTrader();
        @ConfigEntry.Gui.CollapsibleObject
        public Cultivation cultivation = new Cultivation();
        @ConfigEntry.Gui.CollapsibleObject
        public Tree tree = new Tree();
        @ConfigEntry.Gui.CollapsibleObject
        public Vine vine = new Vine();
        @ConfigEntry.Gui.CollapsibleObject
        public HarvestLuck harvestLuck = new HarvestLuck();
        @ConfigEntry.Gui.CollapsibleObject
        public Flavor flavor = new Flavor();
        @ConfigEntry.Gui.CollapsibleObject
        public Seasoning seasoning = new Seasoning();
        @ConfigEntry.Gui.CollapsibleObject
        public SpiceMix spiceMix = new SpiceMix();
        @ConfigEntry.Gui.CollapsibleObject
        public DryingRack dryingRack = new DryingRack();
        @ConfigEntry.Gui.CollapsibleObject
        public Stats stats = new Stats();
        @ConfigEntry.Gui.CollapsibleObject
        public Commands commands = new Commands();
        @ConfigEntry.Gui.CollapsibleObject
        public SoilAnalyzer soilAnalyzer = new SoilAnalyzer();
        @ConfigEntry.Gui.CollapsibleObject
        public Biostimulant biostimulant = new Biostimulant();
        @ConfigEntry.Gui.CollapsibleObject
        public Psychrometer psychrometer = new Psychrometer();
        @ConfigEntry.Gui.CollapsibleObject
        public Compat compat = new Compat();

        @Override
        public void validatePostLoad() {
            clampToSchema(this, ConfigFile.SERVER);
        }

        /** Spice Region layout and identity. */
        public static class Region {
            @ConfigEntry.Gui.Tooltip
            public double cellScale = ConfigSchema.REGION_CELL_SCALE.getDefault();
            @ConfigEntry.Gui.Tooltip
            @ConfigEntry.Gui.RequiresRestart
            public long salt = ConfigSchema.REGION_SALT.getDefault();
            @ConfigEntry.Gui.Tooltip
            public double clusteringStrength = ConfigSchema.REGION_CLUSTERING_STRENGTH.getDefault();
            @ConfigEntry.Gui.Tooltip
            public double spicelessChance = ConfigSchema.REGION_SPICELESS_CHANCE.getDefault();
            @ConfigEntry.Gui.CollapsibleObject
            public PerTier tierWeights = PerTier.of(ConfigSchema.REGION_TIER_WEIGHT);
        }

        /** Finding Spice Regions, and the maps that point to them. */
        public static class SpiceMap {
            @ConfigEntry.Gui.Tooltip
            public int searchRadiusCells = ConfigSchema.SPICE_MAP_SEARCH_RADIUS_CELLS.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int villagerSearchRadiusCells = ConfigSchema.SPICE_MAP_VILLAGER_SEARCH_RADIUS_CELLS.getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean lootEnabled = ConfigSchema.SPICE_MAP_LOOT_ENABLED.getDefault();
            @ConfigEntry.Gui.CollapsibleObject
            public Trades trades = new Trades();
        }

        /** Cartographer Spice Map offers. */
        public static class Trades {
            @ConfigEntry.Gui.Tooltip
            public boolean enabled = ConfigSchema.SPICE_MAP_TRADES_ENABLED.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int basePrice = ConfigSchema.SPICE_MAP_BASE_PRICE.getDefault();
            @ConfigEntry.Gui.CollapsibleObject
            public PerTier priceMultiplier = PerTier.of(ConfigSchema.SPICE_MAP_PRICE_MULTIPLIER);
        }

        /** The Spice Trader villager and its houses. */
        public static class SpiceTrader {
            @ConfigEntry.Gui.Tooltip
            @ConfigEntry.Gui.RequiresRestart
            public boolean villageHouses = ConfigSchema.SPICE_TRADER_VILLAGE_HOUSES.getDefault();
            @ConfigEntry.Gui.Tooltip
            public double priceMultiplier = ConfigSchema.SPICE_TRADER_PRICE_MULTIPLIER.getDefault();
            @ConfigEntry.Gui.CollapsibleObject
            public PerTier buyRate = PerTier.of(ConfigSchema.SPICE_TRADER_BUY_RATE);
            @ConfigEntry.Gui.CollapsibleObject
            public PerTier sellRate = PerTier.of(ConfigSchema.SPICE_TRADER_SELL_RATE);
        }

        /** The Spice offers of the vanilla wandering trader. */
        public static class WanderingTrader {
            @ConfigEntry.Gui.Tooltip
            public boolean enabled = ConfigSchema.WANDERING_TRADER_ENABLED.getDefault();
            @ConfigEntry.Gui.Tooltip
            public double plantingItemChance = ConfigSchema.WANDERING_TRADER_PLANTING_ITEM_CHANCE.getDefault();
            @ConfigEntry.Gui.Tooltip
            public double mixChance = ConfigSchema.WANDERING_TRADER_MIX_CHANCE.getDefault();
            @ConfigEntry.Gui.Tooltip
            public double mixPriceMultiplier = ConfigSchema.WANDERING_TRADER_MIX_PRICE_MULTIPLIER.getDefault();
            @ConfigEntry.Gui.CollapsibleObject
            public PerTier plantingItemPrice = PerTier.of(ConfigSchema.WANDERING_TRADER_PLANTING_ITEM_PRICE);
        }

        /** Where Spices may be planted, and how quickly they grow. */
        public static class Cultivation {
            @ConfigEntry.Gui.Tooltip
            public boolean regionPlantingRestricted = ConfigSchema.CULTIVATION_REGION_PLANTING_RESTRICTED.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int hardyHarvestDifficulty = ConfigSchema.CULTIVATION_HARDY_HARVEST_DIFFICULTY.getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean aquaticRequiresWater = ConfigSchema.CULTIVATION_AQUATIC_REQUIRES_WATER.getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean aquaticFlowThrough = ConfigSchema.CULTIVATION_AQUATIC_FLOW_THROUGH.getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean beesPollinateUnripe = ConfigSchema.CULTIVATION_BEES_POLLINATE_UNRIPE.getDefault();
            @ConfigEntry.Gui.CollapsibleObject
            public PerTier growthSpeed = PerTier.of(ConfigSchema.CULTIVATION_GROWTH_SPEED_MULTIPLIER);
        }

        /** Harvesting Spices that grow on trees. */
        public static class Tree {
            @ConfigEntry.Gui.CollapsibleObject
            public PerTier fruitingLeaves = PerTier.of(ConfigSchema.TREE_FRUITING_LEAVES_CHANCE);
        }

        /** Harvesting Spice Vines. */
        public static class Vine {
            @ConfigEntry.Gui.CollapsibleObject
            public PerTier ripeningSegments = PerTier.of(ConfigSchema.VINE_RIPENING_SEGMENTS_CHANCE);
        }

        /** How the Luck of a harvesting player scales Spice drops. */
        public static class HarvestLuck {
            @ConfigEntry.Gui.Tooltip
            public int maxLevel = ConfigSchema.HARVEST_LUCK_MAX_LEVEL.getDefault();
            @ConfigEntry.Gui.Tooltip
            public double yieldBonus = ConfigSchema.HARVEST_LUCK_YIELD_BONUS.getDefault();
        }

        /** How stored Spice Profiles turn into the flavor a player gets. */
        public static class Flavor {
            @ConfigEntry.Gui.Tooltip
            public double softCap = ConfigSchema.FLAVOR_SOFT_CAP.getDefault();
            @ConfigEntry.Gui.Tooltip
            public double minimumAxisValue = ConfigSchema.FLAVOR_MINIMUM_AXIS_VALUE.getDefault();
            @ConfigEntry.Gui.Tooltip
            public double mixOpposingFactor = ConfigSchema.FLAVOR_MIX_OPPOSING_FACTOR.getDefault();
        }

        /** What eating seasoned food does. */
        public static class Seasoning {
            @ConfigEntry.Gui.Tooltip
            public int maxEffects = ConfigSchema.SEASONING_MAX_EFFECTS.getDefault();
            @ConfigEntry.Gui.Tooltip
            public double effectDurationMultiplier = ConfigSchema.SEASONING_EFFECT_DURATION_MULTIPLIER.getDefault();
            @ConfigEntry.Gui.Tooltip
            @ConfigEntry.Gui.RequiresRestart
            public long boardSalt = ConfigSchema.SEASONING_BOARD_SALT.getDefault();
            @ConfigEntry.Gui.Tooltip
            public double stepCost = ConfigSchema.SEASONING_STEP_COST.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int maxSpices = ConfigSchema.SEASONING_MAX_SPICES.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int maxSpicesPerKind = ConfigSchema.SEASONING_MAX_SPICES_PER_KIND.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int storageRadius = ConfigSchema.SEASONING_STORAGE_RADIUS.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int discoveryLimit = ConfigSchema.SEASONING_DISCOVERY_LIMIT.getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean bypassSaturationCap = ConfigSchema.SEASONING_BYPASS_SATURATION_CAP.getDefault();
            @ConfigEntry.Gui.Tooltip
            public double saturationOvercap = ConfigSchema.SEASONING_SATURATION_OVERCAP.getDefault();
            @ConfigEntry.Gui.CollapsibleObject
            public LockInCost lockInCost = new LockInCost();
            @ConfigEntry.Gui.CollapsibleObject
            public SaturationModifier saturationModifier = new SaturationModifier();
            @ConfigEntry.Gui.CollapsibleObject
            public Unseasoned unseasoned = new Unseasoned();
            @ConfigEntry.Gui.CollapsibleObject
            public Diversity diversity = new Diversity();

            /** Lock-in prices on the Seasoning Board, per ring. */
            public static class LockInCost {
                @ConfigEntry.Gui.Tooltip
                public double ring2 = ConfigSchema.SEASONING_LOCK_IN_COST_RING_2.getDefault();
                @ConfigEntry.Gui.Tooltip
                public double ring3 = ConfigSchema.SEASONING_LOCK_IN_COST_RING_3.getDefault();
                @ConfigEntry.Gui.Tooltip
                public double ring4 = ConfigSchema.SEASONING_LOCK_IN_COST_RING_4.getDefault();
            }

            /** Saturation modifier for seasoned food that ended up without effects. */
            public static class SaturationModifier {
                @ConfigEntry.Gui.Tooltip
                public double minSaturation = ConfigSchema.SEASONING_SATURATION_MODIFIER_MIN.getDefault();
                @ConfigEntry.Gui.Tooltip
                public double maxSaturation = ConfigSchema.SEASONING_SATURATION_MODIFIER_MAX.getDefault();
                @ConfigEntry.Gui.Tooltip
                public double fullDose = ConfigSchema.SEASONING_SATURATION_MODIFIER_FULL_DOSE.getDefault();
            }

            /** Saturation penalty for food that could be seasoned but isn't. */
            public static class Unseasoned {
                @ConfigEntry.Gui.Tooltip
                public boolean enabled = ConfigSchema.SEASONING_UNSEASONED_ENABLED.getDefault();
                @ConfigEntry.Gui.Tooltip
                public double saturationMultiplier = ConfigSchema.SEASONING_UNSEASONED_SATURATION_MULTIPLIER
                        .getDefault();
            }

            /** Bonus saturation for seasoned food in relation to its spice variety. */
            public static class Diversity {
                @ConfigEntry.Gui.Tooltip
                public double minSaturation = ConfigSchema.SEASONING_DIVERSITY_MIN_SATURATION.getDefault();
                @ConfigEntry.Gui.Tooltip
                public double maxSaturation = ConfigSchema.SEASONING_DIVERSITY_MAX_SATURATION.getDefault();
                @ConfigEntry.Gui.Tooltip
                public int fullDiversity = ConfigSchema.SEASONING_DIVERSITY_FULL_DIVERSITY.getDefault();
            }
        }

        /** Spice Mixes and their crafting. */
        public static class SpiceMix {
            @ConfigEntry.Gui.Tooltip
            public int capacity = ConfigSchema.SPICE_MIX_CAPACITY.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int uses = ConfigSchema.SPICE_MIX_USES.getDefault();
        }

        /** The Drying Rack's speed and sounds. */
        public static class DryingRack {
            @ConfigEntry.Gui.Tooltip
            public double speedMultiplier = ConfigSchema.DRYING_RACK_SPEED_MULTIPLIER.getDefault();
            @ConfigEntry.Gui.Tooltip
            public double heatedSpeedMultiplier = ConfigSchema.DRYING_RACK_HEATED_SPEED_MULTIPLIER.getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean sounds = ConfigSchema.DRYING_RACK_SOUNDS.getDefault();
        }

        /** Player statistics the mod tracks. */
        public static class Stats {
            @ConfigEntry.Gui.Tooltip
            public int discoveryScanIntervalTicks = ConfigSchema.STATS_DISCOVERY_SCAN_INTERVAL_TICKS.getDefault();
        }

        /** The mod's commands. */
        public static class Commands {
            @ConfigEntry.Gui.Tooltip
            public boolean allowPlayerReset = ConfigSchema.COMMANDS_ALLOW_PLAYER_RESET.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int sampleMaxRadiusCells = ConfigSchema.COMMANDS_SAMPLE_MAX_RADIUS_CELLS.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int sampleTimeBudgetMs = ConfigSchema.COMMANDS_SAMPLE_TIME_BUDGET_MS.getDefault();
        }

        /** How the Soil Analyzer takes and reports Soil Samples. */
        public static class SoilAnalyzer {
            @ConfigEntry.Gui.Tooltip
            public double sampleSeconds = ConfigSchema.SOIL_ANALYZER_SAMPLE_SECONDS.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int samplesRequired = ConfigSchema.SOIL_ANALYZER_SAMPLES_REQUIRED.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int minSampleDistance = ConfigSchema.SOIL_ANALYZER_MIN_SAMPLE_DISTANCE.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int maxSampleSpan = ConfigSchema.SOIL_ANALYZER_MAX_SAMPLE_SPAN.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int maxIdentifiableTier = ConfigSchema.SOIL_ANALYZER_MAX_IDENTIFIABLE_TIER.getDefault();
        }

        /** How the Biostimulant spawns a satellite patch. */
        public static class Biostimulant {
            @ConfigEntry.Gui.Tooltip
            public int maxTier = ConfigSchema.BIOSTIMULANT_MAX_TIER.getDefault();
            @ConfigEntry.Gui.CollapsibleObject
            public PerTierInt tries = PerTierInt.of(ConfigSchema.BIOSTIMULANT_TRIES_BY_TIER);
            @ConfigEntry.Gui.CollapsibleObject
            public PerTierInt treeTries = PerTierInt.of(ConfigSchema.BIOSTIMULANT_TREE_TRIES_BY_TIER);
        }

        /** How the Psychrometer reads the local Climate. */
        public static class Psychrometer {
            @ConfigEntry.Gui.Tooltip
            public double sampleSeconds = ConfigSchema.PSYCHROMETER_SAMPLE_SECONDS.getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean requireSurface = ConfigSchema.PSYCHROMETER_REQUIRE_SURFACE.getDefault();
        }

        /** Behavior around other mods' placeable food items. */
        public static class Compat {
            @ConfigEntry.Gui.Tooltip
            public boolean sneakToPlaceFlavoredFood = ConfigSchema.COMPAT_SNEAK_TO_PLACE_FLAVORED_FOOD.getDefault();
        }
    }

    /**
     * Values read when datapacks load, mirroring {@code spice_road-common.toml}.
     */
    @Config(name = "common")
    public static class CommonConfigData implements ConfigData {

        @ConfigEntry.Gui.CollapsibleObject
        public CompatRecipes compatRecipes = new CompatRecipes();
        @ConfigEntry.Gui.CollapsibleObject
        public WanderingTraderPool wanderingTraderPool = new WanderingTraderPool();
        @ConfigEntry.Gui.CollapsibleObject
        public SoilAnalyzerItem soilAnalyzerItem = new SoilAnalyzerItem();
        @ConfigEntry.Gui.CollapsibleObject
        public BiostimulantItem biostimulantItem = new BiostimulantItem();
        @ConfigEntry.Gui.CollapsibleObject
        public PsychrometerItem psychrometerItem = new PsychrometerItem();
        @ConfigEntry.Gui.CollapsibleObject
        public CollapsedWheelbarrow collapsedWheelbarrow = new CollapsedWheelbarrow();

        @Override
        public void validatePostLoad() {
            clampToSchema(this, ConfigFile.COMMON);
        }

        /** Whether the Soil Analyzer exists and how durable it is. */
        public static class SoilAnalyzerItem {
            @ConfigEntry.Gui.Tooltip
            public boolean enabled = ConfigSchema.SOIL_ANALYZER_ENABLED.getDefault();
            @ConfigEntry.Gui.Tooltip
            @ConfigEntry.Gui.RequiresRestart
            public int durability = ConfigSchema.SOIL_ANALYZER_DURABILITY.getDefault();
        }

        /** Whether the Biostimulant exists. */
        public static class BiostimulantItem {
            @ConfigEntry.Gui.Tooltip
            public boolean enabled = ConfigSchema.BIOSTIMULANT_ENABLED.getDefault();
        }

        /** Whether the Psychrometer exists and how long a soaking lasts. */
        public static class PsychrometerItem {
            @ConfigEntry.Gui.Tooltip
            public boolean enabled = ConfigSchema.PSYCHROMETER_ENABLED.getDefault();
            @ConfigEntry.Gui.Tooltip
            @ConfigEntry.Gui.RequiresRestart
            public int durability = ConfigSchema.PSYCHROMETER_DURABILITY.getDefault();
        }

        /** Whether Collapsed Wheelbarrows generate. */
        public static class CollapsedWheelbarrow {
            @ConfigEntry.Gui.Tooltip
            public boolean enabled = ConfigSchema.COLLAPSED_WHEELBARROW_ENABLED.getDefault();
        }

        /**
         * How many entries the wandering trader's Spice offers add to its offer pool.
         */
        public static class WanderingTraderPool {
            @ConfigEntry.Gui.Tooltip
            @ConfigEntry.Gui.RequiresRestart
            public int plantingItemEntries = ConfigSchema.WANDERING_TRADER_PLANTING_ITEM_ENTRIES.getDefault();
            @ConfigEntry.Gui.Tooltip
            @ConfigEntry.Gui.RequiresRestart
            public int mixEntries = ConfigSchema.WANDERING_TRADER_MIX_ENTRIES.getDefault();
        }

        /** Which optional mods get recipes loaded, one field per mod ID. */
        public static class CompatRecipes {
            @ConfigEntry.Gui.Tooltip
            public boolean botanypots = ConfigSchema.COMPAT_RECIPES_ENABLED.get(CompatRecipeMod.BOTANY_POTS)
                    .getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean immersiveengineering = ConfigSchema.COMPAT_RECIPES_ENABLED
                    .get(CompatRecipeMod.IMMERSIVE_ENGINEERING).getDefault();
        }
    }

    /** Client-only display values, mirroring {@code spice_road-client.toml}. */
    @Config(name = Constants.MOD_ID + "_client")
    public static class ClientConfigData implements ConfigData {

        @ConfigEntry.Gui.CollapsibleObject
        public Gui gui = new Gui();
        @ConfigEntry.Gui.CollapsibleObject
        public TooltipDisplay tooltip = new TooltipDisplay();
        @ConfigEntry.Gui.CollapsibleObject
        public Grinder grinder = new Grinder();
        @ConfigEntry.Gui.CollapsibleObject
        public DryingRackEffects dryingRackEffects = new DryingRackEffects();
        @ConfigEntry.Gui.CollapsibleObject
        public SpiceRackDisplay spiceRack = new SpiceRackDisplay();
        @ConfigEntry.Gui.CollapsibleObject
        public RecipeViewer recipeViewer = new RecipeViewer();
        @ConfigEntry.Gui.CollapsibleObject
        public AnalysisWaypoints analysisWaypoints = new AnalysisWaypoints();

        @Override
        public void validatePostLoad() {
            clampToSchema(this, ConfigFile.CLIENT);
        }

        /**
         * Which map mods get a waypoint from a finished Soil Analyzer analysis, and
         * what it looks like, one subsection per map mod.
         */
        public static class AnalysisWaypoints {
            @ConfigEntry.Gui.Tooltip
            public boolean ftbChunksEnabled = ConfigSchema.ANALYSIS_WAYPOINT_OPTIONS.get(MapMod.FTB_CHUNKS).enabled()
                    .getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean xaerosMinimapEnabled = ConfigSchema.ANALYSIS_WAYPOINT_OPTIONS.get(MapMod.XAEROS_MINIMAP)
                    .enabled().getDefault();
            @ConfigEntry.Gui.CollapsibleObject
            public MapWaypoints ftbChunks = MapWaypoints.of(MapMod.FTB_CHUNKS);
            @ConfigEntry.Gui.CollapsibleObject
            public MapWaypoints xaerosMinimap = MapWaypoints.of(MapMod.XAEROS_MINIMAP);

            /**
             * @param map A supported map mod.
             * @return That map mod's subsection.
             */
            MapWaypoints of(MapMod map) {
                return switch (map) {
                    case XAEROS_MINIMAP -> xaerosMinimap;
                    case FTB_CHUNKS -> ftbChunks;
                };
            }

            /**
             * @param map A supported map mod.
             * @return Whether waypoints are created in it.
             */
            boolean isEnabled(MapMod map) {
                return switch (map) {
                    case XAEROS_MINIMAP -> xaerosMinimapEnabled;
                    case FTB_CHUNKS -> ftbChunksEnabled;
                };
            }
        }

        /** The Analysis Waypoint options of one map mod, apart from its toggle. */
        public static class MapWaypoints {
            @ConfigEntry.Gui.Tooltip
            public boolean createDiscovered;
            @ConfigEntry.Gui.Tooltip
            public boolean createUnknown;
            @ConfigEntry.Gui.Tooltip
            public boolean createNone;
            @ConfigEntry.Gui.Tooltip
            public String namePattern;
            @ConfigEntry.Gui.Tooltip
            public boolean enabledOnCreation;

            /**
             * @param map A supported map mod.
             * @return A value object holding that map mod's defaults.
             */
            static MapWaypoints of(MapMod map) {
                ConfigSchema.AnalysisWaypointOptions options = ConfigSchema.ANALYSIS_WAYPOINT_OPTIONS.get(map);
                MapWaypoints values = new MapWaypoints();
                values.createDiscovered = options.createDiscovered().getDefault();
                values.createUnknown = options.createUnknown().getDefault();
                values.createNone = options.createNone().getDefault();
                values.namePattern = options.namePattern().getDefault();
                values.enabledOnCreation = options.enabledOnCreation().getDefault();
                return values;
            }
        }

        /** Drying Rack effects. */
        public static class DryingRackEffects {
            @ConfigEntry.Gui.Tooltip
            public boolean particles = ConfigSchema.DRYING_RACK_PARTICLES.getDefault();
        }

        /** Spice Rack display. */
        public static class SpiceRackDisplay {
            @ConfigEntry.Gui.Tooltip
            public boolean renderItems = ConfigSchema.SPICE_RACK_RENDER_ITEMS.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int itemRenderDistance = ConfigSchema.SPICE_RACK_ITEM_RENDER_DISTANCE.getDefault();
        }

        /**
         * Which of the mod's categories Recipe Viewers show, one field per category.
         */
        public static class RecipeViewer {
            @ConfigEntry.Gui.Tooltip
            public boolean spiceProfile = ConfigSchema.RECIPE_VIEWER_CATEGORIES.get(ViewerCategory.SPICE_PROFILE)
                    .getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean spiceOrigin = ConfigSchema.RECIPE_VIEWER_CATEGORIES.get(ViewerCategory.SPICE_ORIGIN)
                    .getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean spiceDescription = ConfigSchema.RECIPE_VIEWER_CATEGORIES
                    .get(ViewerCategory.SPICE_DESCRIPTION).getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean drying = ConfigSchema.RECIPE_VIEWER_CATEGORIES.get(ViewerCategory.DRYING).getDefault();
        }

        /** Look shared by all of the mod's GUIs. */
        public static class Gui {
            @ConfigEntry.Gui.Tooltip
            @ConfigEntry.Gui.EnumHandler(option = ConfigEntry.Gui.EnumHandler.EnumDisplayOption.BUTTON)
            public GuiTheme theme = ConfigSchema.GUI_THEME.getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean showHelpLabels = ConfigSchema.SHOW_HELP_LABELS.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int useProgressBarLength = ConfigSchema.USE_PROGRESS_BAR_LENGTH.getDefault();
        }

        /** Spice Grinder GUI behavior. */
        public static class Grinder {
            @ConfigEntry.Gui.Tooltip
            public boolean coloredPadOutlines = ConfigSchema.GRINDER_COLORED_PAD_OUTLINES.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int inputBufferMs = ConfigSchema.GRINDER_INPUT_BUFFER_MS.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int padYellowSteps = ConfigSchema.GRINDER_PAD_YELLOW_STEPS.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int padRedSteps = ConfigSchema.GRINDER_PAD_RED_STEPS.getDefault();
        }

        /** What the mod shows on item tooltips. */
        public static class TooltipDisplay {
            @ConfigEntry.Gui.Tooltip
            public boolean showBothAxisLabels = ConfigSchema.TOOLTIP_SHOW_BOTH_AXIS_LABELS.getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean showBars = ConfigSchema.TOOLTIP_SHOW_BARS.getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean showAxisValues = ConfigSchema.TOOLTIP_SHOW_AXIS_VALUES.getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean alwaysShowShiftContent = ConfigSchema.TOOLTIP_ALWAYS_SHOW_SHIFT_CONTENT.getDefault();
            @ConfigEntry.Gui.Tooltip
            public boolean animateAxes = ConfigSchema.TOOLTIP_ANIMATE_AXES.getDefault();
            @ConfigEntry.Gui.Tooltip
            public int animationDurationMs = ConfigSchema.TOOLTIP_ANIMATION_DURATION_MS.getDefault();
        }
    }

    /**
     * The four per-{@link Tier} values a schema section declares, as a nested
     * object so the config file reads {@code common}/{@code uncommon}/… inside
     * its section rather than repeating the tier in every key.
     */
    public static class PerTier {
        @ConfigEntry.Gui.Tooltip
        public double common;
        @ConfigEntry.Gui.Tooltip
        public double uncommon;
        @ConfigEntry.Gui.Tooltip
        public double rare;
        @ConfigEntry.Gui.Tooltip
        public double epic;

        /**
         * @param entries The schema's per-tier options for one section.
         * @return A value object holding each tier's default.
         */
        static PerTier of(java.util.Map<Tier, ConfigOption<Double>> entries) {
            PerTier values = new PerTier();
            values.common = entries.get(Tier.COMMON).getDefault();
            values.uncommon = entries.get(Tier.UNCOMMON).getDefault();
            values.rare = entries.get(Tier.RARE).getDefault();
            values.epic = entries.get(Tier.EPIC).getDefault();
            return values;
        }

        /**
         * @param tier The tier to read.
         * @return That tier's configured value.
         */
        public double of(Tier tier) {
            return switch (tier) {
                case COMMON -> common;
                case UNCOMMON -> uncommon;
                case RARE -> rare;
                case EPIC -> epic;
            };
        }
    }

    /** Integer counterpart of {@link PerTier}. */
    public static class PerTierInt {
        @ConfigEntry.Gui.Tooltip
        public int common;
        @ConfigEntry.Gui.Tooltip
        public int uncommon;
        @ConfigEntry.Gui.Tooltip
        public int rare;
        @ConfigEntry.Gui.Tooltip
        public int epic;

        /**
         * @param entries The schema's per-tier options for one section.
         * @return A value object holding each tier's default.
         */
        static PerTierInt of(java.util.Map<Tier, ConfigOption<Integer>> entries) {
            PerTierInt values = new PerTierInt();
            values.common = entries.get(Tier.COMMON).getDefault();
            values.uncommon = entries.get(Tier.UNCOMMON).getDefault();
            values.rare = entries.get(Tier.RARE).getDefault();
            values.epic = entries.get(Tier.EPIC).getDefault();
            return values;
        }

        /**
         * @param tier The tier to read.
         * @return That tier's configured value.
         */
        public int of(Tier tier) {
            return switch (tier) {
                case COMMON -> common;
                case UNCOMMON -> uncommon;
                case RARE -> rare;
                case EPIC -> epic;
            };
        }
    }
}
