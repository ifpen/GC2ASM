package fr.ifpen.allotropeconverters.gc.chemstation.domain;

import org.assertj.core.api.Assertions;
import org.assertj.core.data.Offset;
import org.junit.jupiter.api.Test;

class SignalUnitTests {

    @Test
    void writesPicoamperesAsAnElectricCurrentUnchanged() {
        SignalUnit unit = SignalUnit.parse("pA");

        Assertions.assertThat(unit.concept()).isEqualTo("electric current");
        Assertions.assertThat(unit.asmUnit()).isEqualTo("pA");
        Assertions.assertThat(unit.asmAreaUnit()).isEqualTo("pA.s");
        Assertions.assertThat(unit.toAsm(51043.152344)).isEqualTo(51043.152344);
    }

    @Test
    void writesScaledMicrovoltsAsAVoltageInMillivolts() {
        // A TCD signal: values count 25 µV.
        SignalUnit unit = SignalUnit.parse("25 µV");

        Assertions.assertThat(unit.concept()).isEqualTo("voltage");
        Assertions.assertThat(unit.asmUnit()).isEqualTo("mV");
        Assertions.assertThat(unit.asmAreaUnit()).isEqualTo("mV.s");
        Assertions.assertThat(unit.scale()).isEqualTo(25);
        Assertions.assertThat(unit.toAsm(4434.8)).isCloseTo(110.87, Offset.offset(1e-9));
    }

    @Test
    void readsMicrovoltsHoweverTheMicroIsWritten() {
        // The micro sign (U+00B5), the Greek mu (U+03BC), an ASCII u; non-breaking spaces, after the scale or around the unit.
        for (String reported : new String[] {"25 µV", "25 μV", "25 uV", "25\u00A0\u00B5V", "\u00A025 \u00B5V\u00A0"}) {
            SignalUnit unit = SignalUnit.parse(reported);

            Assertions.assertThat(unit.asmUnit()).describedAs(reported).isEqualTo("mV");
            Assertions.assertThat(unit.toAsm(4434.8)).describedAs(reported).isCloseTo(110.87, Offset.offset(1e-9));
        }
    }

    @Test
    void writesMillivoltsUnchanged() {
        SignalUnit unit = SignalUnit.parse("mV");

        Assertions.assertThat(unit.concept()).isEqualTo("voltage");
        Assertions.assertThat(unit.asmUnit()).isEqualTo("mV");
        Assertions.assertThat(unit.toAsm(12.5)).isEqualTo(12.5);
    }

    @Test
    void rejectsAUnitWithNoAsmUnit() {
        // An absorbance, a voltage never seen in a ChemStation file, a current in another unit.
        for (String reported : new String[] {"mAU", "V", "nA"}) {
            Assertions.assertThatThrownBy(() -> SignalUnit.parse(reported))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining(reported);
        }
    }

    @Test
    void rejectsAMissingOrUnreadableUnit() {
        Assertions.assertThatThrownBy(() -> SignalUnit.parse(null)).isInstanceOf(IllegalArgumentException.class);
        Assertions.assertThatThrownBy(() -> SignalUnit.parse("")).isInstanceOf(IllegalArgumentException.class);
        Assertions.assertThatThrownBy(() -> SignalUnit.parse("25 µV per s")).isInstanceOf(IllegalArgumentException.class);
    }
}
