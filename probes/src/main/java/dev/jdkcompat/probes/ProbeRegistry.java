package dev.jdkcompat.probes;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** The ordered list of all available probes. */
public final class ProbeRegistry {

    private static final List<Probe> ALL = Collections.unmodifiableList(Arrays.asList(
            new DateTimeLocaleProbe(),
            new DoubleToStringProbe(),
            new DefaultCharsetProbe(),
            new SecurityManagerProbe(),
            new StringBigDecimalProbe(),
            new GzipOutputProbe(),
            new JmxAttributesProbe(),
            new GcMemoryPoolsProbe()));

    private ProbeRegistry() {
    }

    public static List<Probe> all() {
        return ALL;
    }

    public static Optional<Probe> byId(String id) {
        return ALL.stream().filter(p -> p.id().equals(id)).findFirst();
    }
}
