package uk.co.qualitycode.utils.functional.comparing;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static uk.co.qualitycode.utils.functional.comparing.Or.or;

class OrTest {
    private final Comparator<Integer> always = value -> true;
    private final Comparator<Integer> never = value -> false;

    @Test
    void firstMustNotBeNull() {
        assertThatNullPointerException().isThrownBy(() -> or(null, always)).withMessage("c1 must not be null");
    }

    @Test
    void secondMustNotBeNull() {
        assertThatNullPointerException().isThrownBy(() -> or(always, null)).withMessage("c2 must not be null");
    }

    @Test
    void isTrueWhenOnlyTheSecondIsTrue() {
        assertThat(or(never, always).compareWith(51)).isTrue();
    }

    @Test
    void isFalseWhenBothAreFalse() {
        assertThat(or(never, never).compareWith(51)).isFalse();
    }

    @Test
    void isTrueWhenTheFirstIsTrue() {
        assertThat(or(always, never).compareWith(51)).isTrue();
    }

    @Test
    void doesNotAskTheSecondWhenTheFirstIsTrue() {
        final AtomicInteger asked = new AtomicInteger();
        final Comparator<Integer> counting = value -> asked.incrementAndGet() > 0;

        or(always, counting).compareWith(51);

        assertThat(asked.get()).isEqualTo(0);
    }
}
