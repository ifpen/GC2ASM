package fr.ifpen.allotropeconverters.gc.chemstation.chfile;

import fr.ifpen.allotropeconverters.gc.TestConstants;
import org.assertj.core.data.Percentage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

class ChFile179Tests {

    @Test
    void getVersionReturnsExpected() throws IOException {
        URI uri = TestConstants.RESOURCE_V_179_D_CH_FILE.toUri();
        RandomAccessFile file = new RandomAccessFile(uri.getPath(), "r");
        ChFile chFile = new ChFile179(file);

        Assertions.assertNotNull(chFile);

        ChFileTestUtil.makeAssertions(chFile, 0.0f, 14367.8f, "pA", 1.302_083_33E-4, 0.0, "FID1A, Front Signal", "SYSTEM",
                                      "DET401.M", "22-00465-1", "12-May-22, 11:24:28", 71_840, 2.165_234);
    }

    @Test
    void readsATcdSignalInMillivolts() throws IOException {
        URI uri = TestConstants.RESOURCE_THREE_CHANNELS_D_TCD2B_CH_FILE.toUri();
        RandomAccessFile file = new RandomAccessFile(uri.getPath(), "r");
        ChFile chFile = new ChFile179(file);

        Assertions.assertEquals("voltage", chFile.getSignalUnit().concept());
        Assertions.assertEquals("mV", chFile.getSignalUnit().asmUnit());
        // Result.xml, TCD2 B, largest peak: height + baseline = 4434.8 counts of 25 µV, so 110.87 mV.
        double apex = chFile.getValues().stream().mapToDouble(Double::doubleValue).max().orElseThrow();
        assertThat(apex).isCloseTo(110.87, Percentage.withPercentage(0.1));
    }
}
