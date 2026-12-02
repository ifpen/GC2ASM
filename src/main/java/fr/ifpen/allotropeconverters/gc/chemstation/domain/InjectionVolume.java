package fr.ifpen.allotropeconverters.gc.chemstation.domain;

import java.util.regex.Pattern;

/** The volume ChemStation was set to inject: known in microliters, or unknown with the reason why. */
public sealed interface InjectionVolume {

    record Known(double microliters) implements InjectionVolume {}

    record Unknown(String reason) implements InjectionVolume {}

    /** A single signal file holds no injection volume. */
    static InjectionVolume ofSignalFile() {
        return new Unknown("Injection volume unknown: a single signal file does not record it");
    }

    /** Reads Result.xml's {@code InjVolume}, in µL unless it names mL or nL. ChemStation gives a negative number when it has no volume. */
    static InjectionVolume fromResultXml(String raw) {
        Unknown unreadable = new Unknown("Injection volume unknown: Result.xml gives no readable InjVolume");
        if (raw == null || raw.isBlank()) return unreadable;
        String s = raw.trim().replace('\u00A0', ' ').replace(",", ".").toLowerCase();
        var m = Pattern.compile("([+-]?\\d+(?:\\.\\d+)?)").matcher(s);
        if (!m.find()) return unreadable;
        double v = Double.parseDouble(m.group(1));
        if (v < 0) return new Unknown("Injection volume unknown: ChemStation reports InjVolume " + raw.trim());
        if (s.contains("ml")) return new Known(v * 1000.0);
        if (s.contains("nl")) return new Known(v / 1000.0);
        return new Known(v);
    }
}
