package uk.co.qualitycode.utils.functional.countedstream;

import io.vavr.Tuple;
import io.vavr.collection.List;
import org.junit.jupiter.api.Test;
import uk.co.qualitycode.utils.functional.comparing.Comparator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static uk.co.qualitycode.utils.functional.comparing.integer.GreaterThan.greaterThan;
import static uk.co.qualitycode.utils.functional.comparing.integer.HasSize.hasSize;
import static uk.co.qualitycode.utils.functional.countedstream.SeqCounter.toCountedSeq;

class SeqCounterTest {
    private final Comparator<Integer> never = size -> false;
    private final Comparator<Integer> always = size -> true;

    private static Stream<Integer> oneTwoThree() {
        return Stream.of(1, 2, 3);
    }

    @Test
    void dollarRejectsANullStream() {
        assertThatNullPointerException().isThrownBy(() -> SeqCounter.$(null)).withMessage("stream must not be null");
    }

    @Test
    void ofRejectsANullStream() {
        assertThatNullPointerException().isThrownBy(() -> SeqCounter.of(null)).withMessage("stream must not be null");
    }

    @Test
    void countKeepsTheElementsInOrder() {
        assertThat(SeqCounter.$(oneTwoThree()).count().toList()).isEqualTo(List.of(1, 2, 3));
    }

    @Test
    void countOfAnEmptyStreamIsEmpty() {
        assertThat(SeqCounter.of(Stream.<Integer>empty()).count().toList()).isEqualTo(List.empty());
    }

    @Test
    void toStreamReplaysTheElements() {
        assertThat(SeqCounter.of(oneTwoThree()).count().toStream().collect(Collectors.toList())).containsExactly(1, 2, 3);
    }

    @Test
    void theCountedElementsCanBeReadRepeatedly() {
        final Counted<Integer> counted = SeqCounter.of(oneTwoThree()).count();

        assertThat(counted.toList()).isEqualTo(counted.toList());
        assertThat(counted.toStream().count()).isEqualTo(3L);
        assertThat(counted.toStream().count()).isEqualTo(3L);
    }

    @Test
    void applyToCounterSeesTheSize() {
        final AtomicInteger seen = new AtomicInteger(-1);

        SeqCounter.of(oneTwoThree()).count().applyToCounter(seen::set);

        assertThat(seen.get()).isEqualTo(3);
    }

    @Test
    void applyToCounterReturnsTheSameCounted() {
        final Counted<Integer> counted = SeqCounter.of(oneTwoThree()).count();

        assertThat(counted.applyToCounter(size -> { })).isSameAs(counted);
    }

    @Test
    void applyToCounterRejectsANullConsumer() {
        final Counted<Integer> counted = SeqCounter.of(oneTwoThree()).count();

        assertThatNullPointerException().isThrownBy(() -> counted.applyToCounter(null)).withMessage("consumer must not be null");
    }

    @Test
    void sizeSatisfiesRejectsANullComparator() {
        final Counted<Integer> counted = SeqCounter.of(oneTwoThree()).count();

        assertThatNullPointerException().isThrownBy(() -> counted.sizeSatisfies(null, Function.identity())).withMessage("comparator must not be null");
    }

    @Test
    void sizeSatisfiesRejectsANullThenClause() {
        final Counted<Integer> counted = SeqCounter.of(oneTwoThree()).count();

        assertThatNullPointerException().isThrownBy(() -> counted.sizeSatisfies(always, null)).withMessage("thenClause must not be null");
    }

    @Test
    void orElseRejectsANullElseClause() {
        final BranchedCounter<Integer, Integer> branched = SeqCounter.of(oneTwoThree()).count().sizeSatisfies(always, Function.identity());

        assertThatNullPointerException().isThrownBy(() -> branched.orElse(null)).withMessage("elseClause must not be null");
    }

    @Test
    void theThenClauseIsAppliedToEveryElementWhenTheSizeSatisfiesTheComparator() {
        final CounterResults<Integer, java.lang.String> results = SeqCounter.of(oneTwoThree()).count()
                .sizeSatisfies(hasSize(3), i -> "then" + i)
                .orElse(i -> "else" + i);

        assertThat(results.getResults()).isEqualTo(List.of("then1", "then2", "then3"));
    }

