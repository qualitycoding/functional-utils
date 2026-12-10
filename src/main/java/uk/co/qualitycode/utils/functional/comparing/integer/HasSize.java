package uk.co.qualitycode.utils.functional.comparing.integer;

import uk.co.qualitycode.utils.functional.comparing.Comparator;

import java.util.Objects;

import static java.util.Objects.requireNonNull;

public final class HasSize implements Comparator<Integer> {
    private final Comparator<Integer> check;

    private HasSize(final Comparator<Integer> check) {
        this.check = check;
    }

    public static Comparator<Integer> isEmpty() {
        return hasSize(0);
    }

    public static Comparator<Integer> hasSize(final int i) {
        return new HasSize(value -> Objects.equals(value, i));
    }

    public static Comparator<Integer> hasSize(final Comparator<Integer> c) {
        return new HasSize(requireNonNull(c, "comparator must not be null"));
    }

    @Override
    public boolean compareWith(final Integer value) {
        return check.compareWith(value);
    }
}
