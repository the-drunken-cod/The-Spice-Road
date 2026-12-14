package com.drunkencod.spice_road.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.drunkencod.spice_road.block.SpicePlantBlock;
import com.drunkencod.spice_road.block.SpiceVineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

/**
 * Makes ground mobs path around thorny Spice plants the way they do around
 * sweet berry bushes, which vanilla hardcodes by block.
 */
@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin {

    @Inject(method = "getPathTypeFromState", at = @At("HEAD"), cancellable = true)
    private static void spice_road$avoidThornySpices(BlockGetter level, BlockPos pos,
            CallbackInfoReturnable<PathType> cir) {
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof SpicePlantBlock plant ? plant.isThorny()
                : block instanceof SpiceVineBlock vine && vine.isThorny())
            // same type vanilla gives sweet berry bushes and cacti: a negative malus,
            // so mobs treat the block as impassable and shy away from its neighbors
            cir.setReturnValue(PathType.DAMAGE_OTHER);
    }
}
