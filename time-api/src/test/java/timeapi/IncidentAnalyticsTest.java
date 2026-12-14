package timeapi;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class IncidentAnalyticsTest {
    @Test
    void addsDurationAndRoundsFractionalNanosecondDown() {
        var shortIncident = incident("B", Instant.EPOCH, Duration.ofNanos(3));
        var longIncident = incident("A", Instant.EPOCH, Duration.ofNanos(8));
        var incidents = List.of(shortIncident, longIncident);
        assertEquals(Duration.ofNanos(11), IncidentAnalytics.totalDowntime(incidents));
        assertEquals(Duration.ofNanos(5), IncidentAnalytics.averageDowntime(incidents));
        assertEquals(Optional.of(longIncident), IncidentAnalytics.longestIncident(incidents));
    }

    @Test
    void computesAverageEvenWhenNanosecondSumDoesNotFitLong() {
        var incidents = List.of(
                incident("A", Instant.EPOCH, Duration.ofSeconds(6_000_000_000L, 3)),
                incident("B", Instant.EPOCH, Duration.ofSeconds(6_000_000_000L, 6)));
        assertEquals(Duration.ofSeconds(12_000_000_000L, 9), IncidentAnalytics.totalDowntime(incidents));
        assertEquals(Duration.ofSeconds(6_000_000_000L, 4), IncidentAnalytics.averageDowntime(incidents));
    }

    @Test
    void breaksLongestTiesByStartThenId() {
        var d = Duration.ofSeconds(1);
        var later = incident("A", Instant.EPOCH.plusSeconds(1), d);
        var earlierB = incident("B", Instant.EPOCH, d);
        var earlierA = incident("A", Instant.EPOCH, d);
        assertEquals(Optional.of(earlierA),
                IncidentAnalytics.longestIncident(List.of(later, earlierB, earlierA)));
    }

    @Test
    void returnsEmptyResultsForEmptyInput() {
        assertEquals(Duration.ZERO, IncidentAnalytics.totalDowntime(List.of()));
        assertEquals(Duration.ZERO, IncidentAnalytics.averageDowntime(List.of()));
        assertEquals(Optional.empty(), IncidentAnalytics.longestIncident(List.of()));
        assertTrue(IncidentAnalytics.groupByStartDate(List.of(), ZoneId.of("Europe/Berlin")).isEmpty());
    }

    @Test
    void groupsByLocalDateAndSortsWithoutChangingInput() {
        var d = Duration.ofMinutes(1);
        var before = incident("C", Instant.parse("2024-03-30T22:00:00Z"), d);
        var start = Instant.parse("2024-03-30T23:15:00Z");
        var a = incident("A", start, d);
        var b = incident("B", start, d);
        var after = incident("D", start.plusSeconds(1), d);
        var original = List.of(after, b, before, a);
        var input = new ArrayList<>(original);
        var groups = IncidentAnalytics.groupByStartDate(input, ZoneId.of("Europe/Berlin"));
        var march30 = LocalDate.of(2024, 3, 30);
        var march31 = LocalDate.of(2024, 3, 31);
        assertEquals(List.of(march30, march31), List.copyOf(groups.keySet()));
        assertEquals(List.of(before), groups.get(march30));
        assertEquals(List.of(a, b, after), groups.get(march31));
        assertEquals(original, input);
    }

    private static Incident incident(String id, Instant start, Duration d) {
        return new Incident(id, "billing", start, start.plus(d));
    }
}
