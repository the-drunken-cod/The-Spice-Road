package com.drunkencod.spice_road;

import java.util.ArrayList;
import java.util.List;

import com.drunkencod.spice_road.client.NeoForgeConfigScreenHandler;
import com.drunkencod.spice_road.client.NeoForgeSpiceRegionDebugOverlay;
import com.drunkencod.spice_road.command.SpiceLocateCommand;
import com.drunkencod.spice_road.command.SpiceRoadCommand;
import com.drunkencod.spice_road.compat.appleskin.AppleSkinCompat;
import com.drunkencod.spice_road.client.NeoForgeSpiceTooltipHandler;
import com.drunkencod.spice_road.config.NeoForgeConfigHelper;
import com.drunkencod.spice_road.compat.patchouli.FlavorFolio;
import com.drunkencod.spice_road.datagen.BotanyPotsRecipeProvider;
import com.drunkencod.spice_road.datagen.DryingRackAssetProvider;
import com.drunkencod.spice_road.datagen.DryingRackDataProvider;
import com.drunkencod.spice_road.datagen.DryingRecipeProvider;
import com.drunkencod.spice_road.datagen.FlavorFolioRecipeProvider;
import com.drunkencod.spice_road.datagen.ImmersiveEngineeringClocheRecipeProvider;
import com.drunkencod.spice_road.datagen.MixPresetProvider;
import com.drunkencod.spice_road.datagen.SpiceDimensionProvider;
import com.drunkencod.spice_road.datagen.SpiceMixModelProvider;
import com.drunkencod.spice_road.datagen.SpiceGrinderBlockProvider;
import com.drunkencod.spice_road.datagen.SpiceMetaProvider;
import com.drunkencod.spice_road.datagen.SpiceRackAssetProvider;
import com.drunkencod.spice_road.datagen.SpiceRackDataProvider;
import com.drunkencod.spice_road.datagen.SpiceTraderProvider;
import com.drunkencod.spice_road.datagen.NeoForgeBlockStateProvider;
import com.drunkencod.spice_road.datagen.NeoForgeItemModelProvider;
import com.drunkencod.spice_road.datagen.NeoForgeSpiceDataMapProvider;
import com.drunkencod.spice_road.datagen.NeoForgeSpiceLootProvider;
import com.drunkencod.spice_road.datagen.BoardLayoutProvider;
import com.drunkencod.spice_road.datagen.SeasoningEffectProvider;
import com.drunkencod.spice_road.datagen.SpiceBlockTagProvider;
import com.drunkencod.spice_road.datagen.SpiceItemTagProvider;
import com.drunkencod.spice_road.datagen.SpiceRoadAdvancements;
import com.drunkencod.spice_road.datagen.SpiceTreeCompatRecipeProvider;
import com.drunkencod.spice_road.datagen.SpiceTreePlanksRecipeProvider;
import com.drunkencod.spice_road.loot.LootInjections;
import com.drunkencod.spice_road.mix.MixPresetSync;
import com.drunkencod.spice_road.platform.Services;
import com.drunkencod.spice_road.registry.ModBlockEntities;
import com.drunkencod.spice_road.registry.ModItems;
import com.drunkencod.spice_road.registry.ModVillagers;
import com.drunkencod.spice_road.psychrometer.PsychrometerItem;
import com.drunkencod.spice_road.soil.SoilAnalyzerItem;
import com.drunkencod.spice_road.registry.NeoForgeConditions;
import com.drunkencod.spice_road.registry.NeoForgeCreativeTabHelper;
import com.drunkencod.spice_road.registry.NeoForgeRegistryHelper;
import com.drunkencod.spice_road.spice.SpiceProfileRegistry;
import com.drunkencod.spice_road.grinder.GrinderCheatMode;
import com.drunkencod.spice_road.grinder.GrinderIntentPayload;
import com.drunkencod.spice_road.grinder.GrinderViewPayload;
import com.drunkencod.spice_road.client.grinder.SpiceGrinderScreen;
import com.drunkencod.spice_road.spice.SpiceProfileSync;
import com.drunkencod.spice_road.spice.board.SeasoningWorld;
import com.drunkencod.spice_road.spice.effect.SeasoningEffectSync;
import com.drunkencod.spice_road.soil.AnalysisWaypointPayload;
import com.drunkencod.spice_road.stats.DiscoveredSpicesSync;
import com.drunkencod.spice_road.stats.DiscoveredSpiceTracker;
import com.drunkencod.spice_road.villager.SpiceMapTrade;
import com.drunkencod.spice_road.villager.trader.SpiceTraderListing;
import com.drunkencod.spice_road.villager.trader.WanderingTraderListing;
import com.drunkencod.spice_road.worldgen.village.VillageHouseInjection;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * NeoForge mod entry point.
 */
@Mod(Constants.MOD_ID)
public class SpiceRoadMod {

    private final ModContainer modContainer;

