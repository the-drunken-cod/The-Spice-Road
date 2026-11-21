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
import com.drunkencod.spice_road.loot.SpiceRegionSupportedCondition;
import com.drunkencod.spice_road.spice.Spice;
/**
 * Shared loot table shape for every {@code BUSH}/{@code FLOWER_PATCH}/
 * {@code CROP}/{@code RHIZOME} Spice Plant block. Datagenned per
 * {@link com.drunkencod.spice_road.spice.Spice}
 * enum member by the per-loader loot providers
 * ({@code NeoForgeSpiceLootProvider} / {@code FabricSpiceLootProvider}).
 */
public final class SpicePlantLootTables {

        private SpicePlantLootTables() {
        }

        /**
         * Builds the minimal Spice Plant loot table: a broken plant of any age
         * drops its seed item, so a break never leaves the player
         * empty-handed. Only Bad Luck can make it drop nothing (see
         * {@code HarvestLuck#seedChance}). The raw Spice product additionally
         * drops at {@code maxAge} where the Spice Region supports it, unless the
         * Spice has a Hand-Pick Requirement and can only be obtained by picking
         * it.
         *
         * @param block        The Spice Plant block this loot table is for.
         * @param ageProperty  The block's growth-stage property (its
         *                     {@link net.minecraft.world.level.block.CropBlock#getAgeProperty()}).
         * @param maxAge       The block's configured final growth stage, which
         *                     differs between Source Types (its
         *                     {@link net.minecraft.world.level.block.CropBlock#getMaxAge()}).
         * @param seedItem     Seed item, dropped at every age.
         * @param productItem  Raw Spice item, dropped only at {@code maxAge}.
         * @param spice        The Spice this plant grows, which decides how a
         *                     break harvest is gated.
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
                LootTable.Builder table = LootTable.lootTable().withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .when(HarvestSeedChanceCondition.harvestSeedChance(1.0F))
                                .add(LootItem.lootTableItem(seedItem)));
                if (spice.requiresHandPick())
                        return table;

                return table.withPool(matureHarvestPool(isMature, productItem));
        }

        /**
         * @return A pool dropping {@code item} from a {@code maxAge} plant where
         *         the Spice Region supports it, in a count changed live by
         *         Harvest Luck.
         */
        private static LootPool.Builder matureHarvestPool(LootItemBlockStatePropertyCondition.Builder isMature,
                        ItemLike item) {
                return LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .when(isMature)
                                .when(SpiceRegionSupportedCondition.spiceRegionSupported())
                                .add(LootItem.lootTableItem(item)
                                                .apply(HarvestYieldFunction.harvestYield()));
        }
}
