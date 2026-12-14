package timeapi;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class IncidentTest {
    @Test
    void parsesExampleAndComputesIts150Minutes() {
        Incident incident = IncidentParser.parse(
                "INC-1;billing;2024-03-30T22:30:00Z;2024-03-31T01:00:00Z");
        assertEquals(new Incident("INC-1", "billing", Instant.parse("2024-03-30T22:30:00Z"),
                Instant.parse("2024-03-31T01:00:00Z")), incident);
        assertEquals(Duration.ofMinutes(150), incident.duration());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "a;billing;2024-03-30T22:30:00;2024-03-31T01:00:00Z",
            ";billing;2024-03-30T22:30:00Z;2024-03-31T01:00:00Z",
            "a; ;2024-03-30T22:30:00Z;2024-03-31T01:00:00Z",
            "a;billing;2024-03-31T01:00:00Z;2024-03-30T22:30:00Z",
            "a;billing;2024-03-30T22:30:00Z;",
            "a;billing;2024-03-30T22:30:00Z",
            "a;billing;2024-03-30T22:30:00Z;2024-03-31T01:00:00Z;"
    })
    void rejectsMalformedLine(String line) {
        assertThrows(IllegalArgumentException.class, () -> IncidentParser.parse(line));
    }

    @Test
    void validatesModelAndAllowsZeroLengthIncident() {
        assertEquals(Duration.ZERO, new Incident("a", "billing", Instant.EPOCH, Instant.EPOCH).duration());
        assertThrows(NullPointerException.class, () -> new Incident("a", "billing", Instant.EPOCH, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Incident("a", "billing", Instant.EPOCH, Instant.EPOCH.minusNanos(1)));
    }
}
