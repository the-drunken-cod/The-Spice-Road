package com.drunkencod.spice_road.datagen;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.advancement.AllSpicesDiscoveredTrigger;
import com.drunkencod.spice_road.advancement.FoodEatenTrigger;
import com.drunkencod.spice_road.advancement.ItemDriedTrigger;
import com.drunkencod.spice_road.advancement.SatelliteSpawnedTrigger;
import com.drunkencod.spice_road.advancement.SoilAnalyzedTrigger;
import com.drunkencod.spice_road.advancement.SpiceDiscoveredTrigger;
import com.drunkencod.spice_road.advancement.SpiceMixCraftedTrigger;
import com.drunkencod.spice_road.advancement.SpiceRackFilledTrigger;
import com.drunkencod.spice_road.rack.SpiceRackWood;
import com.drunkencod.spice_road.registry.ModBlocks;
import com.drunkencod.spice_road.registry.ModItems;
import com.drunkencod.spice_road.spice.Spice;

/**
 * Datagens the {@code spice_road} advancement tab: a hidden, auto-granted
 * root (own tab, so future advancements don't crowd a vanilla one) plus
 * Everything Bagel, Hang Out to Dry, Pie Purist (a child of Hang Out to Dry),
 * Nice Rack, Mix-and-Match, Soil Science and Abiogenesis, a chain of
 * milestones for the number of Spices discovered, and a display-less
 * {@code spice_road:discovered_spice/<spice>} advancement per Spice for
 * datapacks and other mods to build on. Plain vanilla
 * {@code AdvancementProvider}, so this runs unchanged on both loaders.
 */
public class SpiceRoadAdvancements implements AdvancementSubProvider {

