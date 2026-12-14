package timeapi;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Objects;

public final class LegacyDateAdapter {
    private LegacyDateAdapter() {
    }

    public static Instant toInstant(Date date) {
        return Instant.ofEpochMilli(Objects.requireNonNull(date, "date").getTime());
    }

    public static Date toDate(Instant instant) {
        return Date.from(Objects.requireNonNull(instant, "instant"));
    }

    public static ZonedDateTime toZonedDateTime(GregorianCalendar calendar) {
        return Objects.requireNonNull(calendar, "calendar").toZonedDateTime();
    }

    public static GregorianCalendar toGregorianCalendar(ZonedDateTime dateTime) {
        return GregorianCalendar.from(Objects.requireNonNull(dateTime, "dateTime"));
    }
}
