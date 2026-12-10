package dev.jdkcompat.probes;

import java.util.LinkedHashMap;
import java.util.Map;

public final class DoubleToStringProbe implements Probe {

    @Override
    public String id() {
        return "double-tostring";
    }

    @Override
    public String title() {
        return "Floating point to string and parsing";
    }

    @Override
    public String category() {
        return "numbers";
    }

    @Override
    public String sinceJdk() {
        return "19";
    }

    @Override
    public String explanation() {
        return "Double.toString and Float.toString were changed to always return the shortest decimal "
                + "that round-trips. Some values print with fewer digits than before, which affects "
                + "serialized numbers, golden files and string comparisons.";
    }

    @Override
    public Map<String, String> run() {
        Map<String, String> out = new LinkedHashMap<>();
        out.put("toString.2.0E23", Double.toString(2.0E23));
        out.put("toString.1.0E23", Double.toString(1.0E23));
        out.put("toString.8.41E21", Double.toString(8.41E21));
        out.put("toString.min-normal", Double.toString(2.2250738585072014E-308));
        out.put("toString.min-subnormal", Double.toString(5e-324));
        out.put("toString.float.1.0E23f", Float.toString(1.0E23f));
        out.put("parse.hex", parse("0x1p-3"));
        out.put("parse.overflow", parse("1e400"));
        out.put("parse.leading-dot", parse(".5"));
        out.put("parse.nan", parse("NaN"));
        return out;
    }

    private static String parse(String text) {
        try {
            return Double.toString(Double.parseDouble(text));
        } catch (RuntimeException e) {
            return e.getClass().getSimpleName();
        }
    }
}
