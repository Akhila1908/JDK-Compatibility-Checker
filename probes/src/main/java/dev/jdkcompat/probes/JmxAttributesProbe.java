package dev.jdkcompat.probes;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.management.MBeanAttributeInfo;
import javax.management.MBeanServer;
import javax.management.ObjectName;

public final class JmxAttributesProbe implements Probe {

    private static final String[] TYPES = {"Runtime", "Memory", "Threading", "OperatingSystem"};

    @Override
    public String id() {
        return "jmx-attributes";
    }

    @Override
    public String title() {
        return "Platform MXBean attributes";
    }

    @Override
    public String category() {
        return "monitoring";
    }

    @Override
    public String sinceJdk() {
        return "11-21";
    }

    @Override
    public String explanation() {
        return "Platform MXBeans gain and lose attributes between releases. Dashboards, alarms and "
                + "scripts that read JMX attributes by name may stop finding a value or see a new one.";
    }

    @Override
    public Map<String, String> run() throws Exception {
        MBeanServer server = ManagementFactory.getPlatformMBeanServer();
        Map<String, String> out = new LinkedHashMap<>();
        for (String type : TYPES) {
            List<String> names = new ArrayList<>();
            for (MBeanAttributeInfo info : server.getMBeanInfo(new ObjectName("java.lang:type=" + type)).getAttributes()) {
                names.add(info.getName());
            }
            Collections.sort(names);
            out.put(type + ".attributes", String.join(",", names));
        }
        List<String> interfaces = new ArrayList<>();
        ManagementFactory.getPlatformManagementInterfaces().forEach(c -> interfaces.add(c.getName()));
        Collections.sort(interfaces);
        out.put("platformManagementInterfaces", String.join(",", interfaces));
        return out;
    }
}
