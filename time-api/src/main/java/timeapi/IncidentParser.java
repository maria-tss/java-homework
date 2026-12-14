package timeapi;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Objects;

public final class IncidentParser {
    private IncidentParser() {
    }

    public static Incident parse(String line) {
        String[] parts = Objects.requireNonNull(line, "line").split(";", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("Expected id;service;startedAt;resolvedAt");
        }
        return new Incident(parts[0], parts[1], parseInstant(parts[2], "startedAt"),
                parseInstant(parts[3], "resolvedAt"));
    }

    private static Instant parseInstant(String value, String field) {
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(field + " must be a valid Instant: " + value, e);
        }
    }
}
