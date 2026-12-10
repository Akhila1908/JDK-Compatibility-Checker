package dev.jdkcompat.probes;

import java.nio.charset.Charset;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DefaultCharsetProbe implements Probe {

    @Override
    public String id() {
        return "default-charset";
    }

    @Override
    public String title() {
        return "Default charset and encoding properties";
    }

    @Override
    public String category() {
        return "text-and-locale";
    }

    @Override
    public String sinceJdk() {
        return "18";
    }

    @Override
    public String explanation() {
        return "From JDK 18 the default charset is UTF-8 regardless of the platform locale (JEP 400). "
                + "Code that reads or writes files without naming a charset can produce different bytes. "
                + "The native.encoding and stdout.encoding properties were added in later releases.";
    }

    @Override
    public Map<String, String> run() {
        Map<String, String> out = new LinkedHashMap<>();
        out.put("Charset.defaultCharset", Charset.defaultCharset().name());
        out.put("file.encoding", System.getProperty("file.encoding"));
        out.put("native.encoding", System.getProperty("native.encoding"));
        out.put("stdout.encoding", System.getProperty("stdout.encoding"));
        out.put("sun.jnu.encoding", System.getProperty("sun.jnu.encoding"));
        return out;
    }
}
