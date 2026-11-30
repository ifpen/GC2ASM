package fr.ifpen.allotropeconverters.gc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.ifpen.allotropeconverters.gc.chemstation.ChemStationToAllotropeMapperBuilder;
import fr.ifpen.allotropeconverters.gc.chemstation.chfile.ChFile;
import fr.ifpen.allotropeconverters.gc.chemstation.chfile.ChFileFactory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The Chromatogram as written in the ASM Document, checked on the JSON itself: the schema test can't catch wrong
 * property names, since the ASM schema allows unknown properties and requires none of the cube's (#140, #143).
 * Only what must be present is asserted, never what must be absent.
 */
class ChromatogramWireFormatTests {

    @Test
    void chromatogramIsWrittenAsAnAsmDataCube() throws Exception {
        AllotropeConversionTools tools = new AllotropeConversionTools(
                new ChemStationToAllotropeMapperBuilder().withZoneId(TestConstants.TIME_ZONE_PARIS).build());
        ChFile chFile = new ChFileFactory().getChFile(TestConstants.RESOURCE_V_179_D_CH_FILE);
        int pointCount = chFile.getValues().size();

        ObjectNode document = tools.convertFolderToAllotropeTree(TestConstants.RESOURCE_V_179_D_FOLDER);

        List<JsonNode> cubes = document.findValues("chromatogram data cube");
        assertThat(cubes).as("chromatogram data cubes").hasSize(1);
        JsonNode cube = cubes.get(0);

        JsonNode structure = cube.path("cube-structure");
        assertThat(structure.isObject()).as("cube-structure is present").isTrue();

        JsonNode dimensions = structure.path("dimensions");
        assertThat(dimensions.size()).as("cube-structure dimensions").isEqualTo(1);
        assertThat(dimensions.get(0).path("@componentDatatype").asText()).isEqualTo("double");
        assertThat(dimensions.get(0).path("concept").asText()).isEqualTo("retention time");
        assertThat(dimensions.get(0).path("unit").asText()).isEqualTo("s");

        JsonNode measures = structure.path("measures");
        assertThat(measures.size()).as("cube-structure measures").isEqualTo(1);
        assertThat(measures.get(0).path("@componentDatatype").asText()).isEqualTo("double");
        assertThat(measures.get(0).path("concept").asText()).isEqualTo("electric current");
        assertThat(measures.get(0).path("unit").asText()).isEqualTo("pA");

        JsonNode data = cube.path("data");
        assertThat(data.isObject()).as("data is present").isTrue();
        assertThat(data.path("dimensions").size()).as("data dimensions").isEqualTo(1);
        assertThat(data.path("dimensions").get(0).size()).as("retention times").isEqualTo(pointCount);
        assertThat(data.path("measures").size()).as("data measures").isEqualTo(1);
        assertThat(data.path("measures").get(0).size()).as("signal values").isEqualTo(pointCount);
    }
}
