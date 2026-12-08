package com.drunkencod.spice_road.compat.viewer.layout;

import com.drunkencod.spice_road.compat.viewer.ViewerDrawing;
import com.drunkencod.spice_road.compat.viewer.ViewerLayout;
import com.drunkencod.spice_road.compat.viewer.ViewerText;

/**
 * The pixel layout of a Spice's description, shared by the Spice Description
 * viewer category and the Flavor Folio's {@code spice_description} page.
 * Coordinates are relative to the entry's top-left corner.
 */
public final class SpiceDescriptionLayout {

    // #region Size

    /** Width of the viewer category. */
    public static final int WIDTH = 160;
    /** Height of the viewer category, sized for {@link #MAX_LINES}. */
    public static final int HEIGHT = 140;

    // #region Header row

    /** Top edge of the related-item slots. */
    public static final int HEADER_Y = 0;
    /** Gap between consecutive slots in the header row. */
    public static final int SLOT_GAP = 2;

    // #region Text panel

    /** Left edge of the panel's content, and the gap to its right edge. */
    public static final int PANEL_X = ViewerDrawing.PANEL_BORDER;
    /** Gap between the header row and the panel's border. */
    public static final int PANEL_GAP = 2;
    /** Top edge of the panel's content. */
    public static final int PANEL_Y = HEADER_Y + ViewerLayout.SLOT_SIZE + PANEL_GAP + ViewerDrawing.PANEL_BORDER;
    /** Most description lines drawn in the panel. */
    public static final int MAX_LINES = 10;
    /** Height of the panel's content area. */
    public static final int PANEL_HEIGHT = MAX_LINES * ViewerText.LINE_HEIGHT - 1;

    private SpiceDescriptionLayout() {
    }

    /**
     * @param index Slot index in the header row, starting at 0.
     * @return Left edge of that slot.
     */
    public static int slotX(int index) {
        return index * (ViewerLayout.SLOT_SIZE + SLOT_GAP);
    }
}
