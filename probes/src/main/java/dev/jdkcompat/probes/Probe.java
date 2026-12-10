package dev.jdkcompat.probes;

import java.util.Map;

/** A small experiment that observes one JDK behavior and reports deterministic key/value pairs. */
public interface Probe {

    /** Stable identifier used on the command line and in reports. */
    String id();

    String title();

    String category();

    /** First JDK feature release in which the behavior is known to differ, as free text. */
    String sinceJdk();

    /** Static explanation attached to reports when the probe output differs between two JDKs. */
    String explanation();

    /** Runs the experiment. Keys keep their insertion order. A {@code null} value means "absent". */
    Map<String, String> run() throws Exception;
}
