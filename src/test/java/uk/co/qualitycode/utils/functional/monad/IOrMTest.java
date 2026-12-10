package uk.co.qualitycode.utils.functional.monad;

import io.vavr.collection.List;
import org.junit.jupiter.api.Test;

import java.util.function.BinaryOperator;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class IOrMTest {
    private static final BinaryOperator<java.lang.String> CONCAT = java.lang.String::concat;

    private static IOrM<java.lang.String, Integer> left(final java.lang.String l) {
        return IOrM.left(CONCAT, l);
    }

    private static IOrM<java.lang.String, Integer> right(final int r) {
        return IOrM.right(CONCAT, r);
    }

    private static IOrM<java.lang.String, Integer> both(final java.lang.String l, final int r) {
        return IOrM.both(CONCAT, l, r);
    }

    @Test
    void factoriesBuildTheMatchingIOr() {
        assertThat(left("l").toIOr()).isEqualTo(IOr.left("l"));
        assertThat(right(1).toIOr()).isEqualTo(IOr.right(1));
        assertThat(both("l", 1).toIOr()).isEqualTo(IOr.both("l", 1));
    }

    @Test
    void ofWrapsAnIOr() {
        assertThat(IOrM.of(CONCAT, IOr.both("l", 1))).isEqualTo(both("l", 1));
    }

    @Test
    void factoriesRejectNull() {
        assertThatNullPointerException().isThrownBy(() -> IOrM.of(null, IOr.right(1))).withMessage("combine must not be null");
        assertThatNullPointerException().isThrownBy(() -> IOrM.of(CONCAT, null)).withMessage("ior must not be null");
        assertThatNullPointerException().isThrownBy(() -> IOrM.pure(null)).withMessage("combine must not be null");
    }

    @Test
    void shapesAreReported() {
        assertThat(left("l").hasLeft()).isTrue();
        assertThat(left("l").hasValue()).isFalse();
        assertThat(right(1).hasLeft()).isFalse();
        assertThat(right(1).hasValue()).isTrue();
        assertThat(both("l", 1).hasBoth()).isTrue();
        assertThat(right(1).hasBoth()).isFalse();
    }

    @Test
    void foldHandlesEachShape() {
        final Function<IOrM<java.lang.String, Integer>, java.lang.String> describe =
                m -> m.fold(l -> "left " + l, r -> "right " + r, (l, r) -> "both " + l + " " + r);

        assertThat(describe.apply(left("l"))).isEqualTo("left l");
        assertThat(describe.apply(right(1))).isEqualTo("right 1");
        assertThat(describe.apply(both("l", 1))).isEqualTo("both l 1");
    }

    @Test
    void pureWrapsAsARight() {
        assertThat(IOrM.pure(CONCAT).of(5)).isEqualTo(right(5));
    }

    @Test
    void unitWrapsAsARightIgnoringTheReceiversValue() {
        assertThat(both("l", 1).unit("u")).isEqualTo(IOrM.right(CONCAT, "u"));
    }

    @Test
    void aLeftStopsTheComputationWithoutCallingTheFunction() {
        final IOrM<java.lang.String, Integer> result = left("l").flatMap(i -> {
            throw new AssertionError("must not be called");
        });

        assertThat(result).isEqualTo(left("l"));
    }

    @Test
    void aRightContinuesWithTheFunctionsResult() {
        assertThat(right(1).flatMap(i -> both("w", i + 1))).isEqualTo(both("w", 2));
    }

    @Test
    void aBothKeepsItsLeftWhenTheFunctionGivesARight() {
        assertThat(both("a", 1).flatMap(i -> right(i + 1))).isEqualTo(both("a", 2));
    }

    @Test
    void aBothBecomesACombinedLeftWhenTheFunctionGivesALeft() {
        assertThat(both("a", 1).flatMap(i -> left("b"))).isEqualTo(left("ab"));
    }

    @Test
    void aBothCombinesLeftsEarlierFirstWhenTheFunctionGivesABoth() {
        assertThat(both("a", 1).flatMap(i -> both("b", i + 1))).isEqualTo(both("ab", 2));
    }

    @Test
    void theReceiversCombiningFunctionIsUsed() {
        final IOrM<java.lang.String, Integer> reversing = IOrM.both((x, y) -> y + x, "a", 1);

        assertThat(reversing.flatMap(i -> both("b", i))).isEqualTo(both("ba", 1));
    }

    @Test
    void flatMapRejectsANullFunction() {
        assertThatNullPointerException().isThrownBy(() -> right(1).flatMap(null)).withMessage("f must not be null");
    }

    @Test
    void flatMapIsAssociativeWhenStepsProduceLefts() {
        final Function<Integer, AnyM<IOrM.Witness<java.lang.String>, Integer>> f = i -> both("f", i + 1);
        final Function<Integer, AnyM<IOrM.Witness<java.lang.String>, Integer>> g = i -> both("g", i * 10);
        final IOrM<java.lang.String, Integer> m = both("m", 1);

        assertThat(m.flatMap(f).flatMap(g)).isEqualTo(m.flatMap(x -> f.apply(x).flatMap(g)));
        assertThat(m.flatMap(f).flatMap(g)).isEqualTo(both("mfg", 20));
    }

    @Test
    void zipWithAccumulatesLeftsFromBothSides() {
        assertThat(both("a", 1).zipWith(both("b", 2), Integer::sum)).isEqualTo(both("ab", 3));
    }

    @Test
    void sequenceAccumulatesLefts() {
        final AnyM<IOrM.Witness<java.lang.String>, List<Integer>> sequenced =
                AnyM.sequence(IOrM.pure(CONCAT), java.util.Arrays.asList(both("a", 1), right(2), both("c", 3)));

        assertThat(sequenced).isEqualTo(IOrM.both(CONCAT, "ac", List.of(1, 2, 3)));
    }

    @Test
    void mapTransformsTheRightAndKeepsTheLeft() {
        assertThat(both("a", 1).map(i -> i + 1)).isEqualTo(both("a", 2));
        assertThat(left("a").map(i -> i + 1)).isEqualTo(left("a"));
    }

    @Test
    void apAppliesTheWrappedFunction() {
        assertThat(both("a", 1).<Integer>ap(IOrM.right(CONCAT, (Function<Integer, Integer>) i -> i + 1))).isEqualTo(both("a", 2));
    }

    @Test
    void narrowRecoversTheConcreteType() {
        final AnyM<IOrM.Witness<java.lang.String>, Integer> viewed = right(1);

        assertThat(IOrM.narrow(viewed)).isSameAs(viewed);
    }

    @Test
    void narrowRejectsNull() {
        assertThatNullPointerException().isThrownBy(() -> IOrM.narrow(null)).withMessage("m must not be null");
    }

    @Test
    void equalityIgnoresTheCombiningFunction() {
        assertThat(IOrM.both((java.lang.String x, java.lang.String y) -> y, "a", 1)).isEqualTo(both("a", 1)).hasSameHashCodeAs(both("a", 1));
    }

    @Test
    void differentShapesAreNotEqual() {
        assertThat(left("a")).isNotEqualTo(both("a", 1)).isNotEqualTo("a");
    }

    @Test
    void toStringShowsTheShape() {
        assertThat(left("a")).hasToString("Left(a)");
        assertThat(right(1)).hasToString("Right(1)");
        assertThat(both("a", 1)).hasToString("Both(a, 1)");
    }
}
