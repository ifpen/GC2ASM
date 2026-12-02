package fr.ifpen.allotropeconverters.gc;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import fr.ifpen.allotropeconverters.allotrope_models.gc.GasChromatographySimpleModel;
import fr.ifpen.allotropeconverters.gc.chemstation.ChemStationToAllotropeMapper;
import fr.ifpen.allotropeconverters.gc.chemstation.ChemStationToAllotropeMapperBuilder;
import jakarta.xml.bind.JAXBException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

class AllotropeConversionToolsTests {

    private static void convertAndAssertJson(Path folderPath, ChemStationToAllotropeMapper mapper) throws JAXBException, IOException {
        AllotropeConversionTools allotropeConversionTools = new AllotropeConversionTools(mapper);

        ObjectNode node = allotropeConversionTools.convertFolderToAllotropeTree(folderPath);
        Assertions.assertThat(node).isNotNull();

        Schema referenceSchema = getJsonSchemaFromClasspath();
        List<com.networknt.schema.Error> errors = referenceSchema.validate(node.toString(), InputFormat.JSON);
        Assertions.assertThat(errors).isEmpty();
    }

    private static Schema getJsonSchemaFromClasspath() throws IOException {
        SchemaRegistry registry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);
        return registry.getSchema(Files.readString(TestConstants.RESOURCE_SCHEMA_FILE), InputFormat.JSON);
    }

    @Test
    void returnsValidJsonForV179() throws Exception {
        ChemStationToAllotropeMapper mapper = new ChemStationToAllotropeMapperBuilder().withZoneId(TestConstants.TIME_ZONE_PARIS).build();
        convertAndAssertJson(TestConstants.RESOURCE_V_179_D_FOLDER, mapper);
    }

    @Test
    void returnsValidJsonForV181() throws Exception {
        ChemStationToAllotropeMapper mapper = new ChemStationToAllotropeMapperBuilder().withZoneId(TestConstants.TIME_ZONE_PARIS)
                                                                                       .withAcqTxtFilename("acq_columInfoFixed.txt")
                                                                                       .build();
        convertAndAssertJson(TestConstants.RESOURCE_V_181_D_FOLDER, mapper);
    }

    @Test
    void returnsValidJsonForThreeChannels() throws Exception {
        ChemStationToAllotropeMapper mapper = new ChemStationToAllotropeMapperBuilder().withZoneId(TestConstants.TIME_ZONE_PARIS).build();
        convertAndAssertJson(TestConstants.RESOURCE_THREE_CHANNELS_D_FOLDER, mapper);
    }

    @Test
    void writesAValidInjectionVolumeForASingleSignalFile() throws Exception {
        ChemStationToAllotropeMapper mapper = new ChemStationToAllotropeMapperBuilder().withZoneId(TestConstants.TIME_ZONE_PARIS).build();
        ObjectNode node = new AllotropeConversionTools(mapper).convertChFileToAllotropeTree(TestConstants.RESOURCE_V_179_D_CH_FILE);

        // The whole document is not valid yet (no device document, no device control aggregate document):
        // only the injection document is checked here.
        List<com.networknt.schema.Error> errors = getJsonSchemaFromClasspath().validate(node.toString(), InputFormat.JSON);
        Assertions.assertThat(errors)
                  .extracting(com.networknt.schema.Error::toString)
                  .noneMatch(error -> error.contains("injection document"));
    }

    @Test
    void readAllotropeFromInputStream() throws Exception {
        ChemStationToAllotropeMapper mapper = new ChemStationToAllotropeMapperBuilder().withZoneId(TestConstants.TIME_ZONE_PARIS).build();
        AllotropeConversionTools allotropeConversionTools = new AllotropeConversionTools(mapper);

        ObjectNode allotropeTree = allotropeConversionTools.convertFolderToAllotropeTree(TestConstants.RESOURCE_V_179_D_FOLDER);
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(allotropeTree.toPrettyString().getBytes(StandardCharsets.UTF_8));
        GasChromatographySimpleModel result = AllotropeConversionTools.readAllotropeFromInputStream(byteArrayInputStream);

        Assertions.assertThat(result).isNotNull();
    }
}
