package com.drunkencod.spice_road.datagen;

import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import com.drunkencod.spice_road.loot.HarvestSeedChanceCondition;
import com.drunkencod.spice_road.loot.HarvestYieldFunction;
import com.drunkencod.spice_road.spice.Spice;
/**
 * Shared loot table shape for every {@code BUSH}/{@code FLOWER_PATCH}/
 * {@code CROP}/{@code RHIZOME} Spice Plant block. Datagenned per
 * {@link com.drunkencod.spice_road.spice.Spice}
 * enum member by the per-loader loot providers
 * ({@code NeoForgeSpiceLootProvider} / {@code FabricSpiceLootProvider}).
 * <p>
 * Every age drops one planting item (Bad Luck can suppress it). A mature plant
 * may drop a second planting item at the Spice's
 * {@link com.drunkencod.spice_road.spice.Tier#getSeedDropChance() tier chance},
 * so break-and-replant farms (including Create harvesters) slowly surplus.
 */
public final class SpicePlantLootTables {

        private SpicePlantLootTables() {
        }

        /**
         * Builds the Spice Plant loot table: a plant of any age drops its
         * planting item so a break never leaves the player empty-handed (only
         * Bad Luck can suppress that; see {@code HarvestLuck#seedChance}). A
         * mature plant may drop a second planting item at the Spice's tier
         * seed chance. The raw Spice product also drops at {@code maxAge},
         * whatever Spice Region it stands in, unless the Spice has a Hand-Pick
         * Requirement and can only be obtained by picking it.
         *
         * @param block        The Spice Plant block this loot table is for.
         * @param ageProperty  The block's growth-stage property (its
         *                     {@link net.minecraft.world.level.block.CropBlock#getAgeProperty()}).
         * @param maxAge       The block's configured final growth stage, which
         *                     differs between Source Types (its
         *                     {@link net.minecraft.world.level.block.CropBlock#getMaxAge()}).
         * @param seedItem     Planting item, dropped at every age and possibly
         *                     again when mature.
         * @param productItem  Raw Spice item, dropped only at {@code maxAge}.
         * @param spice        The Spice this plant grows, which decides the
         *                     mature bonus chance and whether a break harvest
         *                     drops the product at all.
         * @return The assembled loot table, ready to pass to a
         *         {@code BlockLootSubProvider}'s {@code add(Block, LootTable.Builder)}.
         */
        public static LootTable.Builder create(
                        Block block,
                        IntegerProperty ageProperty,
                        int maxAge,
                        ItemLike seedItem,
                        ItemLike productItem,
                        Spice spice) {
                LootItemBlockStatePropertyCondition.Builder isMature = LootItemBlockStatePropertyCondition
                                .hasBlockStateProperties(block)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                                .hasProperty(ageProperty, maxAge));
                LootTable.Builder table = LootTable.lootTable()
                                .withPool(LootPool.lootPool()
                                                .setRolls(ConstantValue.exactly(1.0F))
                                                .when(HarvestSeedChanceCondition.harvestSeedChance(1.0F))
                                                .add(LootItem.lootTableItem(seedItem)))
                                .withPool(LootPool.lootPool()
                                                .setRolls(ConstantValue.exactly(1.0F))
                                                .when(isMature)
                                                .when(HarvestSeedChanceCondition
                                                                .harvestSeedChance(spice.getTier().getSeedDropChance()))
                                                .add(LootItem.lootTableItem(seedItem)));
                if (spice.requiresHandPick())
                        return table;

                return table.withPool(matureHarvestPool(isMature, productItem));
        }

        /**
         * @return A pool dropping {@code item} from a {@code maxAge} plant, in a
         *         count changed live by Harvest Luck.
         */
        private static LootPool.Builder matureHarvestPool(LootItemBlockStatePropertyCondition.Builder isMature,
                        ItemLike item) {
                return LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .when(isMature)
                                .add(LootItem.lootTableItem(item)
                                                .apply(HarvestYieldFunction.harvestYield()));
        }
}
