package dev.jdkcompat.probes;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class DateTimeLocaleProbe implements Probe {

    @Override
    public String id() {
        return "datetime-locale";
    }

    @Override
    public String title() {
        return "Localized time formatting (CLDR)";
    }

    @Override
    public String category() {
        return "text-and-locale";
    }

    @Override
    public String sinceJdk() {
        return "20";
    }

    @Override
    public String explanation() {
        return "Newer CLDR data can change the characters used in localized date and time patterns, "
                + "for example a narrow no-break space (U+202F) before AM/PM instead of a plain space. "
                + "Code that parses or compares formatted times as text can break.";
    }

    @Override
    public Map<String, String> run() {
        LocalTime t = LocalTime.of(21, 7, 9);
        String localized = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(Locale.US).format(t);
        String pattern = DateTimeFormatter.ofPattern("h:mm a", Locale.US).format(t);
        Map<String, String> out = new LinkedHashMap<>();
        out.put("short.value", localized);
        out.put("short.codepoints", Text.codePoints(localized));
        out.put("pattern.value", pattern);
        out.put("pattern.codepoints", Text.codePoints(pattern));
        return out;
    }
}
