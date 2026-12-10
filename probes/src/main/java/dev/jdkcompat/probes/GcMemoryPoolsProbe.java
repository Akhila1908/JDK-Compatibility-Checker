package dev.jdkcompat.probes;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GcMemoryPoolsProbe implements Probe {

    @Override
    public String id() {
        return "gc-memory-pools";
    }

    @Override
    public String title() {
        return "Garbage collector and memory pool names";
    }

    @Override
    public String category() {
        return "memory";
    }

    @Override
    public String sinceJdk() {
        return "14";
    }

    @Override
    public String explanation() {
        return "Collector and memory pool names change when collectors are removed, added or reworked "
                + "(for example CMS was removed in JDK 14). Alerts and dashboards keyed on pool names "
                + "can silently stop matching.";
    }

    /**
     * The keys are prefixed with the collector variant selected by the JVM flags of this process
     * (g1, parallel, serial or default). The checker runs the probe once per variant and merges the keys.
     */
    @Override
    public Map<String, String> run() {
        String variant = variant();
        List<String> beans = new ArrayList<>();
        for (GarbageCollectorMXBean b : ManagementFactory.getGarbageCollectorMXBeans()) {
            beans.add(b.getName());
        }
        Collections.sort(beans);
        List<String> pools = new ArrayList<>();
        for (MemoryPoolMXBean p : ManagementFactory.getMemoryPoolMXBeans()) {
            pools.add(p.getName());
        }
        Collections.sort(pools);
        Map<String, String> out = new LinkedHashMap<>();
        out.put(variant + ".gcBeans", String.join(",", beans));
        out.put(variant + ".memoryPools", String.join(",", pools));
        return out;
    }

    static String variant() {
        List<String> args = ManagementFactory.getRuntimeMXBean().getInputArguments();
        if (args.contains("-XX:+UseG1GC")) {
            return "g1";
        }
        if (args.contains("-XX:+UseParallelGC")) {
            return "parallel";
        }
        if (args.contains("-XX:+UseSerialGC")) {
            return "serial";
        }
        return "default";
    }
}
