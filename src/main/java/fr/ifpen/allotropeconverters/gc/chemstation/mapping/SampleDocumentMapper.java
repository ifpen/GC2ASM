package fr.ifpen.allotropeconverters.gc.chemstation.mapping;

import fr.ifpen.allotropeconverters.allotrope_models.gc.GcSampleDocument;
import fr.ifpen.allotropeconverters.gc.chemstation.chfile.ChFile;
import fr.ifpen.allotropeconverters.gc.chemstation.infra.ResultXmlReader;


public class SampleDocumentMapper {

    /**
     * @param resultData  données XML (Result.xml)
     * @param sampleNameFromCh nom d’échantillon lu du .ch (priorisé si non vide)
     */
    public GcSampleDocument toSampleDocument(ResultXmlReader.ResultData resultData, String sampleNameFromCh) {
        GcSampleDocument sample = new GcSampleDocument();

        String sampleId = (sampleNameFromCh != null && !sampleNameFromCh.isBlank())
                ? sampleNameFromCh
                : resultData.sampleNameFromXml();

        sample.setSampleIdentifier(sampleId);
        sample.setWrittenName(sampleId);
        sample.setDescription(resultData.sampleDescription());

        return sample;
    }

    public GcSampleDocument toSampleDocument(ChFile chFile){
        GcSampleDocument sampleDocument = new GcSampleDocument();
        sampleDocument.setSampleIdentifier(chFile.getSampleName());
        sampleDocument.setWrittenName(chFile.getSampleName());

        return sampleDocument;
    }
}
