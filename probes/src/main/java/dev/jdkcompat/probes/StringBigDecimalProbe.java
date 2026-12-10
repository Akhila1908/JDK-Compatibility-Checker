package dev.jdkcompat.probes;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class StringBigDecimalProbe implements Probe {

    @Override
    public String id() {
        return "string-bigdecimal";
    }

    @Override
    public String title() {
        return "String, formatting and BigDecimal behavior";
    }

    @Override
    public String category() {
        return "numbers";
    }

    @Override
    public String sinceJdk() {
        return "11-21";
    }

    @Override
    public String explanation() {
        return "Small library changes in string formatting, float printing, case mapping, whitespace "
                + "stripping and BigDecimal rendering can alter serialized output between releases.";
    }

    @Override
    public Map<String, String> run() {
        Map<String, String> out = new LinkedHashMap<>();
        out.put("format.%,.2f", String.format(Locale.US, "%,.2f", 1234567.891));
        out.put("valueOf.0.1f+0.2f", String.valueOf(0.1f + 0.2f));
        out.put("toUpperCase.sharp-s", "\u00df".toUpperCase(Locale.ROOT));
        out.put("strip.length", String.valueOf("  x\u2003".strip().length()));
        BigDecimal e3 = new BigDecimal("1E+3");
        out.put("BigDecimal.1E+3.toString", e3.toString());
        out.put("BigDecimal.1E+3.toPlainString", e3.toPlainString());
        out.put("BigDecimal.1E+3.toEngineeringString", e3.toEngineeringString());
        out.put("BigDecimal.zero.setScale3.stripTrailingZeros", BigDecimal.ZERO.setScale(3).stripTrailingZeros().toString());
        out.put("Math.round(-2.5)", String.valueOf(Math.round(-2.5)));
        out.put("BigDecimal(0.1).toString.length", String.valueOf(new BigDecimal(0.1).toString().length()));
        out.put("Integer.parseInt(+arabic-indic-3)", parse("+\u0663"));
        return out;
    }

    private static String parse(String s) {
        try {
            return String.valueOf(Integer.parseInt(s));
        } catch (RuntimeException e) {
            return e.getClass().getSimpleName();
        }
    }
}
