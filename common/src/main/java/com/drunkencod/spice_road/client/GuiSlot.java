package com.drunkencod.spice_road.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.platform.Services;

/**
 * The item slot texture shared by all of the mod's GUIs, in a light and a dark
 * variant picked by the client config like {@link GuiBackground}.
 */
public final class GuiSlot {

    private static final ResourceLocation LIGHT = texture("slot");
    private static final ResourceLocation DARK = texture("slot_dark");
    /** Width and height of the slot texture, which is a 16 px item area with a 1 px border. */
    private static final int TEXTURE_SIZE = 18;
    /** Width of the slot texture's border around the item area. */
    private static final int BORDER = 1;

    private GuiSlot() {
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/gui/spice_grinder/" + name + ".png");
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
        ResourceLocation texture = Services.CONFIG.isDarkMode() ? DARK : LIGHT;
        graphics.blit(texture, x - BORDER, y - BORDER, 0, 0, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
    }
}
