package uk.co.qualitycode.utils.functional.comparing.integer;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static uk.co.qualitycode.utils.functional.comparing.integer.LessThan.lessThan;

class LessThanTest {
    @Test
    void isTrueOnlyBelowTheBound() {
        assertThat(lessThan(5).compareWith(4)).isTrue();
        assertThat(lessThan(5).compareWith(5)).isFalse();
        assertThat(lessThan(5).compareWith(9)).isFalse();
    }
}
