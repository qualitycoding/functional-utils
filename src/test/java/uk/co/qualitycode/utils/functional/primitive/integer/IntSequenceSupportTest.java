package uk.co.qualitycode.utils.functional.primitive.integer;

import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class IntSequenceSupportTest {
    private static IntIterable twoInts() {
        final int[] next = {0};
        return IntSequenceSupport.of("op", () -> sink -> next[0] < 2 && trueAfter(sink, next));
    }

    private static boolean trueAfter(final java.util.function.IntConsumer sink, final int[] next) {
        sink.accept(next[0]++);
        return true;
    }

    private static Iterable<java.lang.String> twoStrings() {
        final int[] next = {0};
        return IntSequenceSupport.ofReferences("op", () -> sink -> next[0] < 2 && emit(sink, "s" + next[0]++));
    }

    private static boolean emit(final java.util.function.Consumer<? super java.lang.String> sink, final java.lang.String value) {
        sink.accept(value);
        return true;
    }

    @Test
    void anIntSequenceYieldsItsElementsInOrder() {
        final IntIterator iterator = twoInts().iterator();

        assertThat(iterator.next()).isEqualTo(0);
        assertThat(iterator.next()).isEqualTo(1);
        assertThat(iterator.hasNext()).isFalse();
    }

    @Test
    void hasNextDoesNotConsumeAnElement() {
        final IntIterator iterator = twoInts().iterator();

        assertThat(iterator.hasNext()).isTrue();
        assertThat(iterator.hasNext()).isTrue();
        assertThat(iterator.next()).isEqualTo(0);
    }

    @Test
    void anIntSequenceAllowsOnlyOneIterator() {
        final IntIterable sequence = twoInts();
        sequence.iterator();

        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(sequence::iterator)
                .withMessage("op: this Iterable does not allow multiple Iterators");
    }

    @Test
    void readingAnExhaustedIntSequenceThrows() {
        final IntIterator iterator = IntSequenceSupport.of("op", () -> sink -> false).iterator();

        assertThatExceptionOfType(NoSuchElementException.class)
                .isThrownBy(iterator::next)
                .withMessage("op: cannot seek beyond the end of the sequence");
    }

    @Test
    void anIntSequenceCannotRemove() {
        final IntIterator iterator = twoInts().iterator();

        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(iterator::remove)
                .withMessage("op: it is not possible to remove elements from this sequence");
    }

    @Test
    void aReferenceSequenceYieldsItsElementsInOrder() {
        final Iterator<java.lang.String> iterator = twoStrings().iterator();

        assertThat(iterator.hasNext()).isTrue();
        assertThat(iterator.next()).isEqualTo("s0");
        assertThat(iterator.next()).isEqualTo("s1");
        assertThat(iterator.hasNext()).isFalse();
    }

    @Test
    void aReferenceSequenceAllowsOnlyOneIterator() {
        final Iterable<java.lang.String> sequence = twoStrings();
        sequence.iterator();

        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(sequence::iterator)
                .withMessage("op: this Iterable does not allow multiple Iterators");
    }

    @Test
    void readingAnExhaustedReferenceSequenceThrows() {
        final Iterator<java.lang.String> iterator = IntSequenceSupport.<java.lang.String>ofReferences("op", () -> sink -> false).iterator();

        assertThatExceptionOfType(NoSuchElementException.class)
                .isThrownBy(iterator::next)
                .withMessage("op: cannot seek beyond the end of the sequence");
    }

    @Test
    void aReferenceSequenceCannotRemove() {
        final Iterator<java.lang.String> iterator = twoStrings().iterator();

        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(iterator::remove)
                .withMessage("op: it is not possible to remove elements from this sequence");
    }

    @Test
    void aQueueReturnsElementsInTheOrderTheyWereAdded() {
        final IntSequenceSupport.IntQueue queue = new IntSequenceSupport.IntQueue();
        queue.add(1);
        queue.add(2);

        assertThat(queue.isEmpty()).isFalse();
        assertThat(queue.remove()).isEqualTo(1);
        assertThat(queue.remove()).isEqualTo(2);
        assertThat(queue.isEmpty()).isTrue();
    }

    @Test
    void aQueueKeepsItsOrderWhenItGrowsAfterWrappingRound() {
        final IntSequenceSupport.IntQueue queue = new IntSequenceSupport.IntQueue();
        final int[] drained = new int[20];
        java.util.stream.IntStream.range(0, 6).forEach(queue::add);
        java.util.stream.IntStream.range(0, 5).forEach(i -> drained[i] = queue.remove());
        java.util.stream.IntStream.range(6, 20).forEach(queue::add);
        java.util.stream.IntStream.range(5, 20).forEach(i -> drained[i] = queue.remove());

        assertThat(drained).containsExactly(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19);
    }

    @Test
    void removingFromAnEmptyQueueThrows() {
        assertThatExceptionOfType(NoSuchElementException.class)
                .isThrownBy(() -> new IntSequenceSupport.IntQueue().remove())
                .withMessage("IntQueue is empty");
    }
}
