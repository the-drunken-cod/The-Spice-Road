package com.drunkencod.spice_road.tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;
import java.util.function.ToDoubleFunction;

import com.drunkencod.spice_road.platform.Services;
import com.drunkencod.spice_road.spice.FlavorAxis;
import com.drunkencod.spice_road.spice.SpiceProfile;

/**
 * Formats a Spice's Flavor Axis scores as tooltip lines, one per axis, with a
 * bracketed label in the middle and a progress bar extending left (negative)
 * or right (positive) of it:
 *
 * <pre>
 *      [ Spicy ]+++++
 *      [Sweet  ]++-
 *  -+++[Mellow ]
 * </pre>
 *
 * The outermost bar character is a {@link #HALF_BAR_CHAR} for odd multiples of
 * half a {@link #BAR_CHAR}, doubling the bar's resolution.
 * <p>
 * With bars turned off in the config, each line is only the label and, if
 * enabled, the score.
 *
 * Padding is measured in pixels (see {@link #setTextWidthMeasurer}), so the
 * bars line up despite the proportional font and adapt to the current locale.
 * <p>
 * The bars grow from zero when the lines appear (see
 * {@link FlavorTooltipAnimator}), while the numbers are always the final
 * scores and the layout stays sized for them.
 */
public class SpiceFlavorTooltips {

    /**
     * Number of bar characters on either side of the label at a full-scale score.
     */
    public static final int BAR_LENGTH = 8;
    /** Character progress bars are drawn with. */
    public static final String BAR_CHAR = "+";
    /**
     * Outermost bar character, when the score ends halfway through a
     * {@link #BAR_CHAR}.
     */
    public static final String HALF_BAR_CHAR = "-";
    /**
     * Factor scores are multiplied by when shown as a number inside the brackets.
     */
    public static final int VALUE_SCALE = 1;
    /** Color ({@code 0xRRGGBB}) of the label brackets and label separator. */
    public static final int BRACKET_COLOR = 0x777777;
    /** Color ({@code 0xRRGGBB}) of the label and number of an axis whose score is exactly zero. */
    public static final int NEUTRAL_COLOR = 0xAAAAAA;

    /**
     * Fixed-point resolution of the layout math, in units per pixel. Fonts with
     * fractional glyph advances would otherwise accumulate rounding errors per
     * measured piece of text.
     */
    private static final int UNITS_PER_PIXEL = 16;

    /**
     * Measures the exact rendered width of a text. Defaults to its character
     * count, which falls back to plain character padding.
     */
    private static ToDoubleFunction<FormattedText> textWidth = text -> text.getString().length();

    private SpiceFlavorTooltips() {
    }

    /**
     * Sets the function used to measure rendered text widths, typically the
     * client font's {@code getSplitter().stringWidth} method. Must be called
     * from client init.
     *
     * @param measurer Returns the exact, unrounded rendered width of a text, in
     *                 pixels
     */
    public static void setTextWidthMeasurer(ToDoubleFunction<FormattedText> measurer) {
        textWidth = measurer;
    }

    /**
     * @param text The text to measure.
     * @return {@code text}'s rendered width in whole pixels, rounded up, per the
     *         measurer set via {@link #setTextWidthMeasurer}.
     */
    public static int measureWidth(FormattedText text) {
        return (int) Math.ceil(textWidth.applyAsDouble(text));
    }

    /**
     * Formats every {@link FlavorAxis} of a {@link SpiceProfile} as a
     * tooltip line, in {@link FlavorAxis} enum order.
     *
     * @param profile  The Spice Profile to format
     * @param barScale Score magnitude at which a bar is full, e.g. {@code 1}
     *                 for a single spice
     * @return One tooltip line per Flavor Axis
     */
    public static List<Component> formatFlavorAxes(SpiceProfile profile, double barScale) {
        return formatFlavorAxes(profile, barScale, Services.CONFIG.isTooltipAnimated());
    }

