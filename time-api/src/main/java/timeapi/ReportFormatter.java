package timeapi;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

public final class ReportFormatter {
    private static final String PATTERN = "dd.MM.uuuu HH:mm XXX (VV)";

    private ReportFormatter() {
    }

    public static String formatWindow(MaintenanceWindow window, ZoneId zone, Locale locale) {
        Objects.requireNonNull(window, "window");
        Objects.requireNonNull(zone, "zone");
        Objects.requireNonNull(locale, "locale");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(PATTERN, locale).withZone(zone);
        return formatter.format(window.start()) + " – " + formatter.format(window.end());
    }
}
