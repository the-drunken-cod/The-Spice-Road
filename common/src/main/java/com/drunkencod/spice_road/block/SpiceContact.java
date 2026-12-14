package com.drunkencod.spice_road.block;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.drunkencod.spice_road.spice.Spice;

/**
 * Shared sweet-berry-bush-like contact behaviour of Spice blocks, driven by
 * {@link Spice#impedes()} and {@link Spice#damages()}.
 */
final class SpiceContact {

    /** Slowdown applied to entities inside a block of an impeding Spice. */
    private static final Vec3 STUCK_MULTIPLIER = new Vec3(0.8D, 0.75D, 0.8D);

    /** Horizontal movement per tick below which an entity counts as standing still. */
    private static final double MOVEMENT_THRESHOLD = 0.003D;

    private SpiceContact() {
    }

    /**
     * Applies {@code spice}'s contact behaviour to an entity inside one of its
     * blocks. Like for a sweet berry bush, only living entities are affected,
     * foxes and bees move through freely, and damage is only dealt (on the
     * server) to entities that actually move inside the block.
     *
     * @param spice        The Spice of the block.
     * @param state        The block's state.
     * @param level        The level.
     * @param entity       The entity inside the block.
     * @param mayDamage    Whether the block is in a state that may hurt (e.g.
     *                     a plant that has grown past its first stage).
     */
    static void apply(Spice spice, BlockState state, Level level, Entity entity, boolean mayDamage) {
        if (!(entity instanceof LivingEntity) || entity.getType() == EntityType.FOX
                || entity.getType() == EntityType.BEE)
            return;

        if (spice.impedes())
            entity.makeStuckInBlock(state, STUCK_MULTIPLIER);

        if (!spice.damages() || !mayDamage || level.isClientSide())
            return;

        double dx = Math.abs(entity.getX() - entity.xOld);
        double dz = Math.abs(entity.getZ() - entity.zOld);
        if (dx >= MOVEMENT_THRESHOLD || dz >= MOVEMENT_THRESHOLD)
            entity.hurt(level.damageSources().sweetBerryBush(), 1.0F);
    }
}
