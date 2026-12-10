package uk.co.qualitycode.utils.functional.primitive.integer;

import org.junit.jupiter.api.Test;
import uk.co.qualitycode.utils.functional.monad.OptionNoValueAccessException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class OptionIntTest {
    private final Option_int some = Option_int.of(7);
    private final Option_int none = Option_int.none();

    @Test
    void getReadsTheValueOfASome() {
        assertThat(some.get()).isEqualTo(7);
        assertThat(some.isSome()).isTrue();
        assertThat(some.isNone()).isFalse();
    }

    @Test
    void getOnANoneThrows() {
        assertThatExceptionOfType(OptionNoValueAccessException.class).isThrownBy(none::get);
    }

    @Test
    void aNoneIsNone() {
        assertThat(none.isNone()).isTrue();
        assertThat(none.isSome()).isFalse();
    }

    @Test
    void equalOptionsHaveEqualHashCodes() {
        assertThat(Option_int.of(7)).isEqualTo(some).hasSameHashCodeAs(some);
        assertThat(Option_int.none()).isEqualTo(none).hasSameHashCodeAs(none);
    }

    @Test
    void differentOptionsAreNotEqual() {
        assertThat(some).isNotEqualTo(Option_int.of(8)).isNotEqualTo(none).isNotEqualTo(7);
        assertThat(none).isNotEqualTo(some);
    }

    @Test
    void toStringShowsTheValueOrNone() {
        assertThat(some).hasToString("Option( 7 )");
        assertThat(none).hasToString("None");
    }

    @Test
    void bindAppliesTheFunctionToASomeAndSkipsANone() {
        final Func_int_T<Option_int> doubled = i -> Option_int.of(i * 2);

        assertThat(some.bind(doubled)).isEqualTo(Option_int.of(14));
        assertThat(none.bind(doubled)).isEqualTo(none);
    }

    @Test
    void liftCombinesTwoSomesAndOtherwiseGivesNone() {
        final Func2_int_int_int sum = (a, b) -> a + b;

        assertThat(Option_int.lift(sum, some, Option_int.of(1))).isEqualTo(Option_int.of(8));
        assertThat(Option_int.lift(sum, some, none)).isEqualTo(none);
        assertThat(Option_int.lift(sum, none, some)).isEqualTo(none);
    }
}
