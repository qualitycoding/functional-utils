package uk.co.qualitycode.utils.functional.monad;

import java.util.Optional;
import java.util.function.Function;

import static java.util.Objects.requireNonNull;

public final class ValueExtractorOrDefault {
    private final java.lang.String defaultValue;

    public ValueExtractorOrDefault() {
        this("");
    }

    public ValueExtractorOrDefault(final java.lang.String defaultValue) {
        this.defaultValue = requireNonNull(defaultValue, "defaultValue must not be null");
    }

    public <T> MapOrDefault<T> value(final T t) {
        return f -> () -> mapOrDefault(f, Optional.ofNullable(t));
    }

    public <T> MapOrDefault<T> value(final Optional<T> t) {
        requireNonNull(t, "t must not be null");
        return f -> () -> mapOrDefault(f, t);
    }

    public java.lang.String valueOrDefault(final java.lang.String value) {
        return mapOrDefault(Function.identity(), Optional.ofNullable(value));
    }

    public java.lang.String valueOrDefault(final Optional<java.lang.String> value) {
        requireNonNull(value, "value must not be null");
        return mapOrDefault(Function.identity(), value);
    }

    public interface MapOrDefault<T> {
        Or then(Function<T, java.lang.String> f);

        interface Or {
            java.lang.String orDefault();
        }
    }

    private <T> java.lang.String mapOrDefault(final Function<T, java.lang.String> f, final Optional<T> value) {
        return value.map(f).orElse(defaultValue);
    }
}
