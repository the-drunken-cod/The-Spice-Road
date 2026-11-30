package com.drunkencod.spice_road.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.minecraft.world.level.block.entity.DecoratedPotPatterns;

import com.drunkencod.spice_road.registry.ModPotPatterns;

/**
 * Lets this mod's pottery sherds decorate pots. Vanilla looks the pattern of a
 * sherd up in an immutable map that neither loader offers a hook for, so
 * the lookup asks {@link ModPotPatterns} first and falls through to vanilla
 * for every other item.
 */
@Mixin(DecoratedPotPatterns.class)
public abstract class DecoratedPotPatternsMixin {

    @Inject(method = "getPatternFromItem", at = @At("HEAD"), cancellable = true)
    private static void spice_road$modSherdPattern(Item item,
            CallbackInfoReturnable<ResourceKey<DecoratedPotPattern>> cir) {
        ResourceKey<DecoratedPotPattern> pattern = ModPotPatterns.patternOf(item);
        if (pattern != null)
            cir.setReturnValue(pattern);
    }
}
