package timeapi;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public record Incident(String id, String service, Instant startedAt, Instant resolvedAt) {
    public Incident {
        requireText(id, "id");
        requireText(service, "service");
        Objects.requireNonNull(startedAt, "startedAt");
        Objects.requireNonNull(resolvedAt, "resolvedAt");
        if (resolvedAt.isBefore(startedAt)) {
            throw new IllegalArgumentException("resolvedAt cannot be before startedAt");
        }
    }

    public Duration duration() {
        return Duration.between(startedAt, resolvedAt);
    }

    private static void requireText(String value, String field) {
        if (Objects.requireNonNull(value, field).isBlank()) {
            throw new IllegalArgumentException(field + " cannot be blank");
        }
    }
}