    /**
     * Formats every {@link FlavorAxis} of a {@link SpiceProfile} as a
     * tooltip line, in {@link FlavorAxis} enum order.
     *
     * @param profile  The Spice Profile to format
     * @param barScale Score magnitude at which a bar is full, e.g. {@code 1}
     *                 for a single spice
     * @param animated Whether the bars grow from zero (see
     *                 {@link FlavorTooltipAnimator}); pass {@code false} where
     *                 the lines aren't re-formatted every frame
     * @return One tooltip line per Flavor Axis
     */
    public static List<Component> formatFlavorAxes(SpiceProfile profile, double barScale, boolean animated) {
        boolean bothLabels = Services.CONFIG.isTooltipBothAxisLabelsShown();
        boolean showValues = Services.CONFIG.isTooltipAxisValueShown();
        if (!Services.CONFIG.isTooltipBarsShown())
            return formatPlainLines(profile, bothLabels, showValues);
        Padder padder = Padder.measure();

        int labelWidth;
        if (showValues) {
            labelWidth = valueRowsWidth(profile, bothLabels, padder);
        } else {
            // Sized over every label any axis could show, so the layout stays the same
            // across Spices
            List<Integer> labelWidths = new ArrayList<>();
            for (FlavorAxis axis : FlavorAxis.values()) {
                labelWidths.add(width(axisLabel(axis, true, bothLabels)));
                labelWidths.add(width(axisLabel(axis, false, bothLabels)));
            }
            labelWidth = padder.alignedWidth(labelWidths, padder::isSplittable);
        }

        List<Integer> barWidths = new ArrayList<>();
        for (int halfSteps = 0; halfSteps <= BAR_LENGTH * 2; halfSteps++)
            barWidths.add(width(Component.literal(barText(halfSteps, false))));
        int barWidth = padder.alignedWidth(barWidths, padder::isPaddable);

        // Only the bars grow; the layout is sized for the final scores, so it stays put meanwhile
        double progress = animationProgress(profile, barScale, animated);

        List<Component> lines = new ArrayList<>(FlavorAxis.values().length);
        for (FlavorAxis axis : FlavorAxis.values()) {
            double value = profile.get(axis);
            lines.add(formatLine(axis, value, FlavorTooltipAnimator.displayed(value, barScale, progress), barScale,
                    bothLabels, showValues, padder, labelWidth, barWidth));
        }

        return lines;
    }

    /**
     * @param profile  The Spice Profile being shown
     * @param barScale Score magnitude at which a bar is full
     * @param animated Whether the bars grow from zero
     * @return How far along the bar animation is, from {@code 0} to {@code 1};
     *         always {@code 1} if not {@code animated}
     */
    private static double animationProgress(SpiceProfile profile, double barScale, boolean animated) {
        return animated
                ? FlavorTooltipAnimator.progress(profile, barScale, Services.CONFIG.getTooltipAnimationDurationMs(),
                        System.currentTimeMillis())
                : 1D;
    }

    /**
     * Formats every {@link FlavorAxis} as a bare label, without brackets or
     * bar, followed by its score if {@code showValues} is set (e.g.
     * {@code "Spicy: 0.5"}).
     *
     * There is no bar to animate, so the lines never change.
     *
     * @param profile    The Spice Profile to format
     * @param bothLabels Whether to show both pole labels
     * @param showValues Whether to show the scores
     * @return One tooltip line per Flavor Axis
     */
    private static List<Component> formatPlainLines(SpiceProfile profile, boolean bothLabels, boolean showValues) {
        Padder padder = Padder.measure();
        int rowsWidth = showValues ? valueRowsWidth(profile, bothLabels, padder) : 0;
        List<Component> lines = new ArrayList<>(FlavorAxis.values().length);
        for (FlavorAxis axis : FlavorAxis.values()) {
            double value = profile.get(axis);
            boolean positive = value >= 0D;
            MutableComponent line = Component.empty().append(axisLabel(axis, positive, bothLabels, value == 0D));
            if (showValues) {
                line.append(valueSeparator())
                        .append(padder.build(rowsWidth - valueRowWidth(axis, positive, value, bothLabels)))
                        .append(valueNumber(axis, positive, value));
            }
            lines.add(line);
        }
        return lines;
    }

