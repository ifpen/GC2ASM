package fr.ifpen.allotropeconverters.gc.chemstation.mapping;

import fr.ifpen.allotropeconverters.allotrope_models.*;
import fr.ifpen.allotropeconverters.gc.chemstation.domain.IntegrationRow;
import fr.ifpen.allotropeconverters.gc.chemstation.domain.SignalUnit;
import fr.ifpen.allotropeconverters.gc.chemstation.infra.CompoundType;

/**
 * Builds a peak from its integration row, the source of its measured values,
 * then names it from the compound it matched, if any.
 */
public class PeakMapper {

    PeakMapper() {}

    /**
     * The Signal unit of the peaks integrated on a signal, from Result.xml {@code <XUnits>} and {@code <YUnits>}.
     * Peaks are only read timed in minutes, and in the Signal unit of their chromatogram: otherwise their heights and
     * areas would not be on the same basis as the chromatogram they were integrated on.
     *
     * @param chromatogramUnit the Signal unit the signal file reports for the same signal
     */
    static SignalUnit signalUnitOf(String xUnits, String yUnits, SignalUnit chromatogramUnit) {
        if (xUnits == null || !xUnits.trim().equals("min")) {
            throw new IllegalArgumentException("Unsupported signal time unit: " + xUnits + " (expected min)");
        }
        SignalUnit peakUnit = SignalUnit.parse(yUnits);
        if (!peakUnit.equals(chromatogramUnit)) {
            throw new IllegalArgumentException("Peaks in " + yUnits + " (Result.xml) are not in the Signal unit of their chromatogram "
                    + "(signal file: " + chromatogramUnit + ")");
        }
        return peakUnit;
    }

    /**
     * @param signalUnit the Signal unit of the signal the row was integrated on: heights and areas are written in its ASM unit
     */
    ChromatographyPeak mapPeakFromIntegrationRow(IntegrationRow row, SignalUnit signalUnit) {
        ChromatographyPeak peak = new ChromatographyPeak();

        if (row.retentionTimeMinutes() != null) {
            peak.setRetentionTime(seconds(row.retentionTimeMinutes()));
        }

        if (row.area() != null) {
            QuantityValue peakArea = new QuantityValue();
            peakArea.setUnit(signalUnit.asmAreaUnit());
            peakArea.setValue(signalUnit.toAsm(row.area()));
            peak.setPeakArea(peakArea);
        }

        if (row.height() != null) {
            QuantityValue peakHeight = new QuantityValue();
            peakHeight.setUnit(signalUnit.asmUnit());
            peakHeight.setValue(signalUnit.toAsm(row.height()));
            peak.setPeakHeight(peakHeight);
        }

        if (row.width() != null) {
            peak.setPeakWidthAtHalfHeight(seconds(row.width()));
        }

        if (row.peakStart() != null) {
            QuantityValue peakStart = new QuantityValue();
            peakStart.setUnit("s");
            peakStart.setValue(row.peakStart() * 60);
            peak.setPeakStart(peakStart);
        }

        if (row.peakEnd() != null) {
            QuantityValue peakEnd = new QuantityValue();
            peakEnd.setUnit("s");
            peakEnd.setValue(row.peakEnd() * 60);
            peak.setPeakEnd(peakEnd);
        }

        if (row.relativeHeight() != null) {
            peak.setRelativePeakHeight(percent(row.relativeHeight()));
        }

        if (row.relativeArea() != null) {
            peak.setRelativePeakArea(percent(row.relativeArea()));
        }

        if (row.symmetryFactor() != null) {
            peak.setAsymmetryFactorMeasuredAt5PercentHeight(unitless(row.symmetryFactor()));
        }

        return peak;
    }

    /**
     * Adds what only the matched compound knows: its identifier, name and plate count.
     */
    public void identifyPeak(ChromatographyPeak peak, CompoundType compoundType) {
        peak.setIdentifier(compoundType.getCompoundID().toString());
        peak.setWrittenName(compoundType.getName());

        if (compoundType.getPlatesHalfWidth() != null) {
            peak.setNumberOfTheoreticalPlatesByPeakWidthAtHalfHeight(
                    unitless(Double.parseDouble(compoundType.getPlatesHalfWidth().getContent())));
        }
    }

    private static SecondsQuantityValue seconds(double minutes) {
        SecondsQuantityValue value = new SecondsQuantityValue();
        value.setUnit(SecondsQuantityValue.UnitEnum.S);
        value.setValue(minutes * 60);
        return value;
    }

    private static PercentQuantityValue percent(double percent) {
        PercentQuantityValue value = new PercentQuantityValue();
        value.setUnit(PercentQuantityValue.UnitEnum.PERCENT);
        value.setValue(percent);
        return value;
    }

    private static UnitlessQuantityValue unitless(double number) {
        UnitlessQuantityValue value = new UnitlessQuantityValue();
        value.setUnit(UnitlessQuantityValue.UnitEnum._UNITLESS_);
        value.setValue(number);
        return value;
    }
}
