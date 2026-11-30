package fr.ifpen.allotropeconverters.gc.chemstation.mapping;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The units a ChemStation signal reports its integration results in, from Result.xml
 * {@code <XUnits>} and {@code <YUnits>}.
 * <p>
 * ChemStation may scale the signal unit, as in {@code 25 µV}: heights are then counts of 25 µV.
 * The scale is split off here, so that heights times {@code heightScale} are in {@code heightUnit}.
 */
record SignalUnits(double heightScale, String heightUnit) {

    private static final Pattern SCALED_UNIT = Pattern.compile("^(\\d+(?:\\.\\d+)?)?\\s*(\\S+)$");

    static SignalUnits of(String xUnits, String yUnits) {
        if (xUnits == null || !xUnits.trim().equals("min")) {
            throw new IllegalArgumentException("Unsupported signal time unit: " + xUnits + " (expected min)");
        }
        Matcher matcher = SCALED_UNIT.matcher(yUnits == null ? "" : yUnits.trim());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Unsupported signal unit: " + yUnits);
        }
        double scale = matcher.group(1) == null ? 1 : Double.parseDouble(matcher.group(1));
        return new SignalUnits(scale, matcher.group(2));
    }

    String areaUnit() {
        return heightUnit + ".s";
    }
}
