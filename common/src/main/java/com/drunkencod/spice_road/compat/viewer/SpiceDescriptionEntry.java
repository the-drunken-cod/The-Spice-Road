package com.drunkencod.spice_road.compat.viewer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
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
import com.drunkencod.spice_road.spice.SpiceProfileRegistry;
import com.drunkencod.spice_road.tooltip.SpiceFlavorTooltips;

/**
 * An entry of {@link ViewerCategory#SPICE_DESCRIPTION}: related items and the
 * prose from {@code spice_road.viewer.spice_description.<id>}.
 */
public sealed interface SpiceDescriptionEntry extends ViewerEntry {

    /**
     * @return One entry per Spice that has a raw item, then one per Spice Item
     *         that isn't already shown under a Spice (e.g. sugar), in ID order.
     */
    static List<SpiceDescriptionEntry> all() {
        List<SpiceDescriptionEntry> entries = new ArrayList<>();
        for (Spice spice : Spice.values()) {
            if (ModItems.byId(spice.getId()) != null)
                entries.add(new OfSpice(spice));
        }
        SpiceProfileRegistry.getAll().keySet().stream()
                .filter(item -> !isSpiceOwned(item))
                .sorted(Comparator.comparing(item -> BuiltInRegistries.ITEM.getKey(item).toString()))
                .forEach(item -> entries.add(new OfItem(item)));
        return entries;
    }

    /**
     * Resolves a Flavor Folio {@code spice} field: a Spice id ({@code cinnamon}),
     * an item id ({@code minecraft:sugar}), or a bare path that matches a Spice
     * Item ({@code sugar}).
     *
     * @param id The field value.
     * @return The matching entry, or {@code null} if nothing resolves.
     */
    static @Nullable SpiceDescriptionEntry resolve(@Nullable String id) {
        if (id == null || id.isBlank())
            return null;
        Spice spice = Spice.byId(id);
        if (spice != null && ModItems.byId(spice.getId()) != null)
            return new OfSpice(spice);
        Item item = resolveItem(id);
        if (item != null && SpiceProfileRegistry.getDefault(item).isPresent())
            return new OfItem(item);
        return null;
    }

    /**
     * @param spice The Spice.
     * @return Its planting item, raw item and Processed Spices, in that order.
     */
    static List<ItemStack> relatedStacks(Spice spice) {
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
     *         lookup for {@code item} (planting, raw or processed of a Spice,
     *         or a standalone Spice Item such as sugar).
     */
    static boolean ownsLookup(Item item) {
        if (isSpiceOwned(item))
            return true;
        return SpiceProfileRegistry.getDefault(item).isPresent();
    }

    /**
     * @param item An item.
     * @return Whether {@code item} is planting, raw or processed of any Spice.
     */
    static boolean isSpiceOwned(Item item) {
        for (Spice spice : Spice.values()) {
            for (ItemStack stack : relatedStacks(spice)) {
                if (stack.is(item))
                    return true;
            }
        }
        return false;
    }

    /** @return The related items shown above the description. */
    List<ItemStack> relatedStacks();

    /** @return The translation key of this entry's description. */
    String descriptionKey();

    /** @return The title drawn on a Flavor Folio page when none is set. */
    Component title();

    @Override
    default ViewerCategory category() {
        return ViewerCategory.SPICE_DESCRIPTION;
    }

    @Override
    default ViewerLayout layout(HolderLookup.Provider registries, int width) {
        ViewerLayout.Builder layout = ViewerLayout.builder();
        List<ItemStack> stacks = relatedStacks();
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

    /**
     * @param id A Spice id, item id, or bare item path.
     * @return The matching item, or {@code null}.
     */
    private static @Nullable Item resolveItem(String id) {
        ResourceLocation parsed = ResourceLocation.tryParse(id);
        if (parsed != null)
            return BuiltInRegistries.ITEM.getOptional(parsed).orElse(null);
        Item mod = BuiltInRegistries.ITEM
                .getOptional(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, id)).orElse(null);
        if (mod != null && SpiceProfileRegistry.getDefault(mod).isPresent())
            return mod;
        Item vanilla = BuiltInRegistries.ITEM
                .getOptional(ResourceLocation.fromNamespaceAndPath("minecraft", id)).orElse(null);
        if (vanilla != null && SpiceProfileRegistry.getDefault(vanilla).isPresent())
            return vanilla;
        return mod != null ? mod : vanilla;
    }

    /**
     * A planted Spice and its processed forms.
     *
     * @param spice The Spice.
     */
    record OfSpice(Spice spice) implements SpiceDescriptionEntry {

        @Override
        public ResourceLocation id() {
            return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "/spice_description/" + spice.getId());
        }

        @Override
        public List<ItemStack> relatedStacks() {
            return SpiceDescriptionEntry.relatedStacks(spice);
        }

        @Override
        public String descriptionKey() {
            return ViewerText.KEY + "spice_description." + spice.getId();
        }

        @Override
        public Component title() {
            Item raw = ModItems.byId(spice.getId());
            return raw == null ? Component.empty() : raw.getDefaultInstance().getHoverName();
        }
    }

    /**
     * A Spice Item that isn't one of this mod's Spices (e.g. sugar).
     *
     * @param item The Spice Item.
     */
    record OfItem(Item item) implements SpiceDescriptionEntry {

        @Override
        public ResourceLocation id() {
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
            return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
                    "/spice_description/item/" + itemId.getNamespace() + "/" + itemId.getPath());
        }

        @Override
        public List<ItemStack> relatedStacks() {
            return List.of(item.getDefaultInstance());
        }

        @Override
        public String descriptionKey() {
            return ViewerText.KEY + "spice_description." + BuiltInRegistries.ITEM.getKey(item).getPath();
        }

        @Override
        public Component title() {
            return item.getDefaultInstance().getHoverName();
        }
    }
}
