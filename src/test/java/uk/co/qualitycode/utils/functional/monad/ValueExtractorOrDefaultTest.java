package uk.co.qualitycode.utils.functional.monad;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class ValueExtractorOrDefaultTest {
    private final ValueExtractorOrDefault extractor = new ValueExtractorOrDefault();
    private final ValueExtractorOrDefault extractorWithDefaultAssigned = new ValueExtractorOrDefault("juan");

    @Test
    void aNullDefaultIsRejected() {
        assertThatNullPointerException().isThrownBy(() -> new ValueExtractorOrDefault(null)).withMessage("defaultValue must not be null");
    }

    @Test
    void aPresentStringIsReturned() {
        final java.lang.String value = "testValue";

        assertThat(extractor.valueOrDefault(value)).isEqualTo("testValue");
    }

    @Test
    void anAbsentStringGivesTheEmptyDefault() {
        final java.lang.String value = null;

        assertThat(extractor.valueOrDefault(value)).isEqualTo("");
    }

    @Test
    void aPresentOptionalIsReturned() {
        final Optional<java.lang.String> value = Optional.of("testValue");

        assertThat(extractor.valueOrDefault(value)).isEqualTo("testValue");
    }

    @Test
    void anEmptyOptionalGivesTheEmptyDefault() {
        final Optional<java.lang.String> value = Optional.empty();

        assertThat(extractor.valueOrDefault(value)).isEqualTo("");
    }

    @Test
    void anAbsentStringGivesTheAssignedDefault() {
        final java.lang.String value = null;

        assertThat(extractorWithDefaultAssigned.valueOrDefault(value)).isEqualTo("juan");
    }

    @Test
    void anEmptyOptionalGivesTheAssignedDefault() {
        final Optional<java.lang.String> value = Optional.empty();

        assertThat(extractorWithDefaultAssigned.valueOrDefault(value)).isEqualTo("juan");
    }

    @Test
    void aNullOptionalStringIsRejected() {
        final Optional<java.lang.String> value = null;

        assertThatNullPointerException().isThrownBy(() -> extractor.valueOrDefault(value)).withMessage("value must not be null");
    }

    @Test
    void aPresentValueIsMapped() {
        final Integer value = 21;

        assertThat(extractor.value(value).then(i -> "n" + i * 2).orDefault()).isEqualTo("n42");
    }

    @Test
    void anAbsentValueGivesTheDefaultWithoutMapping() {
        final Integer value = null;

        assertThat(extractorWithDefaultAssigned.value(value).then(i -> "mapped").orDefault()).isEqualTo("juan");
    }

    @Test
    void aPresentOptionalValueIsMapped() {
        final Optional<Integer> value = Optional.of(21);

        assertThat(extractor.value(value).then(i -> "n" + i * 2).orDefault()).isEqualTo("n42");
    }

    @Test
    void anEmptyOptionalValueGivesTheDefaultWithoutMapping() {
        final Optional<Integer> value = Optional.empty();

        assertThat(extractorWithDefaultAssigned.value(value).then(i -> "mapped").orDefault()).isEqualTo("juan");
    }

    @Test
    void aNullOptionalValueIsRejected() {
        final Optional<Integer> value = null;

        assertThatNullPointerException().isThrownBy(() -> extractor.value(value)).withMessage("t must not be null");
    }
}
