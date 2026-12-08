package com.drunkencod.spice_road.compat.patchouli;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.drunkencod.spice_road.compat.viewer.SpiceDescriptionEntry;
import com.drunkencod.spice_road.compat.viewer.ViewerLayout;

/**
 * Page type {@code spice_road:spice_description}: related items and the prose
 * description, as the Spice Description viewer category shows it.
 * <p>
 * JSON: {@code "spice": "<id>"}, a Spice id (e.g. {@code cinnamon}), an item
 * id (e.g. {@code minecraft:sugar}), or a bare path of a Spice Item
 * (e.g. {@code sugar}). The prose comes from
 * {@code spice_road.viewer.spice_description.<id>}; {@code \n} starts a new
 * line. Standalone Spice Items use the item path as {@code <id>}.
 */
public class SpiceDescriptionPage extends ViewerEntryPage {

    private String spice;

    private transient SpiceDescriptionEntry resolved;

    @Override
    protected List<ViewerLayout> layouts(Level level, int width) {
        resolved = SpiceDescriptionEntry.resolve(spice);
        return resolved == null ? List.of() : layoutAll(List.of(resolved), width);
    }

    @Override
    protected List<ItemStack> relevantStacks(Level level) {
        SpiceDescriptionEntry found = SpiceDescriptionEntry.resolve(spice);
        return found == null ? List.of() : found.relatedStacks();
    }

    @Override
    protected Component missingText() {
        return Component.translatable("spice_road.guide.unknown_spice", String.valueOf(spice));
    }

    @Override
    protected Component defaultTitle() {
        return resolved == null ? Component.empty() : resolved.title();
    }
}
