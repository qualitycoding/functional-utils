package uk.co.qualitycode.utils.functional.comparing.integer;

import org.junit.jupiter.api.Test;
import uk.co.qualitycode.utils.functional.comparing.Comparator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static uk.co.qualitycode.utils.functional.comparing.integer.HasSize.hasSize;
import static uk.co.qualitycode.utils.functional.comparing.integer.HasSize.isEmpty;
import static uk.co.qualitycode.utils.functional.comparing.integer.LessThan.lessThan;

class HasSizeTest {
    @Test
    void aNullComparatorIsRejected() {
        assertThatNullPointerException().isThrownBy(() -> hasSize(null)).withMessage("comparator must not be null");
    }

    @Test
    void aSizeMatchesOnlyThatSize() {
        assertThat(hasSize(33).compareWith(33)).isTrue();
        assertThat(hasSize(33).compareWith(34)).isFalse();
    }

    @Test
    void aComparatorDecidesWhetherTheSizeMatches() {
        final Comparator<Integer> small = lessThan(5);

        assertThat(hasSize(small).compareWith(3)).isTrue();
        assertThat(hasSize(small).compareWith(5)).isFalse();
    }

    @Test
    void isEmptyMatchesOnlyZero() {
        assertThat(isEmpty().compareWith(0)).isTrue();
        assertThat(isEmpty().compareWith(1)).isFalse();
    }
}
