package timeapi;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class ReportAndLegacyTest {
    @Test
    void formatsBothEndpointsWithTheirOffsetsAndZoneId() {
        var window = new MaintenanceWindow(Instant.parse("2024-03-31T01:00:00Z"),
                Instant.parse("2024-03-31T02:00:00Z"));
        assertEquals("31.03.2024 03:00 +02:00 (Europe/Berlin) – 31.03.2024 04:00 +02:00 (Europe/Berlin)",
                ReportFormatter.formatWindow(window, ZoneId.of("Europe/Berlin"), Locale.ROOT));
    }

    @Test
    void roundTripsDateAndInstantAtMillisecondPrecision() {
        var date = new Date(-1_234L);
        var instant = Instant.parse("1969-12-31T23:59:58.766Z");
        assertEquals(instant, LegacyDateAdapter.toInstant(date));
        assertEquals(date, LegacyDateAdapter.toDate(instant));
        assertEquals(date, LegacyDateAdapter.toDate(LegacyDateAdapter.toInstant(date)));
        assertEquals(instant, LegacyDateAdapter.toInstant(LegacyDateAdapter.toDate(instant)));
    }

    @Test
    void roundTripsCalendarZoneAndTheSelectedMomentInOverlap() {
        var instant = Instant.parse("2024-10-27T01:30:00.123Z");
        var zoned = instant.atZone(ZoneId.of("Europe/Berlin"));
        var calendar = LegacyDateAdapter.toGregorianCalendar(zoned);
        assertEquals(instant.toEpochMilli(), calendar.getTimeInMillis());
        assertEquals("Europe/Berlin", calendar.getTimeZone().getID());
        assertEquals(zoned, LegacyDateAdapter.toZonedDateTime(calendar));
    }
}
