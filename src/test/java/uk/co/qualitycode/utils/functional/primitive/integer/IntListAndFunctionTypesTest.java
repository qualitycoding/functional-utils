package uk.co.qualitycode.utils.functional.primitive.integer;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class IntListAndFunctionTypesTest {
    @Test
    void aSizedListStartsAsZeros() {
        assertThat(new IntList(3).toArray()).containsExactly(0, 0, 0);
    }

    @Test
    void aListIsEmptyOnlyWhenItHasNoElements() {
        assertThat(new IntList().isEmpty()).isTrue();
        assertThat(new IntList(new int[]{1}).isEmpty()).isFalse();
    }

    @Test
    void listIteratorsCannotRemove() {
        final IntIterator iterator = new IntList(new int[]{1}).iterator();

        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(iterator::remove);
    }

    @Test
    void anIntSupplierFunctionReturnsItsApplyResult() {
        final Func0_int five = () -> 5;

        assertThat(five.getAsInt()).isEqualTo(5);
    }

    @Test
    void anIntOperatorFunctionAppliesItsFunction() {
        final Func_int_int triple = i -> 3 * i;

        assertThat(triple.applyAsInt(4)).isEqualTo(12);
    }
}
