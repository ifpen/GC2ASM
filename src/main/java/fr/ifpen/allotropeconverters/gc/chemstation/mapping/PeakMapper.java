package fr.ifpen.allotropeconverters.gc.chemstation.mapping;

import fr.ifpen.allotropeconverters.allotrope_models.*;
import fr.ifpen.allotropeconverters.gc.chemstation.infra.CompoundType;

public class PeakMapper {

    PeakMapper() {}

    public ChromatographyPeak mapPeakFromCompound(CompoundType compoundType) {
        ChromatographyPeak peak = new ChromatographyPeak();
        peak.setIdentifier(compoundType.getCompoundID().toString());
        peak.setWrittenName(compoundType.getName());

        QuantityValue peakHeight = new QuantityValue();
        peakHeight.setValue(Double.parseDouble(compoundType.getHeight().getContent()));
        peakHeight.setUnit(compoundType.getHeight().getUnit());
        peak.setPeakHeight(peakHeight);

        if (compoundType.getPlatesHalfWidth() != null) {
            UnitlessQuantityValue theoreticalPlatesChromatographyHalfWidth =
                    new UnitlessQuantityValue();
            theoreticalPlatesChromatographyHalfWidth.setValue(Double.parseDouble(compoundType.getPlatesHalfWidth().getContent()));
            theoreticalPlatesChromatographyHalfWidth.setUnit(UnitlessQuantityValue.UnitEnum._UNITLESS_);
            peak.setNumberOfTheoreticalPlatesByPeakWidthAtHalfHeight(theoreticalPlatesChromatographyHalfWidth);
        }

        if (compoundType.getMeasRetTime() != null) {
            SecondsQuantityValue retentionTime = getPeakRetentionTime(compoundType);
            peak.setRetentionTime(retentionTime);
        }

        if (compoundType.getArea() != null) {
            QuantityValue peakArea = new QuantityValue();
            peakArea.setValue(Double.parseDouble(compoundType.getArea().getContent()));
            peakArea.setUnit(formatUnitAsSI(compoundType.getArea().getUnit()));
            peak.setPeakArea(peakArea);
        }

        return peak;
    }

    private static SecondsQuantityValue getPeakRetentionTime(CompoundType compoundType) {
        SecondsQuantityValue retentionTime = new SecondsQuantityValue();
        double fileValue = Double.parseDouble(compoundType.getMeasRetTime().getContent());
        String unit = compoundType.getMeasRetTime().getUnit();

        SecondsQuantityValue.UnitEnum unitEnum;

        if (unit.equals("min")) {
            fileValue = fileValue * 60;
        }

        unitEnum = SecondsQuantityValue.UnitEnum.S;

        retentionTime.setValue(fileValue);
        retentionTime.setUnit(unitEnum);
        return retentionTime;
    }

    private String formatUnitAsSI(String unit) {
        return unit.replace("*", ".");
    }
}
