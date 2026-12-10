package uk.co.qualitycode.utils.functional;

import io.vavr.Tuple;
import io.vavr.Tuple2;
import org.junit.jupiter.api.Test;
import uk.co.qualitycode.utils.functional.monad.Option;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/**
 * The curried forms of the generic functions, and the routes through them that depend on the kind of input.
 */
class FunctionalCurriedAndEdgeCasesTest {
    private final Iterable<Integer> unsized = () -> Arrays.asList(1, 2, 3, 4).iterator();

    @Test
    void curriedJoinTreatsNullInputAsEmptyAndNullDelimiterAsNone() {
        final Function<Iterable<Integer>, java.lang.String> comma = Functional.join(",");
        final Function<Iterable<Integer>, java.lang.String> noDelimiter = Functional.join(null);

        assertThat(comma.apply(null)).isEmpty();
        assertThat(comma.apply(Arrays.asList(1, 2))).isEqualTo("1,2");
        assertThat(noDelimiter.apply(Arrays.asList(1, 2))).isEqualTo("12");
    }

    @Test
    void curriedFindLastWorksOnListsAndOnOtherIterables() {
        final Function<Iterable<Integer>, Option<Integer>> lastEven = Functional.findLast((Integer i) -> i % 2 == 0);

        assertThat(lastEven.apply(Arrays.asList(1, 2, 3, 4, 5))).isEqualTo(Option.of(4));
        assertThat(lastEven.apply(new LinkedHashSet<>(Arrays.asList(2, 3, 4, 5)))).isEqualTo(Option.of(4));
        assertThat(lastEven.apply(Arrays.asList(1, 3))).isEqualTo(Option.none());
    }

    @Test
    void curriedFilterWorksOnCollectionsAndOnOtherIterables() {
        final Function<Iterable<Integer>, List<Integer>> evens = Functional.filter((Integer i) -> i % 2 == 0);

        assertThat(evens.apply(Arrays.asList(1, 2, 3, 4))).isEqualTo(Arrays.asList(2, 4));
        assertThat(evens.apply(unsized)).isEqualTo(Arrays.asList(2, 4));
    }

    @Test
    void curriedForAllChecksEveryElement() {
        final Predicate<Iterable<Integer>> allPositive = Functional.forAll((Integer i) -> i > 0);

        assertThat(allPositive.test(Arrays.asList(1, 2))).isTrue();
        assertThat(allPositive.test(Arrays.asList(1, -2))).isFalse();
    }

    @Test
    void curriedForAllRejectsANullPredicate() {
        assertThatNullPointerException().isThrownBy(() -> Functional.forAll((Predicate<Integer>) null));
    }

