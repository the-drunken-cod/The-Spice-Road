package com.drunkencod.spice_road.loot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import com.drunkencod.spice_road.mix.MixPreset;
import com.drunkencod.spice_road.mix.MixPresetRegistry;
import com.drunkencod.spice_road.mix.SpiceMix;
import com.drunkencod.spice_road.mix.SpiceMixes;
import com.drunkencod.spice_road.registry.ModItems;
import com.drunkencod.spice_road.registry.ModLootFunctions;
import com.drunkencod.spice_road.spice.Tier;
import com.drunkencod.spice_road.villager.trader.SpiceTradePricing;

/**
 * Loot function turning a {@code spice_road:spice_mix} into the standard
 * batch of one random Mix Preset, chosen when the loot is rolled, so presets
 * added by datapacks are picked up. Every item of the stack becomes the same
 * preset; roll the entry again for another one.
 * <p>
 * A preset counts as the Tier of its rarest spice, and only presets up to
 * {@code max_tier} (default {@code epic}, so any) qualify. Yields nothing if
 * none does.
 */
public class RandomMixPresetFunction extends LootItemConditionalFunction {

    /** Codec of this function's JSON fields. */
    public static final MapCodec<RandomMixPresetFunction> CODEC = RecordCodecBuilder
            .mapCodec(instance -> commonFields(instance)
                    .and(Tier.CODEC.optionalFieldOf("max_tier", Tier.EPIC)
                            .forGetter(function -> function.maxTier))
                    .apply(instance, RandomMixPresetFunction::new));

    private final Tier maxTier;

    private RandomMixPresetFunction(List<LootItemCondition> conditions, Tier maxTier) {
        super(conditions);
        this.maxTier = maxTier;
    }

    @Override
    public LootItemFunctionType<RandomMixPresetFunction> getType() {
        return ModLootFunctions.RANDOM_MIX_PRESET.get();
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        if (!stack.is(ModItems.SPICE_MIX.get()))
            return stack;
        List<ItemStack> candidates = new ArrayList<>();
        for (Map.Entry<ResourceLocation, MixPreset> entry : MixPresetRegistry.getAll().entrySet()) {
            Optional<ItemStack> mix = SpiceMixes.ofPreset(entry.getKey(), entry.getValue());
            Optional<SpiceMix> contents = mix.flatMap(SpiceMixes::contentsOf);
            if (contents.isPresent()
                    && SpiceTradePricing.rarestTierOf(contents.get().spices()).ordinal() <= maxTier.ordinal())
                candidates.add(mix.get());
        }
        if (candidates.isEmpty())
            return ItemStack.EMPTY;
        ItemStack picked = candidates.get(context.getRandom().nextInt(candidates.size()));
        picked.setCount(stack.getCount());
        return picked;
    }
}
