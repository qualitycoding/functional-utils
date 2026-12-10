package uk.co.qualitycode.utils.functional.countedstream;

import io.vavr.collection.List;

import java.util.Collection;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

import static java.util.Objects.requireNonNull;
import static uk.co.qualitycode.utils.functional.comparing.integer.HasSize.hasSize;
import static uk.co.qualitycode.utils.functional.countedstream.SeqCounter.toCountedSeq;

public final class ApplyOrTakeAction {
    private ApplyOrTakeAction() {
    }

    public static <U, V> ApplyOr<U, V> apply(final Function<U, V> f) {
        return new ApplyOr<>(requireNonNull(f, "f must not be null"));
    }

    public static class ApplyOr<U, V> {
        private final Function<U, V> f;

        private ApplyOr(final Function<U, V> f) {
            this.f = f;
        }

        public Action<U, V> ifSingleElement(final Collection<U> us) {
            return new Action<>(f, requireNonNull(us, "us must not be null"));
        }

        public static class Action<U, V> {
            private final Function<U, V> f;
            private final Collection<U> xs;

            private Action(final Function<U, V> f, final Collection<U> xs) {
                this.f = f;
                this.xs = xs;
            }

            public V orElse(final Supplier<V> action) {
                return doIt(action).get(0);
            }

            public Optional<V> orElseOptional(final Supplier<V> action) {
                return doIt(action).headOption().toJavaOptional();
            }

            public V orThrow(final Supplier<? extends RuntimeException> ex) {
                return doIt(() -> {
                    throw ex.get();
                }).get(0);
            }

            private List<V> doIt(final Supplier<V> action) {
                // We need special behaviour for empty collections because they will never trigger the map in the CounterResults constructor during orElse()
                return xs.isEmpty()
                        ? List.of(action.get())
                        : xs.stream()
                        .collect(toCountedSeq())
                        .sizeSatisfies(hasSize(1), f)
                        .orElse(__ -> action.get())
                        .getResults();
            }
        }

    }
}
