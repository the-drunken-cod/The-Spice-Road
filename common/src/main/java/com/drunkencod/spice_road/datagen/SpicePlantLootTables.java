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

import com.drunkencod.spice_road.loot.ConnectedPlayerCondition;
import com.drunkencod.spice_road.loot.HarvestYieldFunction;
import com.drunkencod.spice_road.spice.Spice;

/**
 * Shared loot table shape for every {@code BUSH}/{@code FLOWER_PATCH}/
 * {@code CROP}/{@code RHIZOME} Spice Plant block. Datagenned per
 * {@link com.drunkencod.spice_road.spice.Spice}
 * enum member by the per-loader loot providers
 * ({@code NeoForgeSpiceLootProvider} / {@code FabricSpiceLootProvider}).
 * <p>
 * Planting items are finite: a plant of any age always drops exactly its one
 * planting item, with no condition, chance or Luck, so a break of any kind
 * (player, water, piston, explosion) never loses one and never creates an
 * extra.
 */
public final class SpicePlantLootTables {

        private SpicePlantLootTables() {
        }

        /**
         * Builds the Spice Plant loot table: a plant of any age drops exactly
         * one planting item, so a break never loses or multiplies it. The raw
         * Spice product also drops at {@code maxAge}, whatever Spice Region it
         * stands in. For a Spice with a Hand-Pick Requirement that only
         * happens when a connected player caused the loot.
         *
         * @param block        The Spice Plant block this loot table is for.
         * @param ageProperty  The block's growth-stage property (its
         *                     {@link net.minecraft.world.level.block.CropBlock#getAgeProperty()}).
         * @param maxAge       The block's configured final growth stage, which
         *                     differs between Source Types (its
         *                     {@link net.minecraft.world.level.block.CropBlock#getMaxAge()}).
         * @param seedItem     Planting item, dropped once at every age.
         * @param productItem  Raw Spice item, dropped only at {@code maxAge}.
         * @param spice        The Spice this plant grows, which decides whether
         *                     a break harvest drops the product at all.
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
                                                .add(LootItem.lootTableItem(seedItem)));
                return table.withPool(matureHarvestPool(isMature, productItem, spice.requiresHandPick()));
        }

        /**
         * @param handPick Whether the Spice has a Hand-Pick Requirement, which
         *                 only lets a connected player's break (or right-click
         *                 harvest, which rolls this same table) yield it.
         * @return A pool dropping {@code item} from a {@code maxAge} plant, in a
         *         count changed live by Harvest Luck.
         */
        private static LootPool.Builder matureHarvestPool(LootItemBlockStatePropertyCondition.Builder isMature,
                        ItemLike item, boolean handPick) {
                LootPool.Builder pool = LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .when(isMature);
                if (handPick)
                        pool.when(ConnectedPlayerCondition.connectedPlayer());
                return pool.add(LootItem.lootTableItem(item)
                                .apply(HarvestYieldFunction.harvestYield()));
        }
}
