package uk.co.qualitycode.utils.functional.primitive.integer;

import io.vavr.Tuple;
import io.vavr.Tuple2;
import io.vavr.Tuple3;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/**
 * Inputs that are not an {@link IntList} or a {@link java.util.Collection} take a different route through the
 * primitive functions, because their size is not known in advance, and so do empty or mismatched inputs.
 */
class FunctionalIntEdgeCasesTest {
    private final IntIterable unsizedInts = () -> new IntList(new int[]{1, 2, 3, 4}).iterator();
    private final Iterable<Integer> unsizedBoxed = () -> Arrays.asList(1, 2, 3).iterator();
    private final Iterable<Integer> unsizedOne = () -> Collections.singletonList(1).iterator();
    private final IntList ints = new IntList(new int[]{1, 2, 3, 4});

    @Test
    void joiningNoIntsGivesTheEmptyString() {
        assertThat(Functional.join(",", (IntList) null)).isEmpty();
    }

    @Test
    void isEvenDistinguishesBothParities() {
        assertThat(Functional.isEven(4)).isTrue();
        assertThat(Functional.isEven(3)).isFalse();
    }

    @Test
    void betweenExcludesBothBounds() {
        assertThat(Functional.between(1, 5, 3)).isTrue();
        assertThat(Functional.between(1, 5, 1)).isFalse();
        assertThat(Functional.between(1, 5, 5)).isFalse();
    }

