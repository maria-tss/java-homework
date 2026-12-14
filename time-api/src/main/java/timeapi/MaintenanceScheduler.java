package timeapi;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class MaintenanceScheduler {
    private final Clock clock;

    public MaintenanceScheduler(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public MaintenanceWindow nextWindow(LocalDate date, LocalTime localStart, Duration duration,
                                        ZoneId zone, OverlapPolicy policy) {
        Objects.requireNonNull(date, "date");
        validate(localStart, duration, zone, policy);
        return windowFor(date, localStart, duration, zone, policy);
    }

    public List<MaintenanceWindow> upcomingWindows(int days, LocalTime localStart, Duration duration,
                                                   ZoneId zone, OverlapPolicy policy) {
        if (days < 0) {
            throw new IllegalArgumentException("days cannot be negative");
        }
        validate(localStart, duration, zone, policy);
        if (days == 0) {
            return List.of();
        }
        LocalDate first = LocalDate.now(clock.withZone(zone));
        List<MaintenanceWindow> windows = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            windows.add(windowFor(first.plusDays(i), localStart, duration, zone, policy));
        }
        return List.copyOf(windows);
    }

    private static MaintenanceWindow windowFor(LocalDate date, LocalTime localStart, Duration duration,
                                                ZoneId zone, OverlapPolicy policy) {
        LocalDateTime local = date.atTime(localStart);
        List<ZoneOffset> offsets = zone.getRules().getValidOffsets(local);
        if (offsets.isEmpty()) {
            throw new DateTimeException("Nonexistent local time " + local + " in " + zone);
        }
        ZonedDateTime startAt = ZonedDateTime.ofStrict(local, offsets.get(0), zone);
        if (offsets.size() > 1) {
            startAt = switch (policy) {
                case EARLIER -> startAt.withEarlierOffsetAtOverlap();
                case LATER -> startAt.withLaterOffsetAtOverlap();
            };
        }
        Instant start = startAt.toInstant();
        return new MaintenanceWindow(start, start.plus(duration));
    }

    private static void validate(LocalTime localStart, Duration duration, ZoneId zone,
                                 OverlapPolicy policy) {
        Objects.requireNonNull(localStart, "localStart");
        Objects.requireNonNull(duration, "duration");
        Objects.requireNonNull(zone, "zone");
        Objects.requireNonNull(policy, "policy");
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException("duration must be positive");
        }
    }
}
