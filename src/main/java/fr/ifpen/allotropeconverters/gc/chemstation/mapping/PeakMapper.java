package fr.ifpen.allotropeconverters.gc.chemstation.mapping;

import fr.ifpen.allotropeconverters.allotrope_models.*;
import fr.ifpen.allotropeconverters.gc.chemstation.domain.IntegrationRow;
import fr.ifpen.allotropeconverters.gc.chemstation.infra.CompoundType;

/**
 * Builds a peak from its integration row, the source of its measured values,
 * then names it from the compound it matched, if any.
 */
public class PeakMapper {

    PeakMapper() {}

    /**
     * @param signalUnits the units of the signal the row was integrated on
     */
    ChromatographyPeak mapPeakFromIntegrationRow(IntegrationRow row, SignalUnits signalUnits) {
        ChromatographyPeak peak = new ChromatographyPeak();

        if (row.retentionTimeMinutes() != null) {
            peak.setRetentionTime(seconds(row.retentionTimeMinutes()));
        }

        if (row.area() != null) {
            QuantityValue peakArea = new QuantityValue();
            peakArea.setUnit(signalUnits.areaUnit());
            peakArea.setValue(row.area() * signalUnits.heightScale());
            peak.setPeakArea(peakArea);
        }

        if (row.height() != null) {
            QuantityValue peakHeight = new QuantityValue();
            peakHeight.setUnit(signalUnits.heightUnit());
            peakHeight.setValue(row.height() * signalUnits.heightScale());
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
