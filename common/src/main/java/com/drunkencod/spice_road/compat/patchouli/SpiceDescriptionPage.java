package com.drunkencod.spice_road.compat.patchouli;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.drunkencod.spice_road.compat.viewer.SpiceDescriptionEntry;
import com.drunkencod.spice_road.compat.viewer.ViewerLayout;
import com.drunkencod.spice_road.registry.ModItems;
import com.drunkencod.spice_road.spice.Spice;

/**
 * Page type {@code spice_road:spice_description}: a Spice's related items and
 * its prose description, as the Spice Description viewer category shows it.
 * <p>
 * JSON: {@code "spice": "<spice id>"}, e.g. {@code "cinnamon"}. The prose comes
 * from {@code spice_road.viewer.spice_description.<id>}; {@code \n} starts a
 * new line.
 */
public class SpiceDescriptionPage extends ViewerEntryPage {

    private String spice;

    private transient Spice resolved;

    @Override
    protected List<ViewerLayout> layouts(Level level, int width) {
        resolved = spice == null ? null : Spice.byId(spice);
        return resolved == null ? List.of() : layoutAll(List.of(new SpiceDescriptionEntry(resolved)), width);
    }

    @Override
    protected List<ItemStack> relevantStacks(Level level) {
        Spice found = spice == null ? null : Spice.byId(spice);
        return found == null ? List.of() : SpiceDescriptionEntry.relatedStacks(found);
    }

    @Override
    protected Component missingText() {
        return Component.translatable("spice_road.guide.unknown_spice", String.valueOf(spice));
    }

    @Override
    protected Component defaultTitle() {
        Item raw = resolved == null ? null : ModItems.byId(resolved.getId());
        return raw == null ? Component.empty() : raw.getDefaultInstance().getHoverName();
    }
}
