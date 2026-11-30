package fr.ifpen.allotropeconverters.gc.chemstation.mapping;

import fr.ifpen.allotropeconverters.allotrope_models.*;
import fr.ifpen.allotropeconverters.allotrope_models.gc.*;
import fr.ifpen.allotropeconverters.gc.chemstation.infra.CompoundType;
import fr.ifpen.allotropeconverters.gc.chemstation.chfile.ChFile;
import fr.ifpen.allotropeconverters.gc.chemstation.domain.CompoundPeak;
import fr.ifpen.allotropeconverters.gc.chemstation.domain.IntegrationRow;
import fr.ifpen.allotropeconverters.gc.chemstation.infra.ResultXmlReader;
import fr.ifpen.allotropeconverters.gc.chemstation.service.PeakAssociationService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Mappe un GcMeasurementDocument pour un Signal :
 * - type de détection (detector brut),
 * - chromatogramme (cube),
 * - colonne (depuis acq.txt),
 * - pics : liste venant des Integration Results, enrichie si un Compound peak match (SignalDesc + RetTime).
 */
public class MeasurementDocumentMapper {

    private final PeakMapper peakMapper = new PeakMapper();
    private final ColumnInformationMapper columnInformationMapper = new ColumnInformationMapper();
    private final SampleDocumentMapper sampleDocumentMapper;
    private final InjectionDocumentMapper injectionDocumentMapper;
    private final DeviceControlAggregateDocumentMapper deviceControlAggregateDocumentMapper;
    private final ChromatogramDataCubeMapper dataCubeMapper = new ChromatogramDataCubeMapper();
    private final PeakAssociationService peakAssociationService;

    public MeasurementDocumentMapper(SampleDocumentMapper sampleDocumentMapper, InjectionDocumentMapper injectionDocumentMapper, DeviceControlAggregateDocumentMapper deviceControlAggregateDocumentMapper, PeakAssociationService peakAssociationService) {
        this.sampleDocumentMapper = sampleDocumentMapper;
        this.injectionDocumentMapper = injectionDocumentMapper;
        this.deviceControlAggregateDocumentMapper = deviceControlAggregateDocumentMapper;
        this.peakAssociationService = peakAssociationService;
    }