    /**
     * Sized over the shown rows only, since sizing for every possible value would
     * leave most rows with a wide gap. All padding goes between label and number,
     * at least about a space wide.
     *
     * @param profile    The Spice Profile being shown
     * @param bothLabels Whether to show both pole labels
     * @param padder     Builds the padding
     * @return Common width of the label, separator, padding and number of every
     *         value row
     */
    private static int valueRowsWidth(SpiceProfile profile, boolean bothLabels, Padder padder) {
        List<Integer> rowWidths = new ArrayList<>();
        for (FlavorAxis axis : FlavorAxis.values())
            rowWidths.add(valueRowWidth(axis, profile.get(axis) >= 0D, profile.get(axis), bothLabels));
        int minGap = Math.max(1, padder.space() - UNITS_PER_PIXEL);
        return padder.alignedWidth(rowWidths, px -> px >= minGap && padder.isPaddable(px));
    }

    /**
     * Formats a single Flavor Axis score as a tooltip line.
     *
     * @param axis       The Flavor Axis
     * @param value      The final score, which is the number shown and decides
     *                   which pole the line is on
     * @param barValue   Score the bar shows, which may be partway to {@code value}
     * @param barScale   Score magnitude at which the bar is full
     * @param bothLabels Whether to show both pole labels
     * @param showValues Whether to show the scaled value after the label
     * @param padder     Builds the padding
     * @param labelWidth Common width of the space between the brackets
     * @param barWidth   Common width of the space on either side of the brackets, which a bar fills
     * @return The formatted tooltip line
     */
    private static Component formatLine(FlavorAxis axis, double value, double barValue, double barScale,
            boolean bothLabels, boolean showValues, Padder padder, int labelWidth, int barWidth) {
        boolean positive = value >= 0D;
        // Exactly 0 shows an empty bar, any other score shows at least a half step
        int halfSteps = barValue == 0D ? 0
                : Math.max(1, (int) Math.round(Math.min(Math.abs(barValue) / barScale, 1D) * BAR_LENGTH * 2));
        Component bar = Component.literal(barText(halfSteps, positive)).withColor(axis.getColor(positive));
        Component leftBar = positive ? Component.empty() : bar;

        MutableComponent label = axisLabel(axis, positive, bothLabels, value == 0D);
        MutableComponent line = Component.empty()
                .append(padder.build(barWidth - width(leftBar)))
                .append(leftBar)
                .append(Component.literal("[").withColor(BRACKET_COLOR));
        if (showValues) {
            line.append(label)
                    .append(valueSeparator())
                    .append(padder.build(labelWidth - valueRowWidth(axis, positive, value, bothLabels)))
                    .append(valueNumber(axis, positive, value));
        } else {
            int labelPadding = labelWidth - width(label);
            int labelPaddingLeft = padder.split(labelPadding);
            line.append(padder.build(labelPaddingLeft))
                    .append(label)
                    .append(padder.build(labelPadding - labelPaddingLeft));
        }
        line.append(Component.literal("]").withColor(BRACKET_COLOR));
        // Padded on the bar's side too, so every line is equally wide and the block stays centered
        Component rightBar = positive ? bar : Component.empty();
        line.append(rightBar).append(padder.build(barWidth - width(rightBar)));
        return line;
    }

    /**
     * @param axis       The Flavor Axis
     * @param positive   Which pole the row is on
     * @param value      Score
     * @param bothLabels Whether to show both pole labels
     * @return Width of a value row's label, separator and number, without
     *         the padding between them
     */
    private static int valueRowWidth(FlavorAxis axis, boolean positive, double value, boolean bothLabels) {
        return width(axisLabel(axis, positive, bothLabels, value == 0D)) + width(valueSeparator())
                + width(valueNumber(axis, positive, value));
    }

