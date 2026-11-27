package com.drunkencod.spice_road.client;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * The item slot texture shared by all of the mod's GUIs, in the variant of the
 * {@link GuiTheme} the client config picks, like {@link GuiBackground}.
 */
public final class GuiSlot {

    private static final Map<GuiTheme, ResourceLocation> TEXTURES = new EnumMap<>(GuiTheme.class);
    /**
     * Width and height of the slot texture, which is a 16 px item area with a 1 px
     * border.
     */
    private static final int TEXTURE_SIZE = 18;
    /** Width of the slot texture's border around the item area. */
    private static final int BORDER = 1;

    static {
        for (GuiTheme theme : GuiTheme.values())
            TEXTURES.put(theme, theme.texture("slot"));
    }

    private GuiSlot() {
    }

    /**
     * Draws a slot around an item area.
     *
     * @param graphics The graphics to draw with.
     * @param x        Left edge of the 16x16 item area, as {@code Slot#x} gives it
     *                 relative to the GUI.
     * @param y        Top edge of the item area.
     */
    public static void draw(GuiGraphics graphics, int x, int y) {
        ResourceLocation texture = TEXTURES.get(GuiTheme.current());
        graphics.blit(texture, x - BORDER, y - BORDER, 0, 0, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
    }
}
