package uk.co.qualitycode.utils.functional.countedstream;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Optional;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static uk.co.qualitycode.utils.functional.countedstream.ApplyOrTakeAction.apply;

class ApplyOrTakeActionTest {
    private final Object element = new Object();
    private final Object fallback = new Object();

    @Test
    void applyReturnsTheOnlyElement() {
        assertThat(apply(Function.identity()).ifSingleElement(Collections.singleton(element)).orThrow(() -> new RuntimeException("Busted"))).isSameAs(element);
    }

    @Test
    void applyAppliesTheFunctionToTheOnlyElement() {
        assertThat(apply((Integer i) -> i * 2).ifSingleElement(Collections.singleton(21)).orElse(() -> 0)).isEqualTo(42);
    }

    @Test
    void applyThrowsWithNoElements() {
        final RuntimeException busted = new RuntimeException("Busted");

        assertThatExceptionOfType(RuntimeException.class)
                .isThrownBy(() -> apply(Function.identity()).ifSingleElement(Collections.emptyList()).orThrow(() -> busted))
                .isInstanceOf(RuntimeException.class)
                .withMessage("Busted");
    }

    @Test
    void applyThrowsWithMoreThanOneElement() {
        assertThatExceptionOfType(IllegalStateException.class)
                .isThrownBy(() -> apply(Function.identity()).ifSingleElement(Collections.nCopies(2, element)).orThrow(() -> new IllegalStateException("not single")))
                .withMessage("not single");
    }

    @Test
    void applyOrElseWithASingleElementIgnoresTheAction() {
        assertThat(apply(Function.identity()).ifSingleElement(Collections.singleton(element)).orElse(() -> fallback)).isSameAs(element);
    }

    @Test
    void applyOrElseWithNoElementsTakesTheAction() {
        assertThat(apply(Function.identity()).ifSingleElement(Collections.emptyList()).orElse(() -> fallback)).isSameAs(fallback);
    }

    @Test
    void applyOrElseWithMoreThanOneElementTakesTheAction() {
        assertThat(apply(Function.identity()).ifSingleElement(Collections.nCopies(2, element)).orElse(() -> fallback)).isSameAs(fallback);
    }

    @Test
    void applyOrElseOptionalWithASingleElementIgnoresTheAction() {
        assertThat(apply(Function.identity()).ifSingleElement(Collections.singleton(element)).orElseOptional(() -> fallback)).isEqualTo(Optional.of(element));
    }

    @Test
    void applyOrElseOptionalWithNoElementsTakesTheAction() {
        assertThat(apply(Function.identity()).ifSingleElement(Collections.emptyList()).orElseOptional(() -> fallback)).isEqualTo(Optional.of(fallback));
    }

    @Test
    void applyOrElseOptionalWithMoreThanOneElementTakesTheAction() {
        assertThat(apply(Function.identity()).ifSingleElement(Collections.nCopies(2, element)).orElseOptional(() -> fallback)).isEqualTo(Optional.of(fallback));
    }

    @Test
    void applyRejectsANullFunction() {
        assertThatNullPointerException().isThrownBy(() -> apply(null)).withMessage("f must not be null");
    }

    @Test
    void ifSingleElementRejectsANullCollection() {
        assertThatNullPointerException().isThrownBy(() -> apply(Function.identity()).ifSingleElement(null)).withMessage("us must not be null");
    }
}
