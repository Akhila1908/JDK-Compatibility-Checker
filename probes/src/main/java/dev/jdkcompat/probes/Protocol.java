package dev.jdkcompat.probes;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;
import java.util.Optional;

/**
 * Line protocol between a probe child JVM and the checker:
 * {@code PROBE<TAB>probeId<TAB>key<TAB>base64url(value, UTF-8)}.
 * Base64 keeps invisible characters and newlines intact.
 */
public final class Protocol {

    public static final String PREFIX = "PROBE";
    /** Literal value reported for a missing capability. */
    public static final String ABSENT = "<absent>";

    private Protocol() {
    }

    /** One decoded protocol line. */
    public static final class Observation {
        private final String probeId;
        private final String key;
        private final String value;

        public Observation(String probeId, String key, String value) {
            this.probeId = probeId;
            this.key = key;
            this.value = value;
        }

        public String probeId() {
            return probeId;
        }

        public String key() {
            return key;
        }

        public String value() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Observation)) {
                return false;
            }
            Observation other = (Observation) o;
            return probeId.equals(other.probeId) && key.equals(other.key) && value.equals(other.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(probeId, key, value);
        }

        @Override
        public String toString() {
            return "Observation[" + probeId + ", " + key + ", " + value + "]";
        }
    }

    /** Encodes one observation. A null value is written as {@link #ABSENT}. */
    public static String encode(String probeId, String key, String value) {
        String v = value == null ? ABSENT : value;
        String b64 = Base64.getUrlEncoder().withoutPadding().encodeToString(v.getBytes(StandardCharsets.UTF_8));
        return PREFIX + "\t" + probeId + "\t" + key + "\t" + b64;
    }

    /**
     * Decodes one line. Lines that do not start with the protocol prefix (for example JVM warnings)
     * yield an empty result; a prefixed line that cannot be decoded throws {@link IllegalArgumentException}.
     */
    public static Optional<Observation> decode(String line) {
        if (line == null || !line.startsWith(PREFIX + "\t")) {
            return Optional.empty();
        }
        String[] parts = line.split("\t", -1);
        if (parts.length != 4 || parts[1].isEmpty() || parts[2].isEmpty()) {
            throw new IllegalArgumentException("Malformed probe line: " + abbreviate(line));
        }
        try {
            byte[] raw = Base64.getUrlDecoder().decode(parts[3]);
            return Optional.of(new Observation(parts[1], parts[2], new String(raw, StandardCharsets.UTF_8)));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Malformed probe value: " + abbreviate(line), e);
        }
    }

    private static String abbreviate(String s) {
        return s.length() <= 80 ? s : s.substring(0, 80) + "...";
    }
}