    /** @return The separator between a label and its value, {@code ":"} */
    private static Component valueSeparator() {
        return Component.literal(":").withColor(BRACKET_COLOR);
    }

    /**
     * @param axis     The Flavor Axis
     * @param positive Which pole's color is used
     * @param value    Score
     * @return The score multiplied by {@link #VALUE_SCALE}, e.g. {@code "0.5"}
     */
    private static Component valueNumber(FlavorAxis axis, boolean positive, double value) {
        double scale = Math.pow(10, 2);
        double roundedVal = Math.round(value * scale) / scale;

        return Component.literal(String.valueOf(roundedVal))
                .withColor(value == 0D ? NEUTRAL_COLOR : axis.getColor(positive));
    }

    /**
     * @param halfSteps Bar length, in halves of a {@link #BAR_CHAR}
     * @param positive  Whether the bar extends to the right, putting its
     *                  outermost character last instead of first
     * @return The bar's text, ending in a {@link #HALF_BAR_CHAR} on odd
     *         {@code halfSteps}
     */
    private static String barText(int halfSteps, boolean positive) {
        String full = BAR_CHAR.repeat(halfSteps / 2);
        if (halfSteps % 2 == 0)
            return full;
        return positive ? full + HALF_BAR_CHAR : HALF_BAR_CHAR + full;
    }

    /**
     * Builds the colored display label of a {@link FlavorAxis}, e.g.
     * {@code SWEET_BITTER} -> {@code "Sweet"}, or {@code "Sweet / Bitter"}
     * with the pole matching {@code positive} in bold and underlined.
     *
     * @param axis       The Flavor Axis
     * @param positive   Which pole the value is on
     * @param bothLabels Whether to show both pole labels
     * @return The display label
     */
    public static MutableComponent axisLabel(FlavorAxis axis, boolean positive, boolean bothLabels) {
        return axisLabel(axis, positive, bothLabels, false);
    }

    /**
     * Like {@link #axisLabel(FlavorAxis, boolean, boolean)}, but optionally in
     * {@link #NEUTRAL_COLOR} instead of the poles' colors.
     *
     * @param axis       The Flavor Axis
     * @param positive   Which pole the value is on
     * @param bothLabels Whether to show both pole labels
     * @param neutral    Whether the axis' score is zero, so it favors no pole
     * @return The display label
     */
    private static MutableComponent axisLabel(FlavorAxis axis, boolean positive, boolean bothLabels,
            boolean neutral) {
        if (!bothLabels)
            return poleLabel(axis, positive, neutral);
        MutableComponent negativeLabel = poleLabel(axis, false, neutral);
        MutableComponent positiveLabel = poleLabel(axis, true, neutral);
        (positive ? positiveLabel : negativeLabel).withStyle(ChatFormatting.BOLD, ChatFormatting.UNDERLINE);
        return Component.empty()
                .append(negativeLabel)
                .append(Component.literal(" / ").withColor(BRACKET_COLOR))
                .append(positiveLabel);
    }

    /**
     * @param axis     The Flavor Axis
     * @param positive Which pole to label
     * @param neutral  Whether to use {@link #NEUTRAL_COLOR} instead of the pole's color
     * @return The pole's translated name, in the pole's color
     */
    private static MutableComponent poleLabel(FlavorAxis axis, boolean positive, boolean neutral) {
        return Component.translatable(positive ? axis.positiveTranslationKey() : axis.negativeTranslationKey())
                .withColor(neutral ? NEUTRAL_COLOR : axis.getColor(positive));
    }

    /**
     * @param text The text to measure.
     * @return {@code text}'s rendered width, in {@link #UNITS_PER_PIXEL}ths of a
     *         pixel
     */
    private static int width(FormattedText text) {
        return (int) Math.round(textWidth.applyAsDouble(text) * UNITS_PER_PIXEL);
    }

