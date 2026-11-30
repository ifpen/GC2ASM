package fr.ifpen.allotropeconverters.gc.chemstation.mapping;

import fr.ifpen.allotropeconverters.allotrope_models.*;
import fr.ifpen.allotropeconverters.allotrope_models.gc.*;
import fr.ifpen.allotropeconverters.gc.chemstation.domain.DetectorKind;
import fr.ifpen.allotropeconverters.gc.chemstation.infra.ResultXmlReader;

import java.util.ArrayList;
import java.util.List;

public class DeviceMapping {

    public GcDeviceSystemDocument toDeviceSystem(ResultXmlReader.ResultData data) {
        GcDeviceSystemDocument system = new GcDeviceSystemDocument();
        system.setAssetManagementIdentifier(data.instrumentName());

        List<DeviceDocument> devices = new ArrayList<>();
        for (var s : data.signals()) {
            DeviceDocument device = new DeviceDocument();
            device.setDeviceType(DetectorKind.fromRaw(s.detectorRaw()).toAllotropeName());
            devices.add(device);
        }
        system.setDeviceDocument(devices);
        return system;
    }

    public ChromatographyDeviceControlAggregateDocument toDeviceControlForSignal(ResultXmlReader.SignalRecord signal) {
        ChromatographyDeviceControlDocument ctrl = new ChromatographyDeviceControlDocument();
        ctrl.setDeviceType(DetectorKind.fromRaw(signal.detectorRaw()).toAllotropeName());
        ChromatographyDeviceControlAggregateDocument agg = new ChromatographyDeviceControlAggregateDocument();
        agg.setDeviceControlDocument(List.of(ctrl));
        return agg;
    }
}
