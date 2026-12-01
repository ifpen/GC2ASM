package fr.ifpen.allotropeconverters.gc.chemstation.mapping;

import fr.ifpen.allotropeconverters.allotrope_models.ChromatogramDataCube;
import fr.ifpen.allotropeconverters.allotrope_models.ChromatogramMeasure;
import fr.ifpen.allotropeconverters.gc.TestConstants;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;

class ChromatogramDataCubeMapperTests {

    @Test
    void returnsChromatogramDataCube() throws IOException {
        ChromatogramDataCubeMapper mapper = new ChromatogramDataCubeMapper();

        ChromatogramDataCube chromatogramDataCube = mapper.readChromatogramDataCube(TestConstants.RESOURCE_V_179_D_CH_FILE);
        Assertions.assertNotNull(chromatogramDataCube);
    }

    @Test
    void returnsChromatogramDataCubeDataCorrect() throws IOException {
        ChromatogramDataCubeMapper mapper = new ChromatogramDataCubeMapper();

        ChromatogramDataCube chromatogramDataCube = mapper.readChromatogramDataCube(TestConstants.RESOURCE_V_179_D_CH_FILE);
        Assertions.assertEquals("FID1A, Front Signal", chromatogramDataCube.getLabel());
    }

    @Test
    void namesTheDetectorAfterTheFileWhenTheHeaderHasNone() throws IOException {
        // V181's FID1A.ch has no detector name in its header.
        ChromatogramDataCubeMapper mapper = new ChromatogramDataCubeMapper();

        ChromatogramDataCube chromatogramDataCube = mapper.readChromatogramDataCube(TestConstants.RESOURCE_V_181_D_CH_FILE);

        Assertions.assertEquals("FID1A", chromatogramDataCube.getLabel());
        ChromatogramMeasure measure = chromatogramDataCube.getCubeStructure().getMeasures().get(0);
        Assertions.assertEquals("electric current", measure.getConcept());
        Assertions.assertEquals("pA", measure.getUnit());
    }

    @Test
    void writesATcdChromatogramAsAVoltageInMillivolts() throws IOException {
        ChromatogramDataCubeMapper mapper = new ChromatogramDataCubeMapper();

        ChromatogramDataCube chromatogramDataCube = mapper.readChromatogramDataCube(TestConstants.RESOURCE_THREE_CHANNELS_D_TCD2B_CH_FILE);

        ChromatogramMeasure measure = chromatogramDataCube.getCubeStructure().getMeasures().get(0);
        Assertions.assertEquals("voltage", measure.getConcept());
        Assertions.assertEquals("mV", measure.getUnit());
    }
}
