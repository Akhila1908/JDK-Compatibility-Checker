package dev.jdkcompat.probes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ProtocolTest {

    @Test
    void roundTripsNarrowNoBreakSpaceAndNewlines() {
        String value = "9:07\u202fPM\nline two\ttab";
        String line = Protocol.encode("p", "k", value);
        assertThat(line).doesNotContain("\n").startsWith("PROBE\tp\tk\t");
        Protocol.Observation o = Protocol.decode(line).orElseThrow();
        assertThat(o.probeId()).isEqualTo("p");
        assertThat(o.key()).isEqualTo("k");
        assertThat(o.value()).isEqualTo(value);
    }

    @Test
    void nullBecomesAbsentLiteral() {
        String line = Protocol.encode("p", "k", null);
        assertThat(Protocol.decode(line).orElseThrow().value()).isEqualTo(Protocol.ABSENT);
    }

    @Test
    void emptyValueRoundTrips() {
        assertThat(Protocol.decode(Protocol.encode("p", "k", "")).orElseThrow().value()).isEmpty();
    }

    @Test
    void ignoresUnrelatedLines() {
        assertThat(Protocol.decode("WARNING: something")).isEmpty();
        assertThat(Protocol.decode("")).isEmpty();
        assertThat(Protocol.decode(null)).isEmpty();
    }

    @Test
    void rejectsMalformedProbeLines() {
        assertThatThrownBy(() -> Protocol.decode("PROBE\tonly-two")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Protocol.decode("PROBE\tp\tk\t***")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Protocol.decode("PROBE\t\tk\tAA")).isInstanceOf(IllegalArgumentException.class);
    }
}
