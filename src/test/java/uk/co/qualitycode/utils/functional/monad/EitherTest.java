package uk.co.qualitycode.utils.functional.monad;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EitherTest {
    private static final Either<java.lang.String, Integer> RIGHT = Either.right(3);
    private static final Either<java.lang.String, Integer> LEFT = Either.left("bad");

    @Test
    void rightIsRightAndNotLeft() {
        assertThat(RIGHT.isRight()).isTrue();
        assertThat(RIGHT.isLeft()).isFalse();
    }

    @Test
    void leftIsLeftAndNotRight() {
        assertThat(LEFT.isLeft()).isTrue();
        assertThat(LEFT.isRight()).isFalse();
    }

    @Test
    void factoriesRejectNull() {
        assertThatNullPointerException().isThrownBy(() -> Either.left(null)).withMessage("left must not be null");
        assertThatNullPointerException().isThrownBy(() -> Either.right(null)).withMessage("right must not be null");
        assertThatNullPointerException().isThrownBy(() -> Either.of(null)).withMessage("either must not be null");
    }

    @Test
    void ofWrapsAVavrEither() {
        assertThat(Either.of(io.vavr.control.Either.right(3))).isEqualTo(RIGHT);
        assertThat(Either.of(io.vavr.control.Either.left("bad"))).isEqualTo(LEFT);
    }

    @Test
    void toVavrEitherUnwraps() {
        assertThat(RIGHT.toVavrEither()).isEqualTo(io.vavr.control.Either.right(3));
    }

    @Test
    void getReadsTheRight() {
        assertThat(RIGHT.get()).isEqualTo(3);
    }

    @Test
    void getOnALeftThrows() {
        assertThatThrownBy(LEFT::get).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void getLeftReadsTheLeft() {
        assertThat(LEFT.getLeft()).isEqualTo("bad");
    }

    @Test
    void getLeftOnARightThrows() {
        assertThatThrownBy(RIGHT::getLeft).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void getOrElseValueFallsBackOnlyForALeft() {
        assertThat(RIGHT.getOrElse(9)).isEqualTo(3);
        assertThat(LEFT.getOrElse(9)).isEqualTo(9);
    }

    @Test
    void getOrElseSupplierFallsBackOnlyForALeft() {
        assertThat(RIGHT.getOrElse(() -> 9)).isEqualTo(3);
        assertThat(LEFT.getOrElse(() -> 9)).isEqualTo(9);
    }

    @Test
    void getOrElseRejectsANullSupplier() {
        assertThatNullPointerException()
                .isThrownBy(() -> RIGHT.getOrElse((java.util.function.Supplier<Integer>) null))
                .withMessage("supplier must not be null");
    }

    @Test
    void foldHandlesEachShape() {
        assertThat(RIGHT.<java.lang.String>fold(l -> "left " + l, r -> "right " + r)).isEqualTo("right 3");
        assertThat(LEFT.<java.lang.String>fold(l -> "left " + l, r -> "right " + r)).isEqualTo("left bad");
    }

    @Test
    void foldRejectsNullFunctions() {
        assertThatNullPointerException().isThrownBy(() -> RIGHT.fold(null, r -> r)).withMessage("ifLeft must not be null");
        assertThatNullPointerException().isThrownBy(() -> RIGHT.fold(l -> l, null)).withMessage("ifRight must not be null");
    }

    @Test
    void mapLeftTransformsOnlyALeft() {
        assertThat(LEFT.mapLeft(java.lang.String::length)).isEqualTo(Either.left(3));
        assertThat(RIGHT.mapLeft(java.lang.String::length)).isEqualTo(Either.right(3));
    }

    @Test
    void mapLeftRejectsANullFunction() {
        assertThatNullPointerException().isThrownBy(() -> LEFT.mapLeft(null)).withMessage("f must not be null");
    }

    @Test
    void swapExchangesTheSides() {
        assertThat(LEFT.swap()).isEqualTo(Either.right("bad"));
        assertThat(RIGHT.swap()).isEqualTo(Either.left(3));
    }

    @Test
    void toOptionKeepsARightAndDropsALeft() {
        assertThat(RIGHT.toOption()).isEqualTo(Option.of(3));
        assertThat(LEFT.toOption()).isEqualTo(Option.none());
    }

    @Test
    void fromOptionConvertsBothShapes() {
        assertThat(Either.fromOption(Option.of(3), "missing")).isEqualTo(Either.right(3));
        assertThat(Either.fromOption(Option.<Integer>none(), "missing")).isEqualTo(Either.left("missing"));
    }

    @Test
    void fromOptionRejectsANullOption() {
        assertThatNullPointerException()
                .isThrownBy(() -> Either.fromOption(null, "missing"))
                .withMessage("option must not be null");
    }

    @Test
    void flatMapContinuesOnARight() {
        assertThat(RIGHT.flatMap(i -> Either.<java.lang.String, Integer>right(i + 1))).isEqualTo(Either.right(4));
    }

    @Test
    void flatMapOnALeftKeepsTheLeftWithoutCallingTheFunction() {
        final Either<java.lang.String, Integer> result = LEFT.flatMap(i -> {
            throw new AssertionError("must not be called");
        });

        assertThat(result).isEqualTo(LEFT);
    }

    @Test
    void flatMapCanTurnARightIntoALeft() {
        assertThat(RIGHT.flatMap(i -> Either.<java.lang.String, Integer>left("rejected " + i))).isEqualTo(Either.left("rejected 3"));
    }

    @Test
    void flatMapRejectsANullFunction() {
        assertThatNullPointerException().isThrownBy(() -> RIGHT.flatMap(null)).withMessage("f must not be null");
    }

    @Test
    void zipWithReportsTheFirstLeft() {
        final Either<java.lang.String, Integer> other = Either.left("other");

        assertThat(LEFT.zipWith(other, Integer::sum)).isEqualTo(LEFT);
        assertThat(RIGHT.zipWith(other, Integer::sum)).isEqualTo(other);
    }

    @Test
    void unitWrapsAsARight() {
        assertThat(LEFT.unit("u")).isEqualTo(Either.right("u"));
    }

    @Test
    void narrowRecoversTheConcreteType() {
        final AnyM<Either.Witness<java.lang.String>, Integer> viewed = RIGHT;

        assertThat(Either.narrow(viewed)).isSameAs(RIGHT);
    }

    @Test
    void narrowRejectsNull() {
        assertThatNullPointerException().isThrownBy(() -> Either.narrow(null)).withMessage("m must not be null");
    }

    @Test
    void equalEithersHaveEqualHashCodes() {
        assertThat(Either.right(3)).isEqualTo(RIGHT).hasSameHashCodeAs(RIGHT);
    }

    @Test
    void aLeftAndARightWithTheSameValueDiffer() {
        assertThat(Either.left(3)).isNotEqualTo(Either.right(3)).isNotEqualTo(3);
    }

    @Test
    void toStringShowsTheSide() {
        assertThat(RIGHT).hasToString("Right(3)");
        assertThat(LEFT).hasToString("Left(bad)");
    }
}
