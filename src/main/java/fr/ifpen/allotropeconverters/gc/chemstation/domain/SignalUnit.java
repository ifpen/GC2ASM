package fr.ifpen.allotropeconverters.gc.chemstation.domain;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A Signal unit as ChemStation reports it, such as {@code pA} or {@code 25 µV}, and the ASM unit its values are written in.
 * <p>
 * ChemStation may scale the unit: in {@code 25 µV}, values are counts of 25 µV. {@link #scale()} is that 25, and
 * {@link #toAsmFactor()} converts the unscaled unit (µV) to the ASM unit (mV).
 * <p>
 * Only units seen in ChemStation files are accepted: any other fails rather than being written in a false unit.
 *
 * @param scale       the scale ChemStation puts before the unit, 1 when there is none
 * @param concept     the ASM concept of what the detector measures
 * @param asmUnit     the unit the ASM schema imposes for that concept
 * @param toAsmFactor the factor from the unscaled unit to the ASM unit
 */
public record SignalUnit(double scale, String concept, String asmUnit, double toAsmFactor) {

    // \h, unlike \s or trim(), also matches a non-breaking space.
    private static final Pattern SCALED_UNIT = Pattern.compile("^\\h*(\\d+(?:\\.\\d+)?)?\\h*([^\\s\\h]+)\\h*$");

    public static SignalUnit parse(String reported) {
        Matcher matcher = SCALED_UNIT.matcher(reported == null ? "" : reported.strip());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Unsupported signal unit: " + reported);
        }
        double scale = matcher.group(1) == null ? 1 : Double.parseDouble(matcher.group(1));
        return switch (matcher.group(2)) {
            case "pA" -> new SignalUnit(scale, "electric current", "pA", 1);
            // The micro sign (U+00B5), the Greek mu (U+03BC) or an ASCII u.
            case "\u00B5V", "\u03BCV", "uV" -> new SignalUnit(scale, "voltage", "mV", 0.001);
            case "mV" -> new SignalUnit(scale, "voltage", "mV", 1);
            default -> throw new IllegalArgumentException("Unsupported signal unit: " + reported);
        };
    }

    /** Converts a value counted in this Signal unit, such as a peak height, to the ASM unit. */
    public double toAsm(double count) {
        return count * scale * toAsmFactor;
    }

    /** The ASM unit of a peak area: the ASM unit times seconds. */
    public String asmAreaUnit() {
        return asmUnit + ".s";
    }
}
