package com.drunkencod.spice_road.client;

import net.minecraft.resources.ResourceLocation;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.platform.Services;

/**
 * A look for the mod's GUIs, picked by the client config. Each theme owns the
 * folder {@code textures/gui/themes/<id>/}, which holds the textures every
 * themed GUI element draws, like {@code background.png} and {@code slot.png}.
 * <p>
 * Adding a theme means adding a constant here, a folder with all of those
 * textures, and its name under {@code spice_road.gui.theme.<id>} in the
 * language file. It then shows up in the client config on its own.
 */
public enum GuiTheme {

    /** The default, vanilla-like look. */
    LIGHT("light", 0xFF404040),
    /** A dark background with light text. */
    DARK("dark", 0xFFE0E0E0),
    DARKER("darker", 0xFFE0E0E0);

    private final String id;
    private final int textColor;

    GuiTheme(String id, int textColor) {
        this.id = id;
        this.textColor = textColor;
    }

    /**
     * @return The theme the client config currently selects.
     */
    public static GuiTheme current() {
        return Services.CONFIG.getGuiTheme();
    }

    /**
     * @return The theme's identifier, which is also the name of its texture
     *         folder, e.g. {@code "light"}.
     */
    public String getId() {
        return id;
    }

    /**
     * @return The translation key of the theme's display name.
     */
    public String getTranslationKey() {
        return Constants.MOD_ID + ".gui.theme." + id;
    }

    /**
     * @return The ARGB color of text drawn directly on the theme's background,
     *         like titles and labels.
     */
    public int getTextColor() {
        return textColor;
    }

    /**
     * @param name The texture's file name without extension, e.g.
     *             {@code "background"}.
     * @return The location of that texture in this theme's folder.
     */
    public ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
                "textures/gui/themes/" + id + "/" + name + ".png");
    }

    /**
     * Returns the translation key rather than the constant's name, because Cloth
     * Config's config screen translates {@code toString()} to label the values of
     * an enum option. The config file itself stores {@link #name()}.
     */
    @Override
    public String toString() {
        return getTranslationKey();
    }
}