    @Test
    void theElseClauseIsAppliedToEveryElementWhenTheSizeDoesNotSatisfyTheComparator() {
        final CounterResults<Integer, java.lang.String> results = SeqCounter.of(oneTwoThree()).count()
                .sizeSatisfies(greaterThan(3), i -> "then" + i)
                .orElse(i -> "else" + i);

        assertThat(results.getResults()).isEqualTo(List.of("else1", "else2", "else3"));
    }

    @Test
    void theResultsKeepTheOriginalCollection() {
        final CounterResults<Integer, java.lang.String> results = SeqCounter.of(oneTwoThree()).count()
                .sizeSatisfies(never, i -> "then")
                .orElse(i -> "else");

        assertThat(results.getCollection()).isEqualTo(List.of(1, 2, 3));
    }

    @Test
    void getPairsTheCollectionWithTheResults() {
        final CounterResults<Integer, java.lang.String> results = SeqCounter.of(oneTwoThree()).count()
                .sizeSatisfies(always, i -> "then" + i)
                .orElse(i -> "else");

        assertThat(results.get()).isEqualTo(Tuple.of(List.of(1, 2, 3), List.of("then1", "then2", "then3")));
    }

    @Test
    void anEmptyStreamHasNothingToMap() {
        final CounterResults<Integer, java.lang.String> results = SeqCounter.of(Stream.<Integer>empty()).count()
                .sizeSatisfies(hasSize(0), i -> "then")
                .orElse(i -> "else");

        assertThat(results.get()).isEqualTo(Tuple.of(List.<Integer>empty(), List.<java.lang.String>empty()));
    }

    @Test
    void theCounterIsOnlyConsultedWithTheSize() {
        final java.util.List<Integer> sizesSeen = new ArrayList<>();
        final Comparator<Integer> recording = size -> sizesSeen.add(size);

        SeqCounter.of(oneTwoThree()).count().sizeSatisfies(recording, i -> i).orElse(i -> i);

        assertThat(sizesSeen).containsExactly(3);
    }

    @Test
    void theCollectorCountsAStream() {
        final Counted<Integer> counted = oneTwoThree().collect(toCountedSeq());

        assertThat(counted.toList()).isEqualTo(List.of(1, 2, 3));
    }

    @Test
    void theCollectorHasNoCharacteristics() {
        final Collector<Integer, java.util.List<Integer>, Counted<Integer>> collector = toCountedSeq();

        assertThat(collector.characteristics()).isEmpty();
    }

    @Test
    void theCollectorCombinesPartialResultsInOrder() {
        final Collector<Integer, java.util.List<Integer>, Counted<Integer>> collector = toCountedSeq();
        final java.util.List<Integer> left = new ArrayList<>(Arrays.asList(1, 2));
        final java.util.List<Integer> right = new ArrayList<>(Arrays.asList(3));

        assertThat(collector.finisher().apply(collector.combiner().apply(left, right)).toList()).isEqualTo(List.of(1, 2, 3));
    }

    @Test
    void theCollectorAccumulatesIntoAFreshContainerEachTime() {
        final Collector<Integer, java.util.List<Integer>, Counted<Integer>> collector = toCountedSeq();
        final java.util.List<Integer> first = collector.supplier().get();
        first.add(1);

        assertThat(collector.supplier().get()).isEmpty();
    }

    @Test
    void aParallelStreamCollectsEveryElementInOrder() {
        final Counted<Integer> counted = Stream.iterate(0, i -> i + 1).limit(1000).parallel().collect(toCountedSeq());

        assertThat(counted.toList().toJavaList()).isEqualTo(Stream.iterate(0, i -> i + 1).limit(1000).collect(Collectors.toList()));
    }

    @Test
    void theCountedElementsAreImmutable() {
        final Counted<Integer> counted = SeqCounter.of(oneTwoThree()).count();

        assertThat(counted.toList().append(4)).isEqualTo(List.of(1, 2, 3, 4));
        assertThat(counted.toList()).isEqualTo(List.of(1, 2, 3));
    }
}
