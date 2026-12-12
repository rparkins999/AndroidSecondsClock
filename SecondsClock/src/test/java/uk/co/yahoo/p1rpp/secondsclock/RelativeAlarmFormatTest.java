package uk.co.yahoo.p1rpp.secondsclock;

import static org.junit.Assert.assertEquals;

import java.time.Instant;
import java.time.ZoneId;
import org.junit.Test;

public class RelativeAlarmFormatTest {
    @Test
    public void explicitBranchesOverrideDefaultAndKeepClockTokens() {
        String format = "%<%a %d.%m %H:%M%!%V %H:%M%+%v %H:%M%|No alarm%>";
        assertEquals("%<Today %H:%M%>", resolve(format, '!'));
        assertEquals("%<Tom %H:%M%>", resolve(format, '+'));
        assertEquals("%<%a %d.%m %H:%M%>", resolve(format, '~'));
        assertEquals("%<%|No alarm%>", resolve(format, '|'));
    }

    @Test
    public void supportsEmptyBranchesEscapesAndMultilineLayout() {
        String format = "%%<%<default%nsecond%!%+%%v %v%nline%~%F%>";
        assertEquals("%%<%<%>", resolve(format, '!'));
        assertEquals("%%<%<%%v Tom%nline%>", resolve(format, '+'));
        assertEquals("%%<%<%F%>", resolve(format, '~'));
        assertEquals(2, AnalogFormatRenderer.render(
                resolve("%<default%nsecond%+%v%nline%>", '+'), 0L, true).lines.size());
    }

    @Test
    public void legacyAlarmBlocksRemainUnchanged() {
        String format = "%<ALM: %H:%M%|%%! %H:%M%> %<unclosed";
        assertEquals(format, resolve(format, '|'));
    }

    @Test
    public void localCalendarDateChangesAtMidnightAcrossDst() {
        ZoneId zone = ZoneId.of("Europe/Berlin");
        long alarm = Instant.parse("2026-03-29T04:30:00Z").toEpochMilli();
        long midnight = Instant.parse("2026-03-28T23:00:00Z").toEpochMilli();
        assertEquals('+', RelativeAlarmFormat.day(alarm, midnight - 1, zone));
        assertEquals('!', RelativeAlarmFormat.day(alarm, midnight, zone));
    }

    private static String resolve(String format, char day) {
        return RelativeAlarmFormat.resolve(format, day,
                day == '!' ? "Tod" : "Tom", day == '!' ? "Today" : "Tomorrow");
    }
}