    /**
     * Wires up registries, configs, and lifecycle/datagen listeners, then runs
     * the shared {@link SpiceRoad#init()}.
     *
     * @param eventBus     The mod event bus.
     * @param modContainer This mod's container, used to register configs and the
     *                     config screen.
     */
    public SpiceRoadMod(IEventBus eventBus, ModContainer modContainer) {
        this.modContainer = modContainer;

        // Wire DeferredRegisters
        ((NeoForgeRegistryHelper) Services.REGISTRY).initialize(eventBus);
        ((NeoForgeCreativeTabHelper) Services.CREATIVE_TAB).initialize(eventBus);
        NeoForgeConditions.register(eventBus);

        // Register configs
        ((NeoForgeConfigHelper) Services.CONFIG).register(modContainer);

        eventBus.addListener(this::onGatherData);
        eventBus.addListener(this::onCommonSetup);
        eventBus.addListener(this::onClientSetup);
        eventBus.addListener(SpiceRoadMod::onRegisterPayloadHandlers);
        eventBus.addListener(SpiceRoadMod::onRegisterCapabilities);
        eventBus.addListener(SpiceRoadMod::onModifyDefaultComponents);
        NeoForge.EVENT_BUS.addListener(SpiceRoadMod::onTagsUpdated);
        NeoForge.EVENT_BUS.addListener(SpiceRoadMod::onServerAboutToStart);
        NeoForge.EVENT_BUS.addListener(SpiceRoadMod::onServerStopped);
        NeoForge.EVENT_BUS.addListener(SpiceRoadMod::onDatapackSync);
        NeoForge.EVENT_BUS.addListener(SpiceRoadMod::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(SpiceRoadMod::onVillagerTrades);
        NeoForge.EVENT_BUS.addListener(SpiceRoadMod::onWandererTrades);
        NeoForge.EVENT_BUS.addListener(SpiceRoadMod::onLootTableLoad);
        NeoForge.EVENT_BUS.addListener(SpiceRoadMod::onServerTick);

        SpiceRoad.init();
    }

    /**
     * Gives the Soil Analyzer and the soaked Psychrometer their configured
     * durability, which has to wait for this event: the common config isn't
     * loaded yet when items are registered. Fabric does the same through
     * {@code DefaultItemComponentEvents.MODIFY}.
     */
    private static void onModifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        int durability = SoilAnalyzerItem.configuredDurability();
        if (durability > 0)
            event.modify(ModItems.SOIL_ANALYZER.get(),
                    builder -> builder.set(DataComponents.MAX_DAMAGE, durability).set(DataComponents.DAMAGE, 0));
        int psychrometerDurability = PsychrometerItem.configuredDurability();
        if (psychrometerDurability > 0)
            event.modify(ModItems.SOAKED_PSYCHROMETER.get(),
                    builder -> builder.set(DataComponents.MAX_DAMAGE, psychrometerDurability)
                            .set(DataComponents.DAMAGE, 0));
    }

    /** Fabric does the same through {@code ServerTickEvents.END_SERVER_TICK}. */
    private static void onServerTick(ServerTickEvent.Post event) {
        DiscoveredSpiceTracker.onServerTick(event.getServer());
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(SpiceRoad::commonSetup);
    }

