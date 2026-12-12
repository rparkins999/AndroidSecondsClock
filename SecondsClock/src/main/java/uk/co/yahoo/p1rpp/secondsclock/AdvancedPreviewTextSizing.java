package uk.co.yahoo.p1rpp.secondsclock;

/** Sizes advanced-format text rows to the space available in their frame. */
final class AdvancedPreviewTextSizing {
    private static final float MAX_ANALOG_CONTENT_HEIGHT_TO_WIDTH_RATIO = 2.0F;
    private static final float MAX_TEXT_CONTENT_HEIGHT_TO_WIDTH_RATIO = 1.0F;
    private static final int[] PRIORITY_ROW_LAYOUTS = {
            R.layout.widget_priority_row_1, R.layout.widget_priority_row_2,
            R.layout.widget_priority_row_3, R.layout.widget_priority_row_4,
            R.layout.widget_priority_row_5, R.layout.widget_priority_row_6,
            R.layout.widget_priority_row_7, R.layout.widget_priority_row_8,
            R.layout.widget_priority_row_9
    };

    private AdvancedPreviewTextSizing() {}

    static float rowWeight(
            boolean analog, boolean emphasized,
            boolean formatHasAnalog) {
        if (analog) return 2.5F;
        if (emphasized) return formatHasAnalog ? 1.6F : 1.2F;
        return 0.5F;
    }

    static int priorityRowLayout(int priority) {
        return PRIORITY_ROW_LAYOUTS[priority - 1];
    }

    static float totalWeight(AnalogFormatRenderer.Result rendered) {
        float weight = 0.0F;
        for (AnalogFormatRenderer.Line line : rendered.lines) {
            // Match the priority row layouts: %5 has the ordinary text row's weight.
            weight += line.widgetLinePriority != 0
                    ? line.widgetLinePriority / 10.0F
                    : rowWeight(line.hands != null, line.emphasized, rendered.hasAnalog);
        }
        return weight > 0.0F ? weight : 1.0F;
    }

    static int textRowLayout(boolean emphasized, boolean hasAnalog, boolean isFirstRow) {
        if (!emphasized) return R.layout.widget_format_text_block_compact;
        if (!hasAnalog) return R.layout.widget_format_text_line_emphasized_compact;
        return isFirstRow ? R.layout.widget_format_text_line_emphasized_centered
                : R.layout.widget_format_text_line_emphasized;
    }

    /** Keeps excess height split evenly above and below compact content. */
    static float layoutWeightSum(
            float totalWeight, float widthPx, float heightPx,
            boolean formatHasAnalog) {
        if (totalWeight <= 0.0F
                || widthPx <= 0.0F || heightPx <= 0.0F) {
            return totalWeight;
        }
        float contentHeight = contentHeightPx(
                widthPx, heightPx, formatHasAnalog);
        float topOffset = (heightPx - contentHeight) / 2.0F;
        float rowAreaHeight = heightPx - topOffset;
        return totalWeight * rowAreaHeight / contentHeight;
    }

    static float topOffsetPx(
            float widthPx, float heightPx,
            boolean formatHasAnalog) {
        float contentHeight = contentHeightPx(
                widthPx, heightPx, formatHasAnalog);
        return Math.max(0.0F, (heightPx - contentHeight) / 2.0F);
    }

    private static float contentHeightPx(
            float widthPx, float heightPx,
            boolean formatHasAnalog) {
        if (widthPx <= 0.0F || heightPx <= 0.0F) {
            return heightPx;
        }
        float maxContentRatio = formatHasAnalog
                ? MAX_ANALOG_CONTENT_HEIGHT_TO_WIDTH_RATIO
                : MAX_TEXT_CONTENT_HEIGHT_TO_WIDTH_RATIO;
        return Math.min(heightPx, widthPx * maxContentRatio);
    }

}
