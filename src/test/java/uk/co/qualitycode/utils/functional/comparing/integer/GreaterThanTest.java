package uk.co.qualitycode.utils.functional.comparing.integer;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static uk.co.qualitycode.utils.functional.comparing.integer.GreaterThan.greaterThan;

class GreaterThanTest {
    @Test
    void isTrueOnlyAboveTheBound() {
        assertThat(greaterThan(5).compareWith(6)).isTrue();
        assertThat(greaterThan(5).compareWith(5)).isFalse();
        assertThat(greaterThan(5).compareWith(1)).isFalse();
    }
}
