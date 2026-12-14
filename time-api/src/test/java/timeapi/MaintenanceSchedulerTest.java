package timeapi;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MaintenanceSchedulerTest {
    private static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");
    private static final Duration HALF_HOUR = Duration.ofMinutes(30);
    private final MaintenanceScheduler scheduler = new MaintenanceScheduler(
            Clock.fixed(Instant.parse("2024-03-30T00:00:00Z"), ZoneOffset.UTC));

    @Test
    void rejectsTheSpringGapWithDateTimeException() {
        assertThrows(DateTimeException.class, () -> scheduler.nextWindow(
                LocalDate.of(2024, 3, 31), LocalTime.of(2, 30), HALF_HOUR, BERLIN, OverlapPolicy.EARLIER));
    }

    @Test
    void choosesExplicitOffsetInAutumnOverlap() {
        var date = LocalDate.of(2024, 10, 27);
        var time = LocalTime.of(2, 30);
        var earlier = scheduler.nextWindow(date, time, HALF_HOUR, BERLIN, OverlapPolicy.EARLIER);
        var later = scheduler.nextWindow(date, time, HALF_HOUR, BERLIN, OverlapPolicy.LATER);
        assertEquals(ZoneOffset.ofHours(2), earlier.start().atZone(BERLIN).getOffset());
        assertEquals(ZoneOffset.ofHours(1), later.start().atZone(BERLIN).getOffset());
        assertEquals(Duration.ofHours(1), Duration.between(earlier.start(), later.start()));
        assertEquals(HALF_HOUR, earlier.duration());
        assertEquals(HALF_HOUR, later.duration());
    }

    @Test
    void addsPhysicalDurationAcrossSpringTransition() {
        var window = scheduler.nextWindow(LocalDate.of(2024, 3, 31), LocalTime.of(1, 45),
                HALF_HOUR, BERLIN, OverlapPolicy.EARLIER);
        assertEquals(Instant.parse("2024-03-31T00:45:00Z"), window.start());
        assertEquals(Instant.parse("2024-03-31T01:15:00Z"), window.end());
        assertEquals(LocalTime.of(3, 15), window.end().atZone(BERLIN).toLocalTime());
    }

    @Test
    void keepsLocalTimeAcrossSpringDaysWithFixedClock() {
        var time = LocalTime.of(3, 30);
        var windows = scheduler.upcomingWindows(2, time, HALF_HOUR, BERLIN, OverlapPolicy.EARLIER);
        assertEquals(2, windows.size());
        var first = windows.get(0).start().atZone(BERLIN);
        var second = windows.get(1).start().atZone(BERLIN);
        assertEquals(LocalDate.of(2024, 3, 30), first.toLocalDate());
        assertEquals(LocalDate.of(2024, 3, 31), second.toLocalDate());
        assertEquals(time, first.toLocalTime());
        assertEquals(time, second.toLocalTime());
        assertEquals(Duration.ofHours(23), Duration.between(first, second));
        assertEquals(windows, scheduler.upcomingWindows(2, time, HALF_HOUR, BERLIN, OverlapPolicy.EARLIER));
    }

    @Test
    void usesTheWindowZoneWhenDeterminingToday() {
        var nearMidnight = new MaintenanceScheduler(
                Clock.fixed(Instant.parse("2024-03-30T23:45:00Z"), ZoneOffset.UTC));
        var windows = nearMidnight.upcomingWindows(1, LocalTime.of(3, 30),
                HALF_HOUR, BERLIN, OverlapPolicy.EARLIER);
        assertEquals(LocalDate.of(2024, 3, 31), windows.get(0).start().atZone(BERLIN).toLocalDate());
    }

    @Test
    void validatesDaysAndDuration() {
        assertEquals(List.of(), scheduler.upcomingWindows(0, LocalTime.NOON, HALF_HOUR, BERLIN,
                OverlapPolicy.EARLIER));
        assertThrows(IllegalArgumentException.class, () ->
                scheduler.upcomingWindows(-1, LocalTime.NOON, HALF_HOUR, BERLIN, OverlapPolicy.EARLIER));
        assertThrows(IllegalArgumentException.class, () ->
                scheduler.nextWindow(LocalDate.of(2024, 3, 30), LocalTime.NOON, Duration.ZERO,
                        BERLIN, OverlapPolicy.EARLIER));
        assertThrows(IllegalArgumentException.class, () ->
                new MaintenanceWindow(Instant.EPOCH.plusSeconds(1), Instant.EPOCH));
    }
}
