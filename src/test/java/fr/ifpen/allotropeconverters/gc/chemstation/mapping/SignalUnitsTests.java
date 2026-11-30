package fr.ifpen.allotropeconverters.gc.chemstation.mapping;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class SignalUnitsTests {

    @Test
    void readsAnUnscaledUnit() {
        SignalUnits units = SignalUnits.of("min", "pA");

        Assertions.assertThat(units.heightScale()).isEqualTo(1);
        Assertions.assertThat(units.heightUnit()).isEqualTo("pA");
        Assertions.assertThat(units.areaUnit()).isEqualTo("pA.s");
    }

    @Test
    void splitsTheScaleOffAScaledUnit() {
        SignalUnits units = SignalUnits.of("min", "25 µV");

        Assertions.assertThat(units.heightScale()).isEqualTo(25);
        Assertions.assertThat(units.heightUnit()).isEqualTo("µV");
        Assertions.assertThat(units.areaUnit()).isEqualTo("µV.s");
    }

    @Test
    void rejectsTimesNotInMinutes() {
        Assertions.assertThatThrownBy(() -> SignalUnits.of("s", "pA"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("time unit");
    }

    @Test
    void rejectsAMissingOrUnreadableSignalUnit() {
        Assertions.assertThatThrownBy(() -> SignalUnits.of("min", null)).isInstanceOf(IllegalArgumentException.class);
        Assertions.assertThatThrownBy(() -> SignalUnits.of("min", "25 µV per s")).isInstanceOf(IllegalArgumentException.class);
    }
}
