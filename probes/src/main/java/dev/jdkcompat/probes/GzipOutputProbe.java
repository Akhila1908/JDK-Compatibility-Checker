package dev.jdkcompat.probes;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class GzipOutputProbe implements Probe {

    @Override
    public String id() {
        return "gzip-output";
    }

    @Override
    public String title() {
        return "GZIP header and round trip";
    }

    @Override
    public String category() {
        return "io";
    }

    @Override
    public String sinceJdk() {
        return "16";
    }

    @Override
    public String explanation() {
        return "GZIPOutputStream writes a different operating-system byte in the header since JDK 16 "
                + "(unknown, 255, instead of 0). Output bytes differ even though the content is the same, "
                + "which matters for checksums and byte-for-byte comparisons of compressed data.";
    }

    @Override
    public Map<String, String> run() throws IOException {
        byte[] input = syntheticInput();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(bos)) {
            gz.write(input);
        }
        byte[] packed = bos.toByteArray();
        byte[] unpacked;
        try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(packed))) {
            unpacked = in.readAllBytes();
        }
        Map<String, String> out = new LinkedHashMap<>();
        out.put("header.hex", Text.hex(packed, 0, 10));
        out.put("os.byte", Text.hex(packed, 9, 10));
        out.put("length.plausible", String.valueOf(packed.length > 18 && packed.length < input.length + 64));
        out.put("roundtrip.equal", String.valueOf(Arrays.equals(input, unpacked)));
        return out;
    }

    private static byte[] syntheticInput() {
        StringBuilder sb = new StringBuilder();
        long seed = 12345;
        while (sb.length() < 1024) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            sb.append((char) ('a' + (seed >> 8) % 8));
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }
}
