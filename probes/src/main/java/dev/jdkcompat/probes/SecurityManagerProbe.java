package dev.jdkcompat.probes;

import java.security.Permission;
import java.util.LinkedHashMap;
import java.util.Map;

@SuppressWarnings({"removal", "deprecation"})
public final class SecurityManagerProbe implements Probe {

    @Override
    public String id() {
        return "security-manager";
    }

    @Override
    public String title() {
        return "Security Manager availability";
    }

    @Override
    public String category() {
        return "runtime";
    }

    @Override
    public String sinceJdk() {
        return "18";
    }

    @Override
    public String explanation() {
        return "The Security Manager is deprecated for removal. From JDK 18 System.setSecurityManager "
                + "throws UnsupportedOperationException unless -Djava.security.manager=allow is set, so "
                + "flags and code that rely on it silently stop working.";
    }

    @Override
    public Map<String, String> run() {
        Map<String, String> out = new LinkedHashMap<>();
        out.put("getSecurityManager.initial", String.valueOf(System.getSecurityManager()));
        out.put("setSecurityManager(null)", attempt(null));
        SecurityManager permissive = new SecurityManager() {
            @Override
            public void checkPermission(Permission perm) {
                // allow everything so the probe can uninstall the manager again
            }
        };
        out.put("setSecurityManager(custom)", attempt(permissive));
        try {
            System.setSecurityManager(null);
        } catch (Throwable ignored) {
            // nothing was installed or the operation is unsupported
        }
        return out;
    }

    private static String attempt(SecurityManager sm) {
        try {
            System.setSecurityManager(sm);
            return "ok";
        } catch (Throwable t) {
            return t.getClass().getSimpleName();
        }
    }
}
