package dev.jdkcompat.probes;

import java.util.StringJoiner;

/** Small formatting helpers shared by probes. */
final class Text {

    private Text() {
    }

    /** Renders a string as space separated code points, e.g. {@code U+0039 U+202F}. */
    static String codePoints(String s) {
        StringJoiner j = new StringJoiner(" ");
        s.codePoints().forEach(cp -> j.add(String.format(java.util.Locale.ROOT, "U+%04X", cp)));
        return j.toString();
    }

    static String hex(byte[] bytes, int from, int to) {
        StringBuilder sb = new StringBuilder();
        for (int i = from; i < to; i++) {
            sb.append(String.format(java.util.Locale.ROOT, "%02x", bytes[i] & 0xff));
        }
        return sb.toString();
    }
}
