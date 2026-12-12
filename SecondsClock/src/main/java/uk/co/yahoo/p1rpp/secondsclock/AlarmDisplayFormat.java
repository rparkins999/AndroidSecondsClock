/*
 * Copyright © 2026. Released under GPL V3 or later.
 */

package uk.co.yahoo.p1rpp.secondsclock;

import android.content.Context;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

final class AlarmDisplayFormat {
    private AlarmDisplayFormat() {}

    static String format(Context context, Long triggerTime, boolean relativeDay) {
        TimeZone zone = TimeZone.getDefault();
        String label = relativeDay ? RelativeAlarmFormat.label(context,
                RelativeAlarmFormat.day(triggerTime, System.currentTimeMillis(),
                        zone.toZoneId()), false) : "";
        return format(triggerTime, context.getString(R.string.clock_alarm_prefix),
                Locale.getDefault(), zone, label);
    }

    static String format(
            Long triggerTime, String prefix, Locale locale, TimeZone timeZone) {
        return format(triggerTime, prefix, locale, timeZone, "");
    }

    private static String format(Long triggerTime, String prefix, Locale locale,
                                 TimeZone timeZone, String relativeDay) {
        if (triggerTime == null) return "";
        SimpleDateFormat timeFormat = new SimpleDateFormat(
                relativeDay.isEmpty() ? "EEE, h:mm" : "h:mm", locale);
        timeFormat.setTimeZone(timeZone);
        return prefix + " " + (relativeDay.isEmpty() ? "" : relativeDay + ", ")
                + timeFormat.format(new Date(triggerTime));
    }
}
