package dev.jdkcompat.probes;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Entry point of the child JVM. Prints one protocol line per observation to standard output.
 * Arguments are probe ids; without arguments every probe runs.
 */
public final class ProbeMain {

    public static final String JDK_INFO_ID = "jdk-info";

    private ProbeMain() {
    }

    public static void main(String[] args) {
        run(args, System.out);
    }

    static void run(String[] args, PrintStream out) {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("java.version", System.getProperty("java.version"));
        info.put("java.vendor", System.getProperty("java.vendor"));
        info.put("java.runtime.name", System.getProperty("java.runtime.name"));
        print(out, new ProbeResult(JDK_INFO_ID, info));

        List<String> ids = new ArrayList<>();
        if (args.length == 0) {
            ProbeRegistry.all().forEach(p -> ids.add(p.id()));
        } else {
            ids.addAll(List.of(args));
        }
        for (String id : ids) {
            Optional<Probe> probe = ProbeRegistry.byId(id);
            if (probe.isPresent()) {
                print(out, ProbeResult.execute(probe.get()));
            } else {
                Map<String, String> err = new LinkedHashMap<>();
                err.put(ProbeResult.ERROR_KEY, "unknown probe id");
                print(out, new ProbeResult(id, err));
            }
        }
        out.flush();
    }

    private static void print(PrintStream out, ProbeResult result) {
        for (Map.Entry<String, String> e : result.values().entrySet()) {
            out.print(Protocol.encode(result.probeId(), e.getKey(), e.getValue()));
            out.print('\n');
        }
    }
}
