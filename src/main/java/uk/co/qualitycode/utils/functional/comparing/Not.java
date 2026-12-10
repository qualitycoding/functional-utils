package uk.co.qualitycode.utils.functional.comparing;

import static java.util.Objects.requireNonNull;

public final class Not {
    private Not() {
    }

    public static <T> Comparator<T> not(final Comparator<T> check) {
        requireNonNull(check, "check must not be null");
        return value -> !check.compareWith(value);
    }
}