    private static final ResourceLocation ROOT_ID = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "root");

    /**
     * Path prefix of the silent per-spice advancements, followed by the Spice's ID.
     */
    private static final String DISCOVERED_SPICE_PATH = "discovered_spice/";

    /**
     * One step of the discovery chain.
     *
     * @param count      The number of different Spices to discover.
     * @param icon       The Spice whose raw item is the icon.
     * @param type       The frame of the advancement.
     * @param experience The experience rewarded.
     */
    private record DiscoveryMilestone(int count, Spice icon, AdvancementType type, int experience) {
    }

    /**
     * In order; the chain ends in "Gone Where the Pepper Grows", which needs every
     * Spice.
     */
    private static final List<DiscoveryMilestone> DISCOVERY_MILESTONES = List.of(
            new DiscoveryMilestone(1, Spice.PARSLEY, AdvancementType.TASK, 25),
            new DiscoveryMilestone(5, Spice.GARLIC, AdvancementType.TASK, 100),
            new DiscoveryMilestone(10, Spice.CARDAMOM, AdvancementType.GOAL, 250),
            new DiscoveryMilestone(20, Spice.SAFFRON, AdvancementType.GOAL, 600));

    @Override
    public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver) {
        AdvancementHolder root = Advancement.Builder.advancement()
                .display(ModItems.byId(Spice.HABANERO.getId()),
                        Component.translatable("advancements.spice_road.root.title"),
                        Component.translatable("advancements.spice_road.root.description"),
                        ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
                                "textures/block/cinnamon/stripped_cinnamon_log.png"),
                        AdvancementType.TASK, false, false, true)
                .addCriterion("tick", PlayerTrigger.TriggerInstance.tick())
                .build(ROOT_ID);
        saver.accept(root);

        AdvancementHolder spiceGrinder = Advancement.Builder.advancement()
                .parent(root)
                .rewards(AdvancementRewards.Builder.experience(50))
                .display(ModItems.SPICE_GRINDER.get(),
                        Component.translatable("advancements.spice_road.molcajete.title"),
                        Component.translatable("advancements.spice_road.molcajete.description"),
                        null, AdvancementType.TASK, true, true, false)
                .addCriterion("have_spice_grinder",
                        InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SPICE_GRINDER.get()))
                .build(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "molcajete"));
        saver.accept(spiceGrinder);

        AdvancementHolder everythingBagel = Advancement.Builder.advancement()
                .parent(spiceGrinder)
                .rewards(AdvancementRewards.Builder.experience(500))
                .display(Items.BREAD,
                        Component.translatable("advancements.spice_road.everything_bagel.title"),
                        Component.translatable("advancements.spice_road.everything_bagel.description"),
                        null, AdvancementType.CHALLENGE, true, true, false)
                .addCriterion("everything_bagel", FoodEatenTrigger.TriggerInstance.foodEaten(
                        Optional.of(ItemPredicate.Builder.item().of(Items.BREAD)),
                        List.of(),
                        Optional.of(16D)))
                .build(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "everything_bagel"));
        saver.accept(everythingBagel);

        AdvancementHolder hangOutToDry = Advancement.Builder.advancement()
                .parent(root)
                .rewards(AdvancementRewards.Builder.experience(50))
                .display(ModBlocks.DRYING_RACKS.get(SpiceRackWood.OAK).get(),
                        Component.translatable("advancements.spice_road.hang_out_to_dry.title"),
                        Component.translatable("advancements.spice_road.hang_out_to_dry.description"),
                        null, AdvancementType.TASK, true, true, false)
                .addCriterion("item_dried", ItemDriedTrigger.TriggerInstance.itemDried(Optional.empty(),
                        Optional.empty()))
                .build(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "hang_out_to_dry"));
        saver.accept(hangOutToDry);

        AdvancementHolder niceRack = Advancement.Builder.advancement()
                .parent(root)
                .rewards(AdvancementRewards.Builder.experience(500))
                .display(ModBlocks.SPICE_RACK_ITEMS.get(SpiceRackWood.OAK).get(),
                        Component.translatable("advancements.spice_road.nice_rack.title"),
                        Component.translatable("advancements.spice_road.nice_rack.description"),
                        null, AdvancementType.CHALLENGE, true, true, false)
                .addCriterion("spice_rack_filled", SpiceRackFilledTrigger.TriggerInstance.spiceRackFilled())
                .build(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "nice_rack"));
        saver.accept(niceRack);

        AdvancementHolder mixAndMatch = Advancement.Builder.advancement()
                .parent(root)
                .rewards(AdvancementRewards.Builder.experience(40))
                .display(ModItems.SPICE_MIX.get(),
                        Component.translatable("advancements.spice_road.mix_and_match.title"),
                        Component.translatable("advancements.spice_road.mix_and_match.description"),
                        null, AdvancementType.TASK, true, true, false)
                .addCriterion("spice_mix_crafted",
                        SpiceMixCraftedTrigger.TriggerInstance.spiceMixCrafted(Optional.empty()))
                .build(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "mix_and_match"));
        saver.accept(mixAndMatch);

        AdvancementHolder soilScience = Advancement.Builder.advancement()
                .parent(root)
                .rewards(AdvancementRewards.Builder.experience(50))
                .display(ModItems.SOIL_ANALYZER.get(),
                        Component.translatable("advancements.spice_road.soil_science.title"),
                        Component.translatable("advancements.spice_road.soil_science.description"),
                        null, AdvancementType.TASK, true, true, false)
                .addCriterion("soil_analyzed", SoilAnalyzedTrigger.TriggerInstance.soilAnalyzed())
                .build(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "soil_science"));
        saver.accept(soilScience);

        AdvancementHolder abiogenesis = Advancement.Builder.advancement()
                .parent(root)
                .rewards(AdvancementRewards.Builder.experience(40))
                .display(ModItems.BIOSTIMULANT.get(),
                        Component.translatable("advancements.spice_road.abiogenesis.title"),
                        Component.translatable("advancements.spice_road.abiogenesis.description"),
                        null, AdvancementType.TASK, true, true, false)
                .addCriterion("satellite_spawned",
                        SatelliteSpawnedTrigger.TriggerInstance.satelliteSpawned())
                .build(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "abiogenesis"));
        saver.accept(abiogenesis);

        AdvancementHolder pumpkinPurist = Advancement.Builder.advancement()
                .parent(spiceGrinder)
                .rewards(AdvancementRewards.Builder.experience(300))
                .display(Items.PUMPKIN_PIE, Component.translatable(
                        "advancements.spice_road.pumpkin_purist.title"),
                        Component.translatable(
                                "advancements.spice_road.pumpkin_purist.description"),
                        null, AdvancementType.CHALLENGE, true, true, false)
                .addCriterion("pumpkin_purist", FoodEatenTrigger.TriggerInstance.foodEaten(
                        Optional.of(ItemPredicate.Builder.item().of(Items.PUMPKIN_PIE)),
                        List.of(
                                ItemPredicate.Builder.item()
                                        .of(ModItems.byId(Spice.CINNAMON.getId())),
                                ItemPredicate.Builder.item()
                                        .of(ModItems.byId(Spice.CLOVE.getId())),
                                ItemPredicate.Builder.item()
                                        .of(ModItems.byId(Spice.NUTMEG.getId()))
                        // ItemPredicate.Builder.item()
                        // .of(Spice.getRawById(Spice.CINNAMON.getId()),
                        // ProcessedSpice.DRIED_CINNAMON.getItem()),
                        // ItemPredicate.Builder.item()
                        // .of(Spice.getRawById(Spice.NUTMEG.getId()),
                        // ProcessedSpice.DRIED_NUTMEG.getItem())
                        // ItemPredicate.Builder.item()
                        // .of(Spice.getRawById(Spice.GINGER.getId()),
                        // ProcessedSpice.DRIED_GINGER.getItem()),
                        ),
                        Optional.empty()))
                .build(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "pumpkin_purist"));
        saver.accept(pumpkinPurist);

        // #region Discovery milestones
        AdvancementHolder lastMilestone = root;
        for (DiscoveryMilestone milestone : DISCOVERY_MILESTONES) {
            lastMilestone = Advancement.Builder.advancement()
                    .parent(lastMilestone)
                    .rewards(AdvancementRewards.Builder.experience(milestone.experience()))
                    .display(ModItems.byId(milestone.icon().getId()),
                            Component.translatable("advancements.spice_road.discovered_" + milestone.count()
                                    + ".title"),
                            Component.translatable("advancements.spice_road.discovered_" + milestone.count()
                                    + ".description"),
                            null, milestone.type(), true, true, false)
                    .addCriterion("spices_discovered", SpiceDiscoveredTrigger.TriggerInstance
                            .spicesDiscovered(milestone.count()))
                    .build(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
                            "discovered_" + milestone.count()));
            saver.accept(lastMilestone);
        }

        // #region Silent per-spice discoveries
        for (Spice spice : Spice.values()) {
            ResourceLocation item = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, spice.getId());
            saver.accept(Advancement.Builder.advancement()
                    .addCriterion("discovered", SpiceDiscoveredTrigger.TriggerInstance.spiceDiscovered(item))
                    .build(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
                            DISCOVERED_SPICE_PATH + spice.getId())));
        }

        AdvancementHolder whereThePepperGrows = Advancement.Builder.advancement()
                .parent(lastMilestone)
                .rewards(AdvancementRewards.Builder.experience(2000))
                .display(ModItems.byId(Spice.LONG_PEPPER.getId()), Component.translatable(
                        "advancements.spice_road.where_the_pepper_grows.title"),
                        Component.translatable(
                                "advancements.spice_road.where_the_pepper_grows.description"),
                        null, AdvancementType.CHALLENGE, true, true, false)
                .addCriterion("all_spices_discovered", AllSpicesDiscoveredTrigger.TriggerInstance.allSpicesDiscovered())
                .build(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "where_the_pepper_grows"));
        saver.accept(whereThePepperGrows);
    }
}
