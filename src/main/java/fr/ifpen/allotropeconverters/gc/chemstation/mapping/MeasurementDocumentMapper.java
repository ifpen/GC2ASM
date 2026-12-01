package fr.ifpen.allotropeconverters.gc.chemstation.mapping;

import fr.ifpen.allotropeconverters.allotrope_models.*;
import fr.ifpen.allotropeconverters.allotrope_models.gc.*;
import fr.ifpen.allotropeconverters.gc.chemstation.infra.CompoundType;
import fr.ifpen.allotropeconverters.gc.chemstation.chfile.ChFile;
import fr.ifpen.allotropeconverters.gc.chemstation.domain.CompoundPeak;
import fr.ifpen.allotropeconverters.gc.chemstation.domain.IntegrationRow;
import fr.ifpen.allotropeconverters.gc.chemstation.domain.SignalUnit;
import fr.ifpen.allotropeconverters.gc.chemstation.infra.ResultXmlReader;
import fr.ifpen.allotropeconverters.gc.chemstation.service.PeakAssociationService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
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

        GcMeasurementDocument measurement = newMeasurementDocumentFor(chFile);

        measurement.setDetectionType(signal.detectorRaw());

        GcChromatographyColumnDocument column = columnInformationMapper.readColumnDocumentFromFile(acqTxtPath);
        measurement.setChromatographyColumnDocument(column);

        GcSampleDocument sample = sampleDocumentMapper.toSampleDocument(resultData, chFile.getSampleName());
        measurement.setSampleDocument(sample);


        GcInjectionDocument injection = injectionDocumentMapper.toInjectionDocument(resultData);
        measurement.setInjectionDocument(injection);


        measurement.setDeviceControlAggregateDocument(
                deviceControlAggregateDocumentMapper.toDeviceControlAggregateDocument(signal));

        List<ChromatographyPeak> peaks = new ArrayList<>();
        SignalUnit signalUnit = signal.integrationRows().isEmpty() ? null : PeakMapper.signalUnitOf(signal.xUnits(), signal.yUnits(), chFile.getSignalUnit());
        String signalDescUpper = signal.signalDescription().trim().toUpperCase();

        for (IntegrationRow row : signal.integrationRows()) {
            var matched = peakAssociationService.findCompoundFor(compoundIndex, signalDescUpper, row.retentionTimeMinutes());
            ChromatographyPeak peak = peakMapper.mapPeakFromIntegrationRow(row, signalUnit);
            matched.ifPresent(compound -> peakMapper.identifyPeak(peak, (CompoundType) compound.jaxbCompound()));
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
        GcMeasurementDocument measurementDocument = newMeasurementDocumentFor(chFile);

        GcChromatographyColumnDocument column = columnInformationMapper.getDefaultColumnInformation();
        measurementDocument.setChromatographyColumnDocument(column);

        GcInjectionDocument injectionDocument = injectionDocumentMapper.toInjectionDocument(chFile);
        measurementDocument.setInjectionDocument(injectionDocument);

        GcSampleDocument sampleDocument = sampleDocumentMapper.toSampleDocument(chFile);
        measurementDocument.setSampleDocument(sampleDocument);

        ChromatographyPeakList peakList = new ChromatographyPeakList();
        peakList.setPeak(List.of());

        ChromatographyProcessedDataDocument processedDataDocument = new ChromatographyProcessedDataDocument();
        processedDataDocument.setPeakList(peakList);

        ChromatographyProcessedDataAggregateDocument processedDataAggregateDocument = new ChromatographyProcessedDataAggregateDocument();
        processedDataAggregateDocument.setProcessedDataDocument(List.of(processedDataDocument));

        measurementDocument.setProcessedDataAggregateDocument(processedDataAggregateDocument);

        return measurementDocument;

    }

    /** The parts both paths take from the .ch file: the chromatogram and the (empty) measurement identifier. */
    private GcMeasurementDocument newMeasurementDocumentFor(ChFile chFile) {
        GcMeasurementDocument measurementDocument = new GcMeasurementDocument();
        measurementDocument.setChromatogramDataCube(dataCubeMapper.readChromatogramDataCube(chFile));
        measurementDocument.setMeasurementIdentifier("");
        return measurementDocument;
    }
}