    @Test
    void initRequiresAtLeastOneElement() {
        final Func_int_T<java.lang.String> boxed = i -> "x";
        final Func_int_int primitive = i -> i;

        assertThatIllegalArgumentException().isThrownBy(() -> Functional.init(boxed, 0)).withMessage("howMany");
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.init(primitive, 0)).withMessage("howMany");
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.init(7, 0)).withMessage("howMany");
    }

    @Test
    void mapsAnIntIterableOfUnknownSizeToObjects() {
        final Func_int_T<java.lang.String> toText = i -> "n" + i;

        assertThat(Functional.map(toText, unsizedInts)).isEqualTo(Arrays.asList("n1", "n2", "n3", "n4"));
    }

    @Test
    void mapsAnIntIterableOfUnknownSizeToObjectsWithItsIndex() {
        final Func2_int_int_T<java.lang.String> describe = (index, value) -> index + ":" + value;

        assertThat(Functional.mapi(describe, unsizedInts)).isEqualTo(Arrays.asList("0:1", "1:2", "2:3", "3:4"));
    }

    @Test
    void mapsAnIterableOfUnknownSizeToInts() {
        final Func_T_int<Integer> doubled = i -> i * 2;

        assertThat(Functional.map(doubled, unsizedBoxed).toArray()).containsExactly(2, 4, 6);
    }

    @Test
    void filtersAnIntIterableOfUnknownSize() {
        final Predicate_int even = i -> i % 2 == 0;

        assertThat(Functional.filter(even, unsizedInts).toArray()).containsExactly(2, 4);
    }

    @Test
    void choosesFromAnIntIterableOfUnknownSize() {
        final Func_int_Option_int evensHalved = i -> i % 2 == 0 ? Option_int.of(i / 2) : Option_int.none();
        final Func_int_T<uk.co.qualitycode.utils.functional.monad.Option<java.lang.String>> evensAsText =
                i -> i % 2 == 0 ? uk.co.qualitycode.utils.functional.monad.Option.of("e" + i) : uk.co.qualitycode.utils.functional.monad.Option.none();

        assertThat(Functional.choose(evensHalved, unsizedInts).toArray()).containsExactly(1, 2);
        assertThat(Functional.choose(evensAsText, unsizedInts)).isEqualTo(Arrays.asList("e2", "e4"));
    }

    @Test
    void partitionsAnIntIterableOfUnknownSize() {
        final Predicate_int even = i -> i % 2 == 0;

        final Tuple2<List<Integer>, List<Integer>> parts = Functional.partition(even, unsizedInts);

        assertThat(parts._1).isEqualTo(Arrays.asList(2, 4));
        assertThat(parts._2).isEqualTo(Arrays.asList(1, 3));
    }

    @Test
    void existsIsFalseWhenNothingMatches() {
        final Predicate_int negative = i -> i < 0;

        assertThat(Functional.exists(negative, ints)).isFalse();
    }

    @Test
    void forAllIsTrueOnlyWhenEveryElementMatches() {
        final Predicate_int positive = i -> i > 0;
        final Predicate_int small = i -> i < 3;

        assertThat(Functional.forAll(positive, ints)).isTrue();
        assertThat(Functional.forAll(small, ints)).isFalse();
    }

    @Test
    void forAll2ComparesAnIntIterableWithAnIterableOfObjects() {
        final Func2_int_T_T<Integer, Boolean> sameValue = (a, b) -> a == b;

        assertThat(Functional.forAll2(sameValue, ints, Arrays.asList(1, 2, 3, 4))).isTrue();
        assertThat(Functional.forAll2(sameValue, ints, Arrays.asList(1, 9, 3, 4))).isFalse();
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.forAll2(sameValue, ints, Arrays.asList(1, 2)));
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.forAll2(sameValue, new IntList(new int[]{1}), Arrays.asList(1, 2)));
    }

    @Test
    void forAll2ComparesAnIterableOfObjectsWithAnIntIterable() {
        final Func2_T_int_T<Integer, Boolean> sameValue = (a, b) -> a == b;

        assertThat(Functional.forAll2(sameValue, Arrays.asList(1, 2, 3, 4), ints)).isTrue();
        assertThat(Functional.forAll2(sameValue, Arrays.asList(1, 9, 3, 4), ints)).isFalse();
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.forAll2(sameValue, Arrays.asList(1, 2), ints));
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.forAll2(sameValue, Arrays.asList(1, 2, 3, 4, 5), ints));
    }

    @Test
    void forAll2ComparesTwoIntIterables() {
        final Func2_int_int_T<Boolean> sameValue = (a, b) -> a == b;

        assertThat(Functional.forAll2(sameValue, ints, new IntList(new int[]{1, 2, 3, 4}))).isTrue();
        assertThat(Functional.forAll2(sameValue, ints, new IntList(new int[]{1, 2, 0, 4}))).isFalse();
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.forAll2(sameValue, ints, new IntList(new int[]{1})));
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.forAll2(sameValue, new IntList(new int[]{1}), ints));
    }

    @Test
    void toArrayCopiesACollectionAndDrainsAnIterable() {
        assertThat(Functional.toArray(Arrays.asList(1, 2))).containsExactly(1, 2);
        assertThat(Functional.toArray(unsizedBoxed)).containsExactly(1, 2, 3);
    }

    @Test
    void toMutableSetCopiesACollectionAndDrainsAnIterable() {
        final Set<Integer> fromCollection = Functional.toMutableSet(Arrays.asList(1, 2, 2));
        final Set<Integer> fromIterable = Functional.toMutableSet(unsizedBoxed);

        assertThat(fromCollection).isEqualTo(new java.util.HashSet<>(Arrays.asList(1, 2)));
        assertThat(fromIterable).isEqualTo(new java.util.HashSet<>(Arrays.asList(1, 2, 3)));
    }

    @Test
    void lastOfAnArrayIsItsFinalElement() {
        assertThat(Functional.last(new java.lang.String[]{"a", "b"})).isEqualTo("b");
    }

    @Test
    void lastOfAnEmptyArrayIsRejected() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Functional.last(new java.lang.String[0]))
                .withMessage("Functional.last(T[]): input must not be empty");
    }

    @Test
    void takeRejectsANegativeCountAndTakesNothingForZero() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Functional.take(-1, Arrays.asList(1, 2)))
                .withMessage("Functional.take(int,Iterable<T>): howMany is negative");
        assertThat(Functional.take(0, Arrays.asList(1, 2))).isEmpty();
    }

    @Test
    void skipRejectsANegativeCount() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Functional.skip(-1, Arrays.asList(1, 2)))
                .withMessage("Functional.skip(int,List<T>): howMany is negative");
    }

    @Test
    void curriedTakeSkipTakeWhileAndSkipWhileApplyToTheirInput() {
        final Function<Iterable<? extends Integer>, List<Integer>> takeTwo = Functional.take(2);
        final Function<List<? extends Integer>, List<Integer>> skipTwo = Functional.skip(2);
        final Function<List<Integer>, List<Integer>> takeSmall = Functional.takeWhile(i -> i < 3);
        final Function<List<Integer>, List<Integer>> skipSmall = Functional.skipWhile(i -> i < 3);
        final List<Integer> input = Arrays.asList(1, 2, 3, 4);

        assertThat(takeTwo.apply(input)).isEqualTo(Arrays.asList(1, 2));
        assertThat(skipTwo.apply(input)).isEqualTo(Arrays.asList(3, 4));
        assertThat(takeSmall.apply(input)).isEqualTo(Arrays.asList(1, 2));
        assertThat(skipSmall.apply(input)).isEqualTo(Arrays.asList(3, 4));
    }

    @Test
    void curriedCollectFlattensWhatTheFunctionProduces() {
        final Function<Iterable<Integer>, List<Integer>> repeatTwice = Functional.collect(i -> Arrays.asList(i, i));

        assertThat(repeatTwice.apply(Arrays.asList(1, 2))).isEqualTo(Arrays.asList(1, 1, 2, 2));
    }

    @Test
    void zipPairsElementsOfCollectionsAndOfUnsizedIterables() {
        assertThat(Functional.zip(Arrays.asList(1, 2), Arrays.asList("a", "b")))
                .isEqualTo(Arrays.asList(Tuple.of(1, "a"), Tuple.of(2, "b")));
        assertThat(Functional.zip(unsizedBoxed, Arrays.asList("a", "b", "c")))
                .isEqualTo(Arrays.asList(Tuple.of(1, "a"), Tuple.of(2, "b"), Tuple.of(3, "c")));
    }

    @Test
    void zipRejectsDifferentLengths() {
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.zip(Arrays.asList(1, 2), Arrays.asList("a")));
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.zip(unsizedBoxed, Arrays.asList("a")));
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.zip(Arrays.asList("a"), unsizedBoxed));
    }

    @Test
    void zip3TriplesElementsOfCollectionsAndOfUnsizedIterables() {
        final List<Tuple3<Integer, java.lang.String, java.lang.String>> expected = Collections.singletonList(Tuple.of(1, "a", "x"));

        assertThat(Functional.zip3(Arrays.asList(1), Arrays.asList("a"), Arrays.asList("x"))).isEqualTo(expected);
        assertThat(Functional.zip3(unsizedOne, Arrays.asList("a"), Arrays.asList("x"))).isEqualTo(expected);
    }

    @Test
    void zip3RejectsDifferentLengths() {
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.zip3(Arrays.asList(1, 2), Arrays.asList("a"), Arrays.asList("x")));
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.zip3(unsizedBoxed, Arrays.asList("a"), Arrays.asList("x")));
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.zip3(Arrays.asList(1), unsizedBoxed, Arrays.asList("x")));
    }

    @Test
    void zip3OfIntIterablesRejectsDifferentLengths() {
        final IntList one = new IntList(new int[]{1});

        assertThatIllegalArgumentException().isThrownBy(() -> Functional.zip3(ints, one, one));
        assertThatIllegalArgumentException().isThrownBy(() -> Functional.zip3(one, one, ints));
    }

    @Test
    void takeNAndYieldTakesWhatIsAvailable() {
        final Tuple2<List<Integer>, Iterable<Integer>> some = Functional.takeNAndYield(Arrays.asList(1, 2, 3, 4, 5), 2);
        final Tuple2<List<Integer>, Iterable<Integer>> tooMany = Functional.takeNAndYield(Arrays.asList(1, 2, 3), 5);
        final Tuple2<List<Integer>, Iterable<Integer>> none = Functional.takeNAndYield(Arrays.asList(1, 2, 3), 0);
        final Tuple2<List<Integer>, Iterable<Integer>> fromEmpty = Functional.takeNAndYield(Collections.<Integer>emptyList(), 2);

        assertThat(some._1).isEqualTo(Arrays.asList(1, 2));
        assertThat(drain(some._2)).isEqualTo(Arrays.asList(3, 4, 5));
        assertThat(tooMany._1).isEqualTo(Arrays.asList(1, 2, 3));
        assertThat(drain(tooMany._2)).isEmpty();
        assertThat(none._1).isEmpty();
        assertThat(drain(none._2)).isEqualTo(Arrays.asList(1, 2, 3));
        assertThat(fromEmpty._1).isEmpty();
    }

    @Test
    void rangesAreEqualWhenBothBoundsAre() {
        final Functional.Range<Integer> range = new Functional.Range<>(1, 5);

        assertThat(range.from()).isEqualTo(1);
        assertThat(range.to()).isEqualTo(5);
        assertThat(range).isEqualTo(new Functional.Range<>(1, 5)).hasSameHashCodeAs(new Functional.Range<>(1, 5));
        assertThat(range).isNotEqualTo(new Functional.Range<>(1, 6)).isNotEqualTo(new Functional.Range<>(0, 5)).isNotEqualTo("1..5");
    }

    private static <T> List<T> drain(final Iterable<T> iterable) {
        final Iterator<T> iterator = iterable.iterator();
        final java.util.ArrayList<T> drained = new java.util.ArrayList<>();
        iterator.forEachRemaining(drained::add);
        return drained;
    }
}
