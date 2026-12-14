package timeapi;

import java.math.BigInteger;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

public final class IncidentAnalytics {
    private static final BigInteger NANOS_PER_SECOND = BigInteger.valueOf(1_000_000_000);
    private static final Comparator<Incident> BY_START_AND_ID =
            Comparator.comparing(Incident::startedAt).thenComparing(Incident::id);
    private static final Comparator<Incident> LONGEST_FIRST =
            Comparator.comparing(Incident::duration).reversed().thenComparing(BY_START_AND_ID);

    private IncidentAnalytics() {
    }

    public static Duration totalDowntime(List<Incident> incidents) {
        return fromNanos(sumNanos(Objects.requireNonNull(incidents, "incidents")));
    }

    public static Duration averageDowntime(List<Incident> incidents) {
        Objects.requireNonNull(incidents, "incidents");
        if (incidents.isEmpty()) {
            return Duration.ZERO;
        }
        return fromNanos(sumNanos(incidents).divide(BigInteger.valueOf(incidents.size())));
    }

    public static Optional<Incident> longestIncident(List<Incident> incidents) {
        return Objects.requireNonNull(incidents, "incidents").stream()
                .map(IncidentAnalytics::requireIncident)
                .min(LONGEST_FIRST);
    }

    public static Map<LocalDate, List<Incident>> groupByStartDate(List<Incident> incidents, ZoneId zone) {
        Objects.requireNonNull(incidents, "incidents");
        Objects.requireNonNull(zone, "zone");
        Map<LocalDate, List<Incident>> byDate = new TreeMap<>();
        for (Incident incident : incidents) {
            LocalDate date = requireIncident(incident).startedAt().atZone(zone).toLocalDate();
            byDate.computeIfAbsent(date, ignored -> new ArrayList<>()).add(incident);
        }
        byDate.values().forEach(group -> group.sort(BY_START_AND_ID));
        return byDate;
    }

    private static BigInteger sumNanos(List<Incident> incidents) {
        BigInteger sum = BigInteger.ZERO;
        for (Incident incident : incidents) {
            Duration d = requireIncident(incident).duration();
            sum = sum.add(BigInteger.valueOf(d.getSeconds()).multiply(NANOS_PER_SECOND))
                    .add(BigInteger.valueOf(d.getNano()));
        }
        return sum;
    }

    private static Duration fromNanos(BigInteger nanos) {
        BigInteger[] parts = nanos.divideAndRemainder(NANOS_PER_SECOND);
        return Duration.ofSeconds(parts[0].longValueExact(), parts[1].longValueExact());
    }

    private static Incident requireIncident(Incident incident) {
        return Objects.requireNonNull(incident, "incidents cannot contain null");
    }
}
