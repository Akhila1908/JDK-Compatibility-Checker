package dev.jdkcompat.probes;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class ProbeMainTest {

    @Test
    void inProcessRunEmitsJdkInfoAndAllProbes() {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        ProbeMain.run(new String[0], new PrintStream(buf, true, StandardCharsets.UTF_8));
        List<String> ids = new ArrayList<>();
        for (String line : buf.toString(StandardCharsets.UTF_8).split("\n")) {
            Protocol.decode(line).ifPresent(o -> {
                if (!ids.contains(o.probeId())) {
                    ids.add(o.probeId());
                }
            });
        }
        assertThat(ids).startsWith("jdk-info").contains("datetime-locale", "gc-memory-pools").hasSize(9);
    }

    @Test
    void unknownProbeIdIsReportedAsError() {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        ProbeMain.run(new String[] {"does-not-exist"}, new PrintStream(buf, true, StandardCharsets.UTF_8));
        String text = buf.toString(StandardCharsets.UTF_8);
        assertThat(text).contains("PROBE\tdoes-not-exist\terror\t");
    }

    @Test
    void childProcessExitsZeroAndPrintsParsableLines() throws Exception {
        String java = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
        Process p = new ProcessBuilder(java, "-cp", System.getProperty("java.class.path"),
                ProbeMain.class.getName(), "double-tostring")
                .redirectErrorStream(false)
                .start();
        String stdout = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        p.getErrorStream().readAllBytes();
        assertThat(p.waitFor(60, TimeUnit.SECONDS)).isTrue();
        assertThat(p.exitValue()).isZero();
        long observations = stdout.lines().map(Protocol::decode).filter(o -> o.isPresent()).count();
        assertThat(observations).isGreaterThan(5);
    }
}
