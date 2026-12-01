package fr.ifpen.allotropeconverters.gc.chemstation.mapping;

import fr.ifpen.allotropeconverters.gc.chemstation.domain.SignalUnit;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class PeakMapperTests {

    private static final SignalUnit TCD_CHROMATOGRAM_UNIT = SignalUnit.parse("25 µV");

    @Test
    void readsTheSignalUnitOfPeaksTimedInMinutes() {
        Assertions.assertThat(PeakMapper.signalUnitOf("min", "25 µV", TCD_CHROMATOGRAM_UNIT)).isEqualTo(TCD_CHROMATOGRAM_UNIT);
    }

    @Test
    void acceptsTheSameUnitWrittenAnotherWay() {
        Assertions.assertThat(PeakMapper.signalUnitOf("min", "25 μV", TCD_CHROMATOGRAM_UNIT)).isEqualTo(TCD_CHROMATOGRAM_UNIT);
    }

    @Test
    void rejectsPeaksInAnotherUnitThanTheirChromatogram() {
        // Heights in µV against a chromatogram in counts of 25 µV would be written 25 times too small.
        Assertions.assertThatThrownBy(() -> PeakMapper.signalUnitOf("min", "µV", TCD_CHROMATOGRAM_UNIT))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("µV")
                .hasMessageContaining("chromatogram");
    }

    @Test
    void rejectsPeaksNotTimedInMinutes() {
        Assertions.assertThatThrownBy(() -> PeakMapper.signalUnitOf("s", "pA", SignalUnit.parse("pA")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("time unit");
    }

    @Test
    void rejectsPeaksWithAnUnreadableSignalUnit() {
        Assertions.assertThatThrownBy(() -> PeakMapper.signalUnitOf("min", null, TCD_CHROMATOGRAM_UNIT))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