    public GcMeasurementDocument toMeasurementDocumentForSignal(ResultXmlReader.SignalRecord signal,
                                                              ResultXmlReader.ResultData resultData,
                                                              ChFile chFile,
                                                              Map<String, Map<Double, CompoundPeak>> compoundIndex,
                                                              Path acqTxtPath) throws IOException {

        GcMeasurementDocument measurement = createMeasurementDocument(chFile);

        measurement.setDetectionType(signal.detectorRaw());

        measurement.setChromatogramDataCube(dataCubeMapper.readChromatogramDataCube(chFile));
        measurement.setMeasurementIdentifier("");

        GcChromatographyColumnDocument column = columnInformationMapper.readColumnDocumentFromFile(acqTxtPath);
        measurement.setChromatographyColumnDocument(column);

        GcSampleDocument sample = sampleDocumentMapper.toSampleDocument(resultData, chFile.getSampleName());
        measurement.setSampleDocument(sample);


        GcInjectionDocument injection = injectionDocumentMapper.toInjectionDocument(resultData);
        measurement.setInjectionDocument(injection);


        measurement.setDeviceControlAggregateDocument(
                deviceControlAggregateDocumentMapper.toDeviceControlAggregateDocument(signal));

        List<ChromatographyPeak> peaks = new ArrayList<>();
        String signalDescUpper = signal.signalDescription().trim().toUpperCase();

        for (IntegrationRow row : signal.integrationRows()) {
            var matched = peakAssociationService.findCompoundFor(compoundIndex, signalDescUpper, row.retentionTimeMinutes());
            ChromatographyPeak peak;
            if (matched.isPresent()) {
                peak = peakMapper.mapPeakFromCompound((CompoundType) matched.orElseThrow().jaxbCompound());
            } else {
                peak = new ChromatographyPeak();

                if (row.retentionTimeMinutes() != null) {
                    SecondsQuantityValue peakRetentionTime = new SecondsQuantityValue();
                    peakRetentionTime.setUnit(SecondsQuantityValue.UnitEnum.S);
                    peakRetentionTime.setValue(row.retentionTimeMinutes() * 60);
                    peak.setRetentionTime(peakRetentionTime);
                }
                if (row.area() != null){
                    QuantityValue peakPeakArea = new QuantityValue();
                    peakPeakArea.setUnit("pA.S");
                    peakPeakArea.setValue(row.area() * 60);
                    peak.setPeakArea(peakPeakArea);
                }
                if (row.height() != null) {
                    QuantityValue peakPeakHeight = new QuantityValue();
                    peakPeakHeight.setUnit("pA");
                    peakPeakHeight.setValue(row.height());
                    peak.setPeakHeight(peakPeakHeight);
                }

                if (row.width() != null){
                    SecondsQuantityValue peakPeakWidthAtHalfHeight = new SecondsQuantityValue();
                    peakPeakWidthAtHalfHeight.setUnit(SecondsQuantityValue.UnitEnum.S);
                    peakPeakWidthAtHalfHeight.setValue(row.width() * 60);
                    peak.setPeakWidthAtHalfHeight(peakPeakWidthAtHalfHeight);
                }

                if (row.peakStart() != null){
                    QuantityValue peakPeakStart = new QuantityValue();
                    peakPeakStart.setUnit("s");
                    peakPeakStart.setValue(row.peakStart() * 60);
                    peak.setPeakStart(peakPeakStart);
                }

                if (row.peakEnd() != null){
                    QuantityValue peakPeakEnd = new QuantityValue();
                    peakPeakEnd.setUnit("s");
                    peakPeakEnd.setValue(row.peakEnd() * 60);
                    peak.setPeakEnd(peakPeakEnd);
                }

                if (row.relativeHeight() != null){
                    PercentQuantityValue relativePeakHeight = new PercentQuantityValue();
                    relativePeakHeight.setValue(row.relativeHeight());
                    relativePeakHeight.setUnit(PercentQuantityValue.UnitEnum.PERCENT);
                    peak.setRelativePeakHeight(relativePeakHeight);
                }

                if (row.relativeArea() != null){
                    PercentQuantityValue relativePeakArea = new PercentQuantityValue();
                    relativePeakArea.setValue(row.relativeArea());
                    relativePeakArea.setUnit(PercentQuantityValue.UnitEnum.PERCENT);
                    peak.setRelativePeakArea(relativePeakArea);
                }

                if (row.symmetryFactor() != null){
                    UnitlessQuantityValue peakAsymmetryFactorMeasuredAt5Height =
                            new UnitlessQuantityValue();
                    peakAsymmetryFactorMeasuredAt5Height.setValue(row.symmetryFactor());
                    peakAsymmetryFactorMeasuredAt5Height.setUnit(UnitlessQuantityValue.UnitEnum._UNITLESS_);
                    peak.setAsymmetryFactorMeasuredAt5PercentHeight(peakAsymmetryFactorMeasuredAt5Height);

                }
            }
            peaks.add(peak);
        }

        ChromatographyProcessedDataDocument processed = new ChromatographyProcessedDataDocument();
        ChromatographyPeakList peakList = new ChromatographyPeakList();
        peakList.setPeak(peaks);
        processed.setPeakList(peakList);

        ChromatographyProcessedDataAggregateDocument processedAggregate = new ChromatographyProcessedDataAggregateDocument();
        processedAggregate.setProcessedDataDocument(List.of(processed));
        measurement.setProcessedDataAggregateDocument(processedAggregate);

        return measurement;
    }

    public GcMeasurementDocument createMeasurementDocument(ChFile chFile){
        GcMeasurementDocument measurementDocument = new GcMeasurementDocument();

        measurementDocument.setChromatogramDataCube(dataCubeMapper.readChromatogramDataCube(chFile));
        measurementDocument.setMeasurementIdentifier("");

        GcChromatographyColumnDocument column = columnInformationMapper.getDefaultColumnInformation();
        measurementDocument.setChromatographyColumnDocument(column);

        GcInjectionDocument injectionDocument = injectionDocumentMapper.toInjectionDocument(chFile);
        measurementDocument.setInjectionDocument(injectionDocument);

        GcSampleDocument sampleDocument = sampleDocumentMapper.toSampleDocument(chFile);
        measurementDocument.setSampleDocument(sampleDocument);

        ChromatographyPeakList peakList = new ChromatographyPeakList();
        peakList.setPeak(Collections.emptyList());

        ChromatographyProcessedDataDocument processedDataDocument = new ChromatographyProcessedDataDocument();
        processedDataDocument.setPeakList(peakList);

        ChromatographyProcessedDataAggregateDocument processedDataAggregateDocument = new ChromatographyProcessedDataAggregateDocument();
        processedDataAggregateDocument.setProcessedDataDocument(List.of(processedDataDocument));

        measurementDocument.setProcessedDataAggregateDocument(processedDataAggregateDocument);

        return measurementDocument;

    }
}
