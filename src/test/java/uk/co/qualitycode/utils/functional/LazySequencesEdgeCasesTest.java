package uk.co.qualitycode.utils.functional;

import io.vavr.Tuple;
import io.vavr.Tuple2;
import uk.co.qualitycode.utils.functional.monad.Option;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/**
 * The ways a lazy sequence can be misused or run out: reading past the end, asking for a second iterator, removing,
 * and arguments that make no sense.
 */
class LazySequencesEdgeCasesTest {
    private static final Iterable<Integer> ONE_TO_THREE = Arrays.asList(1, 2, 3);

    @Test
    void skippingMoreThanTheSequenceHoldsLeavesNothingToRead() {
        final Iterator<Integer> iterator = Functional.Lazy.skip(5, ONE_TO_THREE).iterator();

        assertThat(iterator.hasNext()).isFalse();
        assertThat(iterator.hasNext()).isFalse();
        assertThatExceptionOfType(NoSuchElementException.class)
                .isThrownBy(iterator::next)
                .withMessage("Lazy.skip(int,Iterable<T>): cannot seek beyond the end of the sequence");
    }

    @Test
    void curriedSkipRejectsANegativeCount() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Functional.Lazy.skip(-1))
                .withMessage("Lazy.skip(int): howMany must not be negative");
    }

    @Test
    void skipWhileOfAnEmptySequenceHasNothingToRead() {
        final Iterator<Integer> iterator = Functional.Lazy.skipWhile((Integer i) -> i < 3, Collections.<Integer>emptyList()).iterator();

        assertThat(iterator.hasNext()).isFalse();
        assertThat(iterator.hasNext()).isFalse();
    }

    @Test
    void skipWhileThatSkipsEverythingHasNothingToRead() {
        final Iterator<Integer> iterator = Functional.Lazy.skipWhile((Integer i) -> i < 10, ONE_TO_THREE).iterator();

        assertThat(iterator.hasNext()).isFalse();
        assertThatExceptionOfType(NoSuchElementException.class)
                .isThrownBy(iterator::next)
                .withMessage("Lazy.skipWhile(Predicate<T>,Iterable<T>): cannot seek beyond the end of the sequence");
    }

    @Test
    void skipWhileCanBeReadWithoutCallingHasNext() {
        final Iterator<Integer> iterator = Functional.Lazy.skipWhile((Integer i) -> i < 2, ONE_TO_THREE).iterator();

        assertThat(iterator.next()).isEqualTo(2);
        assertThat(iterator.next()).isEqualTo(3);
        assertThat(iterator.hasNext()).isFalse();
    }

    @Test
    void takingNothingGivesAnEmptySequence() {
        assertThat(Functional.Lazy.take(0, ONE_TO_THREE)).isEmpty();
    }

    @Test
    void takingMoreThanTheSequenceHoldsStopsAtTheEnd() {
        final Iterator<Integer> iterator = Functional.Lazy.take(5, Arrays.asList(1, 2)).iterator();

        assertThat(iterator.next()).isEqualTo(1);
        assertThat(iterator.next()).isEqualTo(2);
        assertThat(iterator.hasNext()).isFalse();
    }

    @Test
    void readingBeyondTheCountTakenThrows() {
        final Iterator<Integer> iterator = Functional.Lazy.take(1, ONE_TO_THREE).iterator();
        iterator.next();

        assertThatExceptionOfType(NoSuchElementException.class)
                .isThrownBy(iterator::next)
                .withMessage("Lazy.take(int,Iterable<T>): cannot seek beyond the end of the sequence");
    }

    @Test
    void takeWhileStaysFinishedOnceThePredicateFails() {
        final Iterator<Integer> iterator = Functional.Lazy.takeWhile((Integer i) -> i < 2, ONE_TO_THREE).iterator();

        assertThat(iterator.next()).isEqualTo(1);
        assertThat(iterator.hasNext()).isFalse();
        assertThat(iterator.hasNext()).isFalse();
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(iterator::next);
    }

    @Test
    void takeWhileOfAnEmptySequenceHasNothingToRead() {
        final Iterator<Integer> iterator = Functional.Lazy.takeWhile((Integer i) -> i < 2, Collections.<Integer>emptyList()).iterator();

        assertThat(iterator.hasNext()).isFalse();
    }

    @Test
    void takeWhileReportsTheOperationWhenReadPastTheLastMatch() {
        final Iterator<Integer> iterator = Functional.Lazy.takeWhile((Integer i) -> i < 2, ONE_TO_THREE).iterator();
        iterator.next();
        iterator.hasNext();

        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(iterator::next);
    }

    @Test
    void takeWhileRefusesRemoveAndASecondIterator() {
        final Iterable<Integer> sequence = Functional.Lazy.takeWhile((Integer i) -> i < 2, ONE_TO_THREE);
        final Iterator<Integer> iterator = sequence.iterator();

        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(iterator::remove)
                .withMessage("Lazy.takeWhile(Predicate<T>,Iterable<T>): it is not possible to remove elements from this sequence");
        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(sequence::iterator)
                .withMessage("Lazy.takeWhile(Predicate<T>,Iterable<T>): this Iterable does not allow multiple Iterators");
    }

    @Test
    void unfoldingUntilAFinishedStateRefusesToReadPastIt() {
        final Function<Integer, Tuple2<Integer, Integer>> countUp = n -> Tuple.of(n, n + 1);
        final Iterator<Integer> iterator = Functional.Lazy.unfold(countUp, (Integer n) -> n > 2, 1).iterator();

        assertThat(iterator.next()).isEqualTo(1);
        assertThat(iterator.next()).isEqualTo(2);
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(iterator::next);
    }

    @Test
    void unfoldingWithAnOptionalStepRefusesToReadPastNone() {
        final Function<Integer, Option<Tuple2<Integer, Integer>>> countToTwo = n -> n > 2 ? Option.none() : Option.of(Tuple.of(n, n + 1));
        final Iterable<Integer> sequence = Functional.Lazy.unfold(countToTwo, 1);
        final Iterator<Integer> iterator = sequence.iterator();

        assertThat(iterator.next()).isEqualTo(1);
        assertThat(iterator.next()).isEqualTo(2);
        assertThat(iterator.hasNext()).isFalse();
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(iterator::next);
    }

    @Test
    void unfoldingWithAnOptionalStepRefusesRemoveAndASecondIterator() {
        final Function<Integer, Option<Tuple2<Integer, Integer>>> endless = n -> Option.of(Tuple.of(n, n + 1));
        final Iterable<Integer> sequence = Functional.Lazy.unfold(endless, 1);
        final Iterator<Integer> iterator = sequence.iterator();

        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(iterator::remove)
                .withMessage("Lazy.unfold(Func,B): it is not possible to remove elements from this sequence");
        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(sequence::iterator)
                .withMessage("Lazy.unfold(Func,B): This Iterable does not allow multiple Iterators");
    }

    @Test
    void partitioningRequiresPositiveCounts() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Functional.Lazy.partition(i -> i, 0, 1))
                .withMessage("Lazy.partition(Function<Integer,T>,int,int): howManyElements must be positive");
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Functional.Lazy.partition(i -> i, 1, 0))
                .withMessage("Lazy.partition(Function<Integer,T>,int,int): howManyPartitions must be positive");
    }

    @Test
    void zipRefusesToReadPastTheEnd() {
        final Iterator<Tuple2<Integer, java.lang.String>> iterator = Functional.Lazy.zip(Arrays.asList(1), Arrays.asList("a")).iterator();
        iterator.next();

        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(iterator::next);
    }

    @Test
    void zipRefusesRemoveAndASecondIterator() {
        final Iterable<Tuple2<Integer, java.lang.String>> sequence = Functional.Lazy.zip(Arrays.asList(1), Arrays.asList("a"));
        final Iterator<Tuple2<Integer, java.lang.String>> iterator = sequence.iterator();

        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(iterator::remove)
                .withMessage("Lazy.zip(Iterable<A>,Iterable<B>): it is not possible to remove elements from this sequence");
        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(sequence::iterator)
                .withMessage("Lazy.zip(Iterable<A>,Iterable<B>): this Iterable does not allow multiple Iterators");
    }

    @Test
    void theLazyAliasCanBeExtendedWithinThePackage() {
        assertThat(new LazySequences() {
        }).isInstanceOf(LazySequences.class);
    }
}
