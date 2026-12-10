package dev.jdkcompat.probes;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Outcome of executing one probe: its observations, or an error key when it threw. */
public final class ProbeResult {

    public static final String ERROR_KEY = "error";

    private final String probeId;
    private final Map<String, String> values;

    public ProbeResult(String probeId, Map<String, String> values) {
        this.probeId = Objects.requireNonNull(probeId, "probeId");
        this.values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
    }

    public String probeId() {
        return probeId;
    }

    public Map<String, String> values() {
        return values;
    }

    /** Runs the probe and converts any thrown exception into an {@code error} observation. */
    public static ProbeResult execute(Probe probe) {
        try {
            Map<String, String> out = probe.run();
            return new ProbeResult(probe.id(), out);
        } catch (Throwable t) {
            Map<String, String> err = new LinkedHashMap<>();
            err.put(ERROR_KEY, t.getClass().getName() + ": " + t.getMessage());
            return new ProbeResult(probe.id(), err);
        }
    }
}
