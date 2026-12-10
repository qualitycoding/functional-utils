package uk.co.qualitycode.utils.functional.monad;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class IdentityTest {
    @Test
    void ofWrapsTheValue() {
        assertThat(Identity.of("v").get()).isEqualTo("v");
    }

    @Test
    void ofRejectsNull() {
        assertThatNullPointerException()
                .isThrownBy(() -> Identity.of(null))
                .withMessage("value must not be null");
    }

    @Test
    void unitWrapsTheValueIgnoringTheReceiver() {
        assertThat(Identity.of(1).unit("u")).isEqualTo(Identity.of("u"));
    }

    @Test
    void flatMapAppliesTheFunction() {
        assertThat(Identity.of(4).flatMap(i -> Identity.of(i + 1))).isEqualTo(Identity.of(5));
    }

    @Test
    void flatMapRejectsANullFunction() {
        assertThatNullPointerException()
                .isThrownBy(() -> Identity.of(4).flatMap(null))
                .withMessage("f must not be null");
    }

    @Test
    void mapTransformsTheValue() {
        assertThat(Identity.of(4).map(i -> "n" + i)).isEqualTo(Identity.of("n4"));
    }

    @Test
    void mapRejectsANullFunction() {
        assertThatNullPointerException()
                .isThrownBy(() -> Identity.of(4).map(null))
                .withMessage("f must not be null");
    }

    @Test
    void apAppliesTheWrappedFunction() {
        assertThat(Identity.of(4).<Integer>ap(Identity.of(i -> i * 10))).isEqualTo(Identity.of(40));
    }

    @Test
    void zipWithCombinesTwoValues() {
        assertThat(Identity.of(4).zipWith(Identity.of(5), Integer::sum)).isEqualTo(Identity.of(9));
    }

    @Test
    void narrowRecoversTheConcreteType() {
        final AnyM<Identity.Witness, Integer> viewed = Identity.of(4);

        assertThat(Identity.narrow(viewed)).isSameAs(viewed);
    }

    @Test
    void narrowRejectsNull() {
        assertThatNullPointerException()
                .isThrownBy(() -> Identity.narrow(null))
                .withMessage("m must not be null");
    }

    @Test
    void identitiesWithEqualValuesAreEqual() {
        assertThat(Identity.of("a")).isEqualTo(Identity.of("a")).hasSameHashCodeAs(Identity.of("a"));
    }

    @Test
    void identitiesWithDifferentValuesAreNotEqual() {
        assertThat(Identity.of("a")).isNotEqualTo(Identity.of("b")).isNotEqualTo("a");
    }

    @Test
    void toStringShowsTheValue() {
        assertThat(Identity.of("a")).hasToString("Identity(a)");
    }
}
