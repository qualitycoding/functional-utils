package uk.co.qualitycode.utils.functional.primitive.integer;

import io.vavr.Tuple3;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class LazyIntCurriedAndEdgesTest {
    private static IntIterable ints(final int... values) {
        return new IntList(values);
    }

    private static int[] read(final IntIterable sequence) {
        final IntIterator source = sequence.iterator();
        final java.util.stream.IntStream.Builder drained = java.util.stream.IntStream.builder();
        new java.util.PrimitiveIterator.OfInt() {
            @Override
            public boolean hasNext() {
                return source.hasNext();
            }

            @Override
            public int nextInt() {
                return source.next();
            }
        }.forEachRemaining((java.util.function.IntConsumer) drained::add);
        return drained.build().toArray();
    }

    @Test
    void curriedAppendAddsTheValueAtTheEnd() {
        final Function<IntIterable, IntIterable> appendNine = LazySequences.append(9);

        assertThat(read(appendNine.apply(ints(1, 2)))).containsExactly(1, 2, 9);
    }

    @Test
    void curriedMapTransformsEachElement() {
        final Function<IntIterable, IntIterable> doubled = LazySequences.map((Func_int_int) i -> i * 2);

        assertThat(read(doubled.apply(ints(1, 2, 3)))).containsExactly(2, 4, 6);
    }

    @Test
    void curriedMapiTransformsEachElementWithItsIndex() {
        final Function<IntIterable, IntIterable> indexed = LazySequences.mapi((Func2_int_int_int) (index, value) -> index * 10 + value);

        assertThat(read(indexed.apply(ints(5, 6, 7)))).containsExactly(5, 16, 27);
    }

    @Test
    void curriedChooseKeepsWhatTheChooserAccepts() {
        final Function<IntIterable, IntIterable> evensHalved =
                LazySequences.choose((Func_int_Option_int) i -> i % 2 == 0 ? Option_int.of(i / 2) : Option_int.none());

        assertThat(read(evensHalved.apply(ints(1, 2, 3, 4)))).containsExactly(1, 2);
    }

    @Test
    void curriedFlatMapConcatenatesWhatTheFunctionProduces() {
        final Function<IntIterable, IntIterable> twice = LazySequences.flatMap((Func_int_T<IntIterable>) i -> ints(i, i));

        assertThat(read(twice.apply(ints(1, 2)))).containsExactly(1, 1, 2, 2);
    }

    @Test
    void curriedSkipDropsTheFirstElements() {
        final Function<IntIterable, IntIterable> skipTwo = LazySequences.skip(2);

        assertThat(read(skipTwo.apply(ints(1, 2, 3, 4)))).containsExactly(3, 4);
    }

    @Test
    void curriedSkipWhileDropsTheLeadingMatches() {
        final Function<IntIterable, IntIterable> skipSmall = LazySequences.skipWhile(i -> i < 3);

        assertThat(read(skipSmall.apply(ints(1, 2, 3, 1)))).containsExactly(3, 1);
    }

    @Test
    void curriedTakeWhileKeepsTheLeadingMatches() {
        final Function<IntIterable, IntIterable> takeSmall = LazySequences.takeWhile(i -> i < 3);

        assertThat(read(takeSmall.apply(ints(1, 2, 3, 1)))).containsExactly(1, 2);
    }

    @Test
    void takeWhileOfASequenceThatNeverFailsTheTestEndsWithTheSequence() {
        assertThat(read(LazySequences.takeWhile(i -> i < 10, ints(1, 2, 3)))).containsExactly(1, 2, 3);
    }

    @Test
    void zip3RejectsAThirdSequenceOfADifferentLength() {
        final Iterator<Tuple3<Integer, Integer, Integer>> iterator =
                LazySequences.zip3(ints(1, 2), ints(3, 4), ints(5)).iterator();

        assertThat(iterator.next()).isEqualTo(new Tuple3<>(1, 3, 5));
        assertThatIllegalArgumentException()
                .isThrownBy(iterator::hasNext)
                .withMessage("Lazy.zip3(IntIterable,IntIterable,IntIterable): cannot zip three sequences of different lengths");
    }

    @Test
    void zip3RejectsASecondSequenceOfADifferentLength() {
        final Iterator<Tuple3<Integer, Integer, Integer>> iterator =
                LazySequences.zip3(ints(1), ints(), ints(5)).iterator();

        assertThatIllegalArgumentException().isThrownBy(iterator::hasNext);
    }
}
