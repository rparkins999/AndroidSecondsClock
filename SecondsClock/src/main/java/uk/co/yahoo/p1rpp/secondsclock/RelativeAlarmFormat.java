/*
 * Copyright © 2026. Released under GPL V3 or later.
 */

package uk.co.yahoo.p1rpp.secondsclock;

import android.content.Context;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class RelativeAlarmFormat {
    static final String PREFERENCE = "relativeAlarmDay";
    private static final Pattern BLOCK_START = Pattern.compile("%%|%<");
    private static final Pattern TOKEN = Pattern.compile("%%|%([!+~|vV])");

    private RelativeAlarmFormat() {}

    static char day(Long alarm, long now, ZoneId zone) {
        if (alarm == null) return '|';
        LocalDate today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate();
        LocalDate date = Instant.ofEpochMilli(alarm).atZone(zone).toLocalDate();
        if (date.equals(today)) return '!';
        if (date.equals(today.plusDays(1))) return '+';
        return '~';
    }

    static String label(Context context, char day, boolean abbreviated) {
        if (day == '!') return context.getString(
                abbreviated ? R.string.alarm_today_short : R.string.alarm_today);
        if (day == '+') return context.getString(
                abbreviated ? R.string.alarm_tomorrow_short : R.string.alarm_tomorrow);
        return "";
    }

    static String resolve(Context context, String format, Long alarm) {
        char day = day(alarm, System.currentTimeMillis(), ZoneId.systemDefault());
        return resolve(format, day, label(context, day, true), label(context, day, false));
    }

    // Keep the selected text in a legacy alarm block so alarm-time formatting,
    // multiline layout and the no-alarm current-time fallback still apply.
    static String resolve(String format, char day, String shortLabel, String fullLabel) {
        if (format == null || !format.contains("%<")) return format;
        Matcher blocks = BLOCK_START.matcher(format);
        StringBuilder result = new StringBuilder();
        int start = 0;
        int copied = 0;
        while (blocks.find(start)) {
            start = blocks.end();
            if (blocks.group().equals("%%")) continue;
            int end = DateCommandFormat.alarmEndIndex(format, start);
            if (end < 0) break;
            result.append(format, copied, blocks.start());
            result.append(select(format.substring(start, end), day, shortLabel, fullLabel));
            copied = start = end + 2;
        }
        return result.append(format, copied, format.length()).toString();
    }

    private static String select(String body, char day, String shortLabel, String fullLabel) {
        Matcher tokens = TOKEN.matcher(body);
        String fallback = body;
        String selected = null;
        char branch = '\0';
        int start = 0;
        boolean relative = false;
        while (tokens.find()) {
            String marker = tokens.group(1);
            if (marker == null) continue;
            char token = marker.charAt(0);
            if (token == 'v' || token == 'V') {
                relative = true;
                continue;
            }
            if (token != '|') relative = true;
            if (branch == '\0') fallback = body.substring(0, tokens.start());
            if (branch == day) selected = body.substring(start, tokens.start());
            branch = token;
            start = tokens.end();
        }
        if (!relative) return "%<" + body + "%>";
        if (branch == day) selected = body.substring(start);
        if (selected == null) selected = day == '|' ? "" : fallback;
        Matcher labels = TOKEN.matcher(selected);
        StringBuffer text = new StringBuffer();
        while (labels.find()) {
            String token = labels.group(1);
            if ("v".equals(token) || "V".equals(token)) {
                String label = "v".equals(token) ? shortLabel : fullLabel;
                labels.appendReplacement(text, Matcher.quoteReplacement(label.replace("%", "%%")));
            }
        }
        labels.appendTail(text);
        return (day == '|' ? "%<%|" : "%<") + text + "%>";
    }
}
