/*
 * Copyright © 2026. Released under GPL V3 or later.
 */

package uk.co.yahoo.p1rpp.secondsclock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Converts advanced-format lines into text rows and optional analog rows. */
final class AnalogFormatRenderer {
    static final class Part {
        final boolean analog;
        final String pattern;
        final List<DateCommandFormat.PatternRange> timeRanges;

        private Part(boolean analog, String pattern,
                     List<DateCommandFormat.PatternRange> timeRanges) {
            this.analog = analog;
            this.pattern = pattern;
            this.timeRanges = timeRanges;
        }

        static Part analog() {
            return new Part(true, "", new ArrayList<DateCommandFormat.PatternRange>());
        }

        static Part text(String pattern,
                         List<DateCommandFormat.PatternRange> timeRanges) {
            return new Part(false, pattern, timeRanges);
        }
    }

    static final class Line {
        final List<Part> parts;
        final boolean emphasized;
        final boolean randomColor;
        final int lineIndex;
        final AnalogFormat.Hands hands;
        final int widgetLinePriority;

        Line(List<Part> parts, boolean emphasized, boolean randomColor,
             int lineIndex, AnalogFormat.Hands hands, int widgetLinePriority) {
            this.parts = parts;
            this.emphasized = emphasized;
            this.randomColor = randomColor;
            this.lineIndex = lineIndex;
            this.hands = hands;
            this.widgetLinePriority = widgetLinePriority;
        }

        String textPattern() {
            return parts.isEmpty() ? "" : parts.get(0).pattern;
        }
    }

    static final class Result {
        final List<Line> lines;
        final boolean hasAnalog;
        final boolean hasSecondHand;

        Result(List<Line> lines, boolean hasAnalog, boolean hasSecondHand) {
            this.lines = lines;
            this.hasAnalog = hasAnalog;
            this.hasSecondHand = hasSecondHand;
        }

        boolean usesUniformTextLayout() {
            if (hasAnalog) return false;
            for (Line line : lines) {
                if (line.emphasized || line.widgetLinePriority != 0) return false;
            }
            return true;
        }

        String multilineTextPattern() {
            List<String> patterns = new ArrayList<>(lines.size());
            for (Line line : lines) patterns.add(line.textPattern());
            return String.join("\n", patterns);
        }
    }

    private AnalogFormatRenderer() {}

    static Result render(String format, Long nextAlarmTime,
                         boolean emphasizeMarkers) {
        List<FormatLineSplit.Line> formatLines = FormatLineSplit.splitLines(
                format, emphasizeMarkers);
        return renderLines(formatLines, nextAlarmTime);
    }

    static Result renderWidget(String format, Long nextAlarmTime, boolean preferTextStyleEmoji) {
        if (format != null && preferTextStyleEmoji) {
            format = TextStyleEmoji.preferTextPresentation(format);
        }
        return renderLines(FormatLineSplit.splitLines(format, true), nextAlarmTime, true);
    }

    static Result renderLines(List<FormatLineSplit.Line> formatLines,
                              Long nextAlarmTime) {
        return renderLines(formatLines, nextAlarmTime, false);
    }

    private static Result renderLines(List<FormatLineSplit.Line> formatLines,
                                      Long nextAlarmTime, boolean parseWidgetLinePriority) {
        List<Line> lines = new ArrayList<>();
        boolean hasAnalog = false;
        boolean hasSecondHand = false;
        int lineIndex = 0;
        for (FormatLineSplit.Line formatLine : formatLines) {
            int currentLineIndex = lineIndex++;
            AnalogFormat.Hands hands =
                    AnalogFormat.handsForClockLine(
                            formatLine.format, nextAlarmTime);
            if (hands != null) {
                lines.add(new Line(Collections.singletonList(Part.analog()),
                        formatLine.emphasized, formatLine.randomColor,
                        currentLineIndex, hands, 0));
                hasAnalog = true;
                hasSecondHand |= hands.second;
                continue;
            }

            DateCommandFormat.FormattedPattern converted =
                    DateCommandFormat.toTextClockPatternWithTimeRanges(
                            formatLine.format, nextAlarmTime, parseWidgetLinePriority);
            if (converted.pattern.isEmpty() && formatLine.format.contains("%<")) {
                continue;
            }
            List<Part> parts = new ArrayList<>();
            if (!converted.pattern.isEmpty()) {
                parts.add(Part.text(converted.pattern, converted.timeRanges));
            }
            lines.add(new Line(
                    parts, formatLine.emphasized, formatLine.randomColor,
                    currentLineIndex, null, converted.widgetLinePriority));
        }
        return new Result(lines, hasAnalog, hasSecondHand);
    }
}
