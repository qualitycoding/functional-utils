package uk.co.qualitycode.utils.functional.comparing;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static uk.co.qualitycode.utils.functional.comparing.Not.not;

class NotTest {
    private final Comparator<Integer> isFive = value -> value == 5;

    @Test
    void invertsATrueComparison() {
        assertThat(not(isFive).compareWith(5)).isFalse();
    }

    @Test
    void invertsAFalseComparison() {
        assertThat(not(isFive).compareWith(6)).isTrue();
    }

    @Test
    void rejectsANullComparator() {
        assertThatNullPointerException().isThrownBy(() -> not(null)).withMessage("check must not be null");
    }
}
