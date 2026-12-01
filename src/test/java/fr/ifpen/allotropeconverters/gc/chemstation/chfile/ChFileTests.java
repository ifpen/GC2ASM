package fr.ifpen.allotropeconverters.gc.chemstation.chfile;

import fr.ifpen.allotropeconverters.gc.TestConstants;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;

class ChFileTests {

    // Header positions shared by the 179 and 181 layouts.
    private static final int UNITS_POSITION = 4172;
    private static final int Y_OFFSET_POSITION = 4724;

    @TempDir
    Path tempDir;

    @Test
    void rejectsASignalWithAnOffset() throws IOException {
        Path chFile = copyOfV179FidFile();
        try (RandomAccessFile file = new RandomAccessFile(chFile.toFile(), "rw")) {
            file.seek(Y_OFFSET_POSITION);
            file.writeDouble(0.5);
        }

        Assertions.assertThatThrownBy(() -> new ChFileFactory().getChFile(chFile))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("offset");
    }

    @Test
    @Timeout(value = 10, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void rejectsASignalWithoutAUnit() throws IOException {
        Path chFile = copyOfV179FidFile();
        try (RandomAccessFile file = new RandomAccessFile(chFile.toFile(), "rw")) {
            // Every slot the unit is looked for in holds an empty string.
            for (int slot = 0; slot < 10; slot++) {
                file.seek(UNITS_POSITION + slot * 16L);
                file.writeByte(0);
            }
        }

        Assertions.assertThatThrownBy(() -> new ChFileFactory().getChFile(chFile))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("signal unit");
    }

    private Path copyOfV179FidFile() throws IOException {
        return Files.copy(TestConstants.RESOURCE_V_179_D_CH_FILE, tempDir.resolve("FID1A.ch"));
    }
}
