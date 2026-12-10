package dev.jdkcompat.probes;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ProbesTest {

    static List<Probe> probes() {
        return ProbeRegistry.all();
    }

    @Test
    void registryHasEightUniqueProbes() {
        List<String> ids = ProbeRegistry.all().stream().map(Probe::id).collect(Collectors.toList());
        assertThat(ids).hasSize(8).doesNotHaveDuplicates();
        assertThat(ProbeRegistry.byId("datetime-locale")).isPresent();
        assertThat(ProbeRegistry.byId("nope")).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("probes")
    void everyProbeHasMetadataAndReturnsValuesWithoutError(Probe probe) {
        assertThat(probe.id()).isNotBlank();
        assertThat(probe.title()).isNotBlank();
        assertThat(probe.category()).isNotBlank();
        assertThat(probe.sinceJdk()).isNotBlank();
        assertThat(probe.explanation()).isNotBlank();
        ProbeResult result = ProbeResult.execute(probe);
        assertThat(result.values()).isNotEmpty().doesNotContainKey(ProbeResult.ERROR_KEY);
    }

    @ParameterizedTest
    @MethodSource("probes")
    void everyProbeIsDeterministicWithinOneJvm(Probe probe) {
        assertThat(ProbeResult.execute(probe).values()).isEqualTo(ProbeResult.execute(probe).values());
    }

    @Test
    void executeConvertsExceptionsToErrorKey() {
        Probe boom = new Probe() {
            public String id() { return "boom"; }
            public String title() { return "t"; }
            public String category() { return "c"; }
            public String sinceJdk() { return "11"; }
            public String explanation() { return "e"; }
            public Map<String, String> run() { throw new IllegalStateException("bad"); }
        };
        assertThat(ProbeResult.execute(boom).values())
                .containsEntry("error", "java.lang.IllegalStateException: bad");
    }

    @Test
    void datetimeProbeShowsCodePoints() {
        Map<String, String> v = ProbeResult.execute(new DateTimeLocaleProbe()).values();
        assertThat(v.get("pattern.codepoints")).contains("U+0050", "U+004D");
        assertThat(v.keySet()).containsExactly("short.value", "short.codepoints", "pattern.value", "pattern.codepoints");
    }

    @Test
    void gzipProbeRoundTrips() {
        Map<String, String> v = ProbeResult.execute(new GzipOutputProbe()).values();
        assertThat(v).containsEntry("roundtrip.equal", "true").containsEntry("length.plausible", "true");
        assertThat(v.get("header.hex")).startsWith("1f8b08");
    }

    @Test
    void gcProbePrefixesKeysWithVariant() {
        Map<String, String> v = ProbeResult.execute(new GcMemoryPoolsProbe()).values();
        assertThat(v.keySet()).allMatch(k -> k.startsWith(GcMemoryPoolsProbe.variant() + "."));
    }

    @Test
    void textRendersCodePoints() {
        assertThat(Text.codePoints("9\u202fP")).isEqualTo("U+0039 U+202F U+0050");
    }
}
