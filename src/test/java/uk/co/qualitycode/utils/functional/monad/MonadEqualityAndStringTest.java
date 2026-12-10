package uk.co.qualitycode.utils.functional.monad;

import org.junit.jupiter.api.Test;

import java.util.function.BinaryOperator;

import static org.assertj.core.api.Assertions.assertThat;

class MonadEqualityAndStringTest {
    private static final BinaryOperator<java.lang.String> CONCAT = java.lang.String::concat;

    @Test
    void everyMonadEqualsItself() {
        final Option<Integer> option = Option.of(1);
        final Either<java.lang.String, Integer> either = Either.right(1);
        final IOr<java.lang.String, Integer> ior = IOr.both("l", 1);
        final IOrM<java.lang.String, Integer> iorm = IOrM.both(CONCAT, "l", 1);
        final Identity<Integer> identity = Identity.of(1);

        assertThat(option.equals(option)).isTrue();
        assertThat(either.equals(either)).isTrue();
        assertThat(ior.equals(ior)).isTrue();
        assertThat(iorm.equals(iorm)).isTrue();
        assertThat(identity.equals(identity)).isTrue();
    }

    @Test
    void noMonadEqualsNullOrAnUnrelatedObject() {
        assertThat(Option.of(1).equals(null)).isFalse();
        assertThat(Option.of(1).equals("1")).isFalse();
        assertThat(Either.right(1).equals(null)).isFalse();
        assertThat(IOr.both("l", 1).equals(null)).isFalse();
        assertThat(IOr.both("l", 1).equals("l")).isFalse();
        assertThat(IOrM.both(CONCAT, "l", 1).equals(null)).isFalse();
        assertThat(Identity.of(1).equals(null)).isFalse();
    }

    @Test
    void optionGetOrElseWithAValueFallsBackOnlyWhenEmpty() {
        assertThat(Option.of(1).getOrElse(2)).isEqualTo(1);
        assertThat(Option.<Integer>none().getOrElse(2)).isEqualTo(2);
    }

    @Test
    void stringsOfTheSameValueAreEqualWhateverTheirRefinement() {
        final String.NonNullString nonNull = String.NonNullString.of("abc");

        assertThat(nonNull).isEqualTo(String.NonNullString.of("abc")).hasSameHashCodeAs(String.NonNullString.of("abc"));
        assertThat(nonNull).isEqualTo(String.NonEmptyString.of("abc"));
        assertThat(nonNull).isNotEqualTo(String.NonNullString.of("abd")).isNotEqualTo("abc");
        assertThat(nonNull.equals(null)).isFalse();
        assertThat(nonNull.equals(nonNull)).isTrue();
    }

    @Test
    void aStringPrintsItsValue() {
        assertThat(String.NonNullString.of("abc")).hasToString("String{value=Some(abc)}");
    }
}