    @Test
    void forAll2ReportsSequencesOfDifferentLengths() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Functional.forAll2((Integer a, Integer b) -> true, Arrays.asList(1, 2), Arrays.asList(1)))
                .withMessage("forAll2(BiPredicate<A,B>,Iterable<A>,Iterable<B>): Cannot compare two sequences with different numbers of elements");
    }

    @Test
    void forAll2PassesOnAnyOtherIllegalArgumentExceptionFromThePredicate() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Functional.forAll2((Integer a, Integer b) -> {
                    throw new IllegalArgumentException("from the predicate");
                }, Arrays.asList(1), Arrays.asList(1)))
                .withMessage("from the predicate");
    }

    @Test
    void curriedToDictionaryBuildsAMapFromTheInput() {
        final Function<Iterable<java.lang.String>, Map<Integer, java.lang.String>> byLength =
                Functional.toDictionary((java.lang.String s) -> s.length(), (java.lang.String s) -> s.toUpperCase());

        assertThat(byLength.apply(Arrays.asList("a", "bb"))).isEqualTo(
                Stream.of(Tuple.of(1, "A"), Tuple.of(2, "BB")).collect(Collectors.toMap(Tuple2::_1, Tuple2::_2)));
    }

    @Test
    void curriedToDictionaryRejectsANullValueFunction() {
        assertThatNullPointerException().isThrownBy(() -> Functional.toDictionary((java.lang.String s) -> s, (Function<java.lang.String, java.lang.String>) null));
    }

    @Test
    void repeatProducesTheValueTheRequestedNumberOfTimes() {
        assertThat(Functional.repeat(3).apply(7)).isEqualTo(Arrays.asList(7, 7, 7));
    }

    @Test
    void rangesPrintTheirBoundsAndCompareByThem() {
        final List<Functional.Range<Integer>> ranges = Functional.partition(10, 3);

        assertThat(ranges.get(0)).hasToString("Range{lowerBound=1, upperExBound=5}");
        assertThat(ranges.get(0)).isEqualTo(Functional.partition(10, 3).get(0)).hasSameHashCodeAs(Functional.partition(10, 3).get(0));
        assertThat(ranges.get(0)).isNotEqualTo(ranges.get(1)).isNotEqualTo("Range");
    }

    @Test
    void takeNAndYieldOfAnEmptyInputGivesNothingAndTheInput() {
        final List<Integer> empty = Collections.emptyList();

        final Tuple2<List<Integer>, Iterable<Integer>> result = Functional.takeNAndYield(2, empty);

        assertThat(result._1).isEmpty();
        assertThat(result._2).isSameAs(empty);
    }

    @Test
    void forEachAppliesTheConsumerInOrder() {
        final List<Integer> seen = new java.util.ArrayList<>();

        Functional.forEach(Stream.of(1, 2, 3), (Integer i) -> seen.add(i));

        assertThat(seen).isEqualTo(Arrays.asList(1, 2, 3));
    }

    @Test
    void forEachWrapsAFailureOfTheConsumerInAnEarlyExit() {
        final AtomicInteger calls = new AtomicInteger();

        assertThatExceptionOfType(EarlyExitException.class)
                .isThrownBy(() -> Functional.forEach(Stream.of(1, 2, 3), (Integer i) -> {
                    calls.incrementAndGet();
                    throw new java.io.IOException("disk");
                }))
                .withMessage("There was an error that caused the consumer to fail.")
                .withCauseInstanceOf(java.io.IOException.class);
        assertThat(calls.get()).isEqualTo(1);
    }

    @Test
    void forEachRejectsNullArguments() {
        assertThatNullPointerException()
                .isThrownBy(() -> Functional.forEach(Stream.of(1), null))
                .withMessage("consumer must not be null");
        assertThatNullPointerException()
                .isThrownBy(() -> Functional.forEach((Stream<Integer>) null, (Integer i) -> {
                }))
                .withMessage("input must not be null");
    }

    @Test
    void zippingSizedStreamsKeepsTheShorterSize() {
        final Stream<java.lang.String> zipped = Functional.zip(Stream.of(1, 2, 3), Stream.of("a", "b"), (n, s) -> s + n);

        assertThat(zipped.collect(Collectors.toList())).isEqualTo(Arrays.asList("a1", "b2"));
    }

    @Test
    void zippingUnsizedStreamsStopsAtTheShorterOne() {
        final Stream<java.lang.String> zipped = Functional.zip(Stream.iterate(1, i -> i + 1), Stream.of("a", "b"), (n, s) -> s + n);

        assertThat(zipped.collect(Collectors.toList())).isEqualTo(Arrays.asList("a1", "b2"));
    }

    @Test
    void zippingIsParallelWhenEitherStreamIs() {
        assertThat(Functional.zip(Stream.of(1).parallel(), Stream.of("a"), (n, s) -> s + n).isParallel()).isTrue();
        assertThat(Functional.zip(Stream.of(1), Stream.of("a").parallel(), (n, s) -> s + n).isParallel()).isTrue();
        assertThat(Functional.zip(Stream.of(1), Stream.of("a"), (n, s) -> s + n).isParallel()).isFalse();
    }

    @Test
    void zippingStreamsRejectsNullArguments() {
        assertThatNullPointerException()
                .isThrownBy(() -> Functional.zip(Stream.of(1), Stream.of(2), null))
                .withMessage("zipper must not be null");
        assertThatNullPointerException()
                .isThrownBy(() -> Functional.zip(null, Stream.of(2), (a, b) -> a))
                .withMessage("a must not be null");
        assertThatNullPointerException()
                .isThrownBy(() -> Functional.zip(Stream.of(1), null, (a, b) -> a))
                .withMessage("b must not be null");
    }
}
