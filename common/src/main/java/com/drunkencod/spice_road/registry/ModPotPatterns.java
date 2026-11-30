package com.drunkencod.spice_road.registry;

import org.jetbrains.annotations.Nullable;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.platform.Services;

/**
 * Custom {@link DecoratedPotPattern}s, via {@link Services#REGISTRY}, and which
 * pottery sherd shows which. Vanilla keeps its own item-to-pattern map
 * immutable, so {@code DecoratedPotPatternsMixin} consults {@link #patternOf}
 * first.
 */
public final class ModPotPatterns {

    /**
     * {@code spice_road:spice}, drawn from
     * {@code textures/entity/decorated_pot/spice_pottery_pattern.png}.
     */
    public static final ResourceKey<DecoratedPotPattern> SPICE = Services.REGISTRY.registerDecoratedPotPattern("spice",
            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "spice_pottery_pattern"));

    private ModPotPatterns() {
    }

    /**
     * Never throws, as it runs inside a vanilla method: anything unexpected,
     * such as asking before the sherd is registered, reads as "not ours".
     *
     * @param item Any item.
     * @return The pattern it decorates a pot with, or {@code null} if it isn't
     *         one of this mod's sherds.
     */
    public static @Nullable ResourceKey<DecoratedPotPattern> patternOf(@Nullable Item item) {
        try {
            if (item != null && ModItems.SPICE_POTTERY_SHERD != null && item == ModItems.SPICE_POTTERY_SHERD.get())
                return SPICE;
        } catch (RuntimeException e) {
            // Not registered yet; vanilla's own lookup takes over.
        }
        return null;
    }

    /**
     * No-op other than forcing this class (and therefore its static
     * initializer) to load.
     */
    public static void register() {
    }
}
