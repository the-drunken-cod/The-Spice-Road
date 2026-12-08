package com.drunkencod.spice_road.compat.viewer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.compat.viewer.layout.SpiceDescriptionLayout;
import com.drunkencod.spice_road.registry.ModItems;
import com.drunkencod.spice_road.spice.ProcessedSpice;
import com.drunkencod.spice_road.spice.Spice;
import com.drunkencod.spice_road.tooltip.SpiceFlavorTooltips;

/**
 * An entry of {@link ViewerCategory#SPICE_DESCRIPTION}: a Spice's related
 * items and its prose description from a translation string.
 *
 * @param spice The Spice.
 */
public record SpiceDescriptionEntry(Spice spice) implements ViewerEntry {

    /**
     * @return One entry per Spice that has a raw item, in enum order.
     */
    public static List<SpiceDescriptionEntry> all() {
        return Arrays.stream(Spice.values())
                .filter(spice -> ModItems.byId(spice.getId()) != null)
                .map(SpiceDescriptionEntry::new)
                .toList();
    }

    /**
     * @param spice The Spice.
     * @return Its planting item, raw item and Processed Spices, in that order.
     */
    public static List<ItemStack> relatedStacks(Spice spice) {
        List<ItemStack> stacks = new ArrayList<>();
        Item planting = SpiceOriginEntry.plantingItem(spice);
        if (planting != null)
            stacks.add(planting.getDefaultInstance());
        Item raw = ModItems.byId(spice.getId());
        if (raw != null)
            stacks.add(raw.getDefaultInstance());
        for (ProcessedSpice processed : ProcessedSpice.bySource(spice)) {
            Item item = processed.getItem();
            if (item != null)
                stacks.add(item.getDefaultInstance());
        }
        return stacks;
    }

    /**
     * @param item An item.
     * @return Whether a Spice Description / Origin Folio entry owns Patchouli
     *         lookup for {@code item} (planting, raw or processed of a Spice).
     */
    public static boolean ownsLookup(Item item) {
        for (Spice spice : Spice.values()) {
            for (ItemStack stack : relatedStacks(spice)) {
                if (stack.is(item))
                    return true;
            }
        }
        return false;
    }

    /** @return The translation key of this Spice's description. */
    public String descriptionKey() {
        return ViewerText.KEY + "spice_description." + spice.getId();
    }

    @Override
    public ViewerCategory category() {
        return ViewerCategory.SPICE_DESCRIPTION;
    }

    @Override
    public ResourceLocation id() {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "/spice_description/" + spice.getId());
    }

    @Override
    public ViewerLayout layout(HolderLookup.Provider registries, int width) {
        ViewerLayout.Builder layout = ViewerLayout.builder();
        List<ItemStack> stacks = relatedStacks(spice);
        for (int i = 0; i < stacks.size(); i++)
            layout.slot(ViewerLayout.Role.BOTH, SpiceDescriptionLayout.slotX(i), SpiceDescriptionLayout.HEADER_Y,
                    List.of(stacks.get(i)), List.of());

        int x = SpiceDescriptionLayout.PANEL_X;
        int y = SpiceDescriptionLayout.PANEL_Y;
        int panelWidth = width - 2 * SpiceDescriptionLayout.PANEL_X;
        List<Component> lines = descriptionLines(panelWidth);
        layout.panel(x, y, panelWidth, SpiceDescriptionLayout.PANEL_HEIGHT);
        for (int i = 0; i < lines.size(); i++) {
            int lineY = y + i * ViewerText.LINE_HEIGHT;
            layout.text(lines.get(i), x, lineY, ViewerText.PANEL_TEXT_COLOR, true, panelWidth, 1F);
        }
        return layout.build();
    }

    /**
     * @param maxWidth Width each line may span, in pixels.
     * @return The description split on {@code \n} and word-wrapped to
     *         {@code maxWidth}, capped at {@link SpiceDescriptionLayout#MAX_LINES}.
     */
    private List<Component> descriptionLines(int maxWidth) {
        String key = descriptionKey();
        Language language = Language.getInstance();
        if (!language.has(key))
            return List.of(ViewerText.translatable("spice_description.missing")
                    .withStyle(ChatFormatting.GRAY));
        String text = language.getOrDefault(key);
        if (text.isBlank())
            return List.of(ViewerText.translatable("spice_description.missing")
                    .withStyle(ChatFormatting.GRAY));

        List<Component> lines = new ArrayList<>();
        for (String paragraph : text.split("\n", -1)) {
            if (paragraph.isEmpty()) {
                if (lines.size() < SpiceDescriptionLayout.MAX_LINES)
                    lines.add(Component.empty());
                continue;
            }
            lines.addAll(wrapWords(paragraph, maxWidth));
            if (lines.size() >= SpiceDescriptionLayout.MAX_LINES)
                break;
        }
        if (lines.size() > SpiceDescriptionLayout.MAX_LINES)
            return lines.subList(0, SpiceDescriptionLayout.MAX_LINES);
        return lines;
    }

    /**
     * @param paragraph A single paragraph with no line breaks.
     * @param maxWidth  Width each line may span, in pixels.
     * @return The paragraph word-wrapped into lines of at most {@code maxWidth}.
     */
    private static List<Component> wrapWords(String paragraph, int maxWidth) {
        List<Component> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : paragraph.split(" ", -1)) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && SpiceFlavorTooltips.measureWidth(Component.literal(candidate)) > maxWidth) {
                lines.add(Component.literal(line.toString()));
                if (lines.size() >= SpiceDescriptionLayout.MAX_LINES)
                    return lines;
                line.setLength(0);
                line.append(word);
            } else {
                line.setLength(0);
                line.append(candidate);
            }
        }
        if (!line.isEmpty() && lines.size() < SpiceDescriptionLayout.MAX_LINES)
            lines.add(Component.literal(line.toString()));
        return lines;
    }
}
