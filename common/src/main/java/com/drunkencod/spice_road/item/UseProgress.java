package com.drunkencod.spice_road.item;

import com.drunkencod.spice_road.platform.Services;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * The progress bar shown above the hotbar while a hold-to-use item such as the
 * Soil Analyzer or the Psychrometer works. It is drawn on the client, so its
 * length follows the client config.
 */
public final class UseProgress {

    /** Non-filled segment character. */
    private static final String BAR_SEGMENT_EMPTY = "\u002d"; // -
    /** Filled segment character. */
    private static final String BAR_SEGMENT_FILLED = "\u25a0"; // ■

    private UseProgress() {
    }

    /**
     * Shows the progress bar to the local player. Does nothing on the server and
     * for other players.
     *
     * @param level          Level the item is used in.
     * @param entity         Entity using the item.
     * @param translationKey Key of the message, see
     *                       {@link #message(String, double)}.
     * @param totalTicks     Ticks the whole use takes.
     * @param remainingTicks Ticks left of the use, as passed to
     *                       {@code onUseTick}.
     */
    public static void display(Level level, LivingEntity entity, String translationKey, int totalTicks,
            int remainingTicks) {
        if (!level.isClientSide() || !(entity instanceof Player player))
            return;
        int elapsed = totalTicks - remainingTicks + 1;
        player.displayClientMessage(message(translationKey, elapsed / (double) totalTicks), true);
    }

    /**
     * @param translationKey Key of the message, which takes the bar as its first
     *                       and the percentage as its second argument.
     * @param progress       How far along the use is, from {@code 0.0} to
     *                       {@code 1.0}.
     * @return The bar and percentage shown above the hotbar. The segment that is
     *         currently filling is drawn in a darker green once it is at least
     *         halfway full, so the bar follows the exact progress.
     */
    public static Component message(String translationKey, double progress) {
        int segments = Services.CONFIG.getUseProgressBarLength();
        double clamped = Math.max(0.0, Math.min(1.0, progress));
        double exact = clamped * segments;
        int filled = (int) Math.floor(exact);
        boolean halfFilled = filled < segments && exact - filled >= 0.5;
        int empty = segments - filled - (halfFilled ? 1 : 0);
        MutableComponent bar = Component.literal(BAR_SEGMENT_FILLED.repeat(filled)).withStyle(ChatFormatting.GREEN);
        if (halfFilled)
            bar.append(Component.literal(BAR_SEGMENT_FILLED).withStyle(ChatFormatting.DARK_GREEN));
        bar.append(Component.literal(BAR_SEGMENT_EMPTY.repeat(empty)).withStyle(ChatFormatting.DARK_GRAY));
        int percent = (int) Math.floor(clamped * 100);
        return Component.translatable(translationKey, bar, (percent < 10 ? "0" : "") + percent);
    }
}