    @SuppressWarnings("deprecation")
    private void onGatherData(GatherDataEvent event) {
        event.getGenerator().addProvider(
                event.includeClient(),
                new NeoForgeItemModelProvider(event.getGenerator().getPackOutput(), event.getExistingFileHelper()));
        event.getGenerator().addProvider(
                event.includeClient(),
                new NeoForgeBlockStateProvider(event.getGenerator().getPackOutput(), event.getExistingFileHelper()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new NeoForgeSpiceLootProvider(event.getGenerator().getPackOutput(), event.getLookupProvider()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new NeoForgeSpiceDataMapProvider(event.getGenerator().getPackOutput(), event.getLookupProvider()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new SpiceTreeCompatRecipeProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new BotanyPotsRecipeProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new FlavorFolioRecipeProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new ImmersiveEngineeringClocheRecipeProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new SpiceTreePlanksRecipeProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new DryingRecipeProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new SpiceItemTagProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new SpiceBlockTagProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new SeasoningEffectProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new BoardLayoutProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new MixPresetProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new SpiceDimensionProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeClient(),
                new SpiceMixModelProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeClient(),
                new DryingRackAssetProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new DryingRackDataProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeClient(),
                new SpiceRackAssetProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new SpiceRackDataProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new SpiceTraderProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeClient() || event.includeServer(),
                new SpiceGrinderBlockProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new SpiceMetaProvider(event.getGenerator().getPackOutput()));
        event.getGenerator().addProvider(
                event.includeServer(),
                new AdvancementProvider(event.getGenerator().getPackOutput(), event.getLookupProvider(),
                        List.of(new SpiceRoadAdvancements())));
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        // Debug-only F3 overlay; registerIfDevelopment() itself gates on
        // Services.PLATFORM.isDevelopmentEnvironment(), so this is a no-op in
        // production.
        NeoForgeSpiceRegionDebugOverlay.registerIfDevelopment();
        NeoForgeSpiceTooltipHandler.register();
        if (ModList.get().isLoaded("appleskin"))
            AppleSkinCompat.register();
        SpiceGrinderScreen.registerViewHandler();
        NeoForgeConfigScreenHandler.register(modContainer);
        // Patchouli fills its page type map from its own setup handler, so add ours on the main thread afterwards
        event.enqueueWork(FlavorFolio::registerPageTypes);
    }

    private static void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToClient(SpiceProfileSync.TYPE, SpiceProfileSync.STREAM_CODEC,
                        (payload, context) -> payload.handle())
                .playToClient(SeasoningEffectSync.TYPE, SeasoningEffectSync.STREAM_CODEC,
                        (payload, context) -> payload.handle())
                .playToClient(MixPresetSync.TYPE, MixPresetSync.STREAM_CODEC,
                        (payload, context) -> payload.handle())
                .playToClient(DiscoveredSpicesSync.TYPE, DiscoveredSpicesSync.STREAM_CODEC,
                        (payload, context) -> payload.handle())
                .playToClient(AnalysisWaypointPayload.TYPE, AnalysisWaypointPayload.STREAM_CODEC,
                        (payload, context) -> payload.handle())
                .playToClient(GrinderViewPayload.TYPE, GrinderViewPayload.STREAM_CODEC,
                        (payload, context) -> payload.handle())
                .playToServer(GrinderIntentPayload.TYPE, GrinderIntentPayload.STREAM_CODEC,
                        (payload, context) -> payload.handle((ServerPlayer) context.player()));
    }

    /**
     * Exposes the Drying Rack's {@code WorldlyContainer} and the Spice Rack's
     * {@code WorldlyContainer} to item handlers, which NeoForge only does by itself
     * for a fixed list of vanilla block entities. Fabric's Transfer API wraps
     * them automatically.
     */
    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.DRYING_RACK.get(),
                (rack, side) -> side == null ? new InvWrapper(rack) : new SidedInvWrapper(rack, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.SPICE_RACK.get(),
                (rack, side) -> side == null ? new InvWrapper(rack) : new SidedInvWrapper(rack, side));
    }

    /**
     * Remembers the world seed for Automatic Seasoning, which can't reach a level from a recipe, and
     * adds the Spice Trader houses to the village pools.
     */
    private static void onServerAboutToStart(ServerAboutToStartEvent event) {
        SeasoningWorld.set(event.getServer().getWorldData().worldGenOptions().seed());
        VillageHouseInjection.inject(event.getServer());
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        SeasoningWorld.clear();
        GrinderCheatMode.clear();
    }

    /** Resolves Default Profiles once the server's item tags are bound. */
    private static void onTagsUpdated(TagsUpdatedEvent event) {
        if (event.getUpdateCause() == TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD)
            SpiceProfileRegistry.resolve();
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        SpiceLocateCommand.register(event.getDispatcher());
        SpiceRoadCommand.register(event.getDispatcher());
    }

    /**
     * Adds the Spice Map listings to the cartographer's level pools, and gives
     * the Spice Trader its two slots per level.
     */
    private static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == ModVillagers.SPICE_TRADER.get()) {
            for (int level = 1; level <= 5; level++) {
                List<VillagerTrades.ItemListing> pool = event.getTrades().get(level);
                if (pool == null) {
                    pool = new ArrayList<>();
                    event.getTrades().put(level, pool);
                }
                pool.addAll(SpiceTraderListing.forLevel(level));
            }
            return;
        }
        if (event.getType() != VillagerProfession.CARTOGRAPHER)
            return;

        SpiceMapTrade.TIER_BY_LEVEL
                .forEach((level, tier) -> event.getTrades().get(level.intValue()).add(new SpiceMapTrade(tier)));
    }

    /**
     * Adds the wandering trader's optional Spice offers to its generic offer
     * pool.
     */
    private static void onWandererTrades(WandererTradesEvent event) {
        event.getGenericTrades().addAll(WanderingTraderListing.all());
    }

    /** Appends the matching inject table, if any, to each loaded loot table. */
    private static void onLootTableLoad(LootTableLoadEvent event) {
        LootInjections.poolFor(event.getName()).ifPresent(event.getTable()::addPool);
    }

    /**
     * Syncs Default Profiles, the Seasoning Effect catalog, the Mix Presets and
     * the player's discovered Spices to each player on join and to everyone after
     * {@code /reload}.
     */
    private static void onDatapackSync(OnDatapackSyncEvent event) {
        SpiceProfileSync profiles = SpiceProfileSync.current();
        SeasoningEffectSync effects = SeasoningEffectSync.current();
        MixPresetSync presets = MixPresetSync.current();
        event.getRelevantPlayers().forEach(player -> {
            PacketDistributor.sendToPlayer(player, profiles);
            PacketDistributor.sendToPlayer(player, effects);
            PacketDistributor.sendToPlayer(player, presets);
            PacketDistributor.sendToPlayer(player, DiscoveredSpicesSync.of(player));
        });
    }
}
