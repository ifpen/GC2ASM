package fr.ifpen.allotropeconverters.gc.chemstation.mapping;

import fr.ifpen.allotropeconverters.allotrope_models.ChromatographyDeviceControlAggregateDocument;
import fr.ifpen.allotropeconverters.allotrope_models.ChromatographyDeviceControlDocument;
import fr.ifpen.allotropeconverters.gc.chemstation.domain.DetectorKind;
import fr.ifpen.allotropeconverters.gc.chemstation.infra.ResultXmlReader;

import java.util.List;

/** Mappe les métadonnées de contrôle device pour un signal. */
public class DeviceControlAggregateDocumentMapper {

    public ChromatographyDeviceControlAggregateDocument toDeviceControlAggregateDocument(ResultXmlReader.SignalRecord signal) {
        ChromatographyDeviceControlDocument control = new ChromatographyDeviceControlDocument();
        control.setDeviceType(DetectorKind.fromRaw(signal.detectorRaw()).toAllotropeName());
        ChromatographyDeviceControlAggregateDocument aggregate = new ChromatographyDeviceControlAggregateDocument();
        aggregate.setDeviceControlDocument(List.of(control));
        return aggregate;
    }
}