    /**
     * Builds invisible padding of exact pixel widths from regular and bold
     * spaces, since bold glyphs are wider and give a second step size. All
     * widths are in {@link SpiceFlavorTooltips#UNITS_PER_PIXEL}ths of a pixel.
     *
     * @param space     Width of a regular space
     * @param boldSpace Width of a bold space
     */
    private record Padder(int space, int boldSpace) {

        /** @return A padder using the current text width measurer. */
        static Padder measure() {
            return new Padder(width(Component.literal(" ")),
                    width(Component.literal(" ").withStyle(ChatFormatting.BOLD)));
        }

        /**
         * @return The smallest width of at least the largest of {@code widths},
         *         for which {@code fits} accepts the padding each of them needs,
         *         or just the largest width if none is found
         */
        int alignedWidth(List<Integer> widths, IntPredicate fits) {
            int max = widths.stream().mapToInt(Integer::intValue).max().orElse(0);
            // Any padding beyond this is always expressible as a sum of both step sizes
            int step = gcd(this.space, this.boldSpace);
            int limit = step == 0 ? max : max + this.space / step * this.boldSpace;
            for (int candidate = max; candidate <= limit; candidate++) {
                int target = candidate;
                if (widths.stream().allMatch(w -> fits.test(target - w)))
                    return candidate;
            }
            return max;
        }

        /** @return Whether exactly {@code px} pixels of padding can be built. */
        boolean isPaddable(int px) {
            return this.boldSpaceCount(px) >= 0;
        }

        /**
         * @return Whether {@code px} pixels of padding can be split into two paddable
         *         shares.
         */
        boolean isSplittable(int px) {
            int left = this.split(px);
            return this.isPaddable(left) && this.isPaddable(px - left);
        }

        /**
         * @return The left share of {@code px} pixels of padding, as close to
         *         half as possible while leaving both shares paddable
         */
        int split(int px) {
            int half = px / 2;
            for (int offset = 0; offset <= half; offset++) {
                if (this.isPaddable(half - offset) && this.isPaddable(px - half + offset))
                    return half - offset;
                if (this.isPaddable(half + offset) && this.isPaddable(px - half - offset))
                    return half + offset;
            }
            return half;
        }

        /**
         * @return How many bold spaces make up exactly {@code px} pixels
         *         together with regular spaces, or {@code -1} if impossible
         */
        int boldSpaceCount(int px) {
            if (px < 0 || this.space <= 0 || this.boldSpace <= 0)
                return -1;
            // The remainders repeat after at most `space` bold spaces
            for (int bold = 0; bold < this.space && bold * this.boldSpace <= px; bold++) {
                if ((px - bold * this.boldSpace) % this.space == 0)
                    return bold;
            }
            return -1;
        }

        /**
         * @return How many bold spaces leave the least padding unfilled when
         *         completed with regular spaces, preferring fewer on a tie
         */
        private int closestBoldSpaceCount(int px) {
            int best = 0;
            int bestRest = Integer.MAX_VALUE;
            for (int bold = 0; bold < this.space && bold * this.boldSpace <= px; bold++) {
                int rest = (px - bold * this.boldSpace) % this.space;
                if (rest < bestRest) {
                    best = bold;
                    bestRest = rest;
                }
            }
            return best;
        }

        /** @return The greatest common divisor of {@code a} and {@code b}. */
        private static int gcd(int a, int b) {
            return b == 0 ? a : gcd(b, a % b);
        }

        /**
         * @return Invisible padding of {@code px} pixels, or as close as
         *         possible below that if it can't be built exactly
         */
        Component build(int px) {
            if (px <= 0 || this.space <= 0)
                return Component.empty();
            int exactBold = this.boldSpaceCount(px);
            int bold = exactBold >= 0 ? exactBold : this.boldSpace > 0 ? this.closestBoldSpaceCount(px) : 0;
            int regular = (px - bold * this.boldSpace) / this.space;
            return Component.empty()
                    .append(" ".repeat(regular))
                    .append(Component.literal(" ".repeat(bold)).withStyle(ChatFormatting.BOLD));
        }
    }
}
