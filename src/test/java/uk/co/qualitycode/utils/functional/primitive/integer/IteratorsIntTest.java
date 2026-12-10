package uk.co.qualitycode.utils.functional.primitive.integer;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class IteratorsIntTest {
    private static List<Integer> drain(final Iterable<Integer> iterable) {
        final java.util.ArrayList<Integer> drained = new java.util.ArrayList<>();
        iterable.iterator().forEachRemaining(drained::add);
        return drained;
    }

    @Test
    void reverseWalksAnIntListBackwards() {
        final IntIterator iterator = Iterators.reverse(new IntList(new int[]{1, 2, 3})).iterator();

        assertThat(iterator.next()).isEqualTo(3);
        assertThat(iterator.next()).isEqualTo(2);
        assertThat(iterator.next()).isEqualTo(1);
        assertThat(iterator.hasNext()).isFalse();
    }

    @Test
    void reverseRejectsAnEmptyList() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Iterators.reverse(new IntList()))
                .withMessage("Collection is empty");
    }

    @Test
    void reverseRejectsNull() {
        assertThatNullPointerException().isThrownBy(() -> Iterators.reverse(null)).withMessage("list");
    }

    @Test
    void reverseIteratorsCannotRemove() {
        final IntIterator iterator = Iterators.reverse(new IntList(new int[]{1})).iterator();

        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(iterator::remove);
    }

    @Test
    void everyNthTakesTheFirstElementAndThenEveryNthAfterIt() {
        final Iterable<Integer> source = Arrays.asList(1, 2, 3, 4, 5, 6, 7);

        assertThat(drain(Iterators.everyNth(3, source))).isEqualTo(Arrays.asList(1, 4, 7));
        assertThat(drain(Iterators.everyNth(2, source))).isEqualTo(Arrays.asList(1, 3, 5, 7));
        assertThat(drain(Iterators.everyNth(1, source))).isEqualTo(source);
    }

    @Test
    void everyNthStopsWhenTheSourceRunsOutMidStep() {
        assertThat(drain(Iterators.everyNth(3, Arrays.asList(1, 2, 3, 4, 5)))).isEqualTo(Arrays.asList(1, 4));
    }

    @Test
    void everyNthOfNothingIsNothing() {
        assertThat(drain(Iterators.everyNth(2, Arrays.<Integer>asList()))).isEmpty();
    }

    @Test
    void everyNthCanBeReadWithoutCallingHasNext() {
        final Iterator<Integer> iterator = Iterators.everyNth(2, Arrays.asList(1, 2, 3, 4, 5)).iterator();

        assertThat(iterator.next()).isEqualTo(1);
        assertThat(iterator.next()).isEqualTo(3);
        assertThat(iterator.next()).isEqualTo(5);
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(iterator::next);
    }

    @Test
    void everyNthRejectsAStepBelowOne() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Iterators.everyNth(0, Arrays.asList(1)))
                .withMessage("Invalid step value, must be greater than zero.");
    }

    @Test
    void everyNthRejectsNull() {
        assertThatNullPointerException().isThrownBy(() -> Iterators.everyNth(2, null)).withMessage("enumerable");
    }

    @Test
    void everyNthIteratorsCannotRemove() {
        final Iterator<Integer> iterator = Iterators.everyNth(2, Arrays.asList(1, 2)).iterator();

        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(iterator::remove);
    }
}
