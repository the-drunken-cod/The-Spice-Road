package com.drunkencod.spice_road.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * The progress bar shown above the hotbar while a hold-to-use item such as the
 * Soil Analyzer or the Psychrometer works.
 */
public final class UseProgress {

    /** Segments of the progress bar. */
    private static final int BAR_SEGMENTS = 8;
    /** Ticks between two progress bar updates. */
    private static final int UPDATE_INTERVAL_TICKS = 2;

    /** Non-filled segment character. */
    private static final String BAR_SEGMENT_EMPTY = "\u002d"; // -
    /** Filled segment character. */
    private static final String BAR_SEGMENT_FILLED = "\u25a0"; // ■

    private UseProgress() {
    }

    /**
     * @param elapsedTicks Ticks the item has been used for, starting at {@code 1}.
     * @return Whether the bar should be redrawn on this tick: on the first one and
     *         then at a fixed interval.
     */
    public static boolean isUpdateTick(int elapsedTicks) {
        return elapsedTicks == 1 || elapsedTicks % UPDATE_INTERVAL_TICKS == 0;
    }

    /**
     * @param translationKey Key of the message, which takes the bar as its first
     *                       and the percentage as its second argument.
     * @param progress       How far along the use is, from {@code 0.0} to
     *                       {@code 1.0}.
     * @return The bar and percentage shown above the hotbar.
     */
    public static Component message(String translationKey, double progress) {
        double clamped = Math.max(0.0, Math.min(1.0, progress));
        int filled = (int) Math.floor(clamped * BAR_SEGMENTS);
        MutableComponent bar = Component.literal(BAR_SEGMENT_FILLED.repeat(filled)).withStyle(ChatFormatting.GREEN)
                .append(Component.literal(BAR_SEGMENT_EMPTY.repeat(BAR_SEGMENTS - filled))
                        .withStyle(ChatFormatting.DARK_GRAY));
        int percent = (int) Math.floor(clamped * 100);
        return Component.translatable(translationKey, bar, (percent < 10 ? "0" : "") + percent);
    }
}
