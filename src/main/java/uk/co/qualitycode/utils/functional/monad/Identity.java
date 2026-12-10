package uk.co.qualitycode.utils.functional.monad;

import java.util.function.BiFunction;
import java.util.function.Function;

import static java.util.Objects.requireNonNull;

/**
 * The simplest {@link AnyM}: a value in a box that adds no effect. {@code flatMap} just applies the function.
 * <p>
 * It is useful as the base case when building monad transformers (a transformer over Identity behaves like the
 * transformer's own monad), and as the smallest implementation to check generic code against.
 *
 * @param <T> the type of the value
 */
public final class Identity<T> implements AnyM<Identity.Witness, T> {
    /**
     * Identifies Identity as an {@link AnyM}.
     */
    public static final class Witness {
        private Witness() {
        }
    }

    private final T value;

    private Identity(final T value) {
        this.value = value;
    }

    /**
     * Wrap a value. Also the unit of the monad, so {@code Identity::of} can be passed wherever an
     * {@link AnyM.Pure} is needed.
     *
     * @param value the value, which must not be null
     * @param <T>   the type of the value
     * @return an Identity containing {@code value}
     */
    public static <T> Identity<T> of(final T value) {
        return new Identity<>(requireNonNull(value, "value must not be null"));
    }

    /**
     * @return the wrapped value
     */
    public T get() {
        return value;
    }

    @Override
    public <U> Identity<U> unit(final U value) {
        return of(value);
    }

    @Override
    public <U> Identity<U> flatMap(final Function<? super T, ? extends AnyM<Witness, U>> f) {
        requireNonNull(f, "f must not be null");
        return narrow(f.apply(value));
    }

    @Override
    public <U> Identity<U> map(final Function<? super T, ? extends U> f) {
        return narrow(AnyM.super.map(f));
    }

    @Override
    public <U> Identity<U> ap(final AnyM<Witness, ? extends Function<? super T, ? extends U>> mf) {
        return narrow(AnyM.super.ap(mf));
    }

    @Override
    public <U, R> Identity<R> zipWith(final AnyM<Witness, U> other, final BiFunction<? super T, ? super U, ? extends R> f) {
        return narrow(AnyM.super.zipWith(other, f));
    }

    /**
     * Recover the concrete type of an Identity viewed as an {@link AnyM}. Safe because only Identity uses
     * {@link Witness}.
     *
     * @param m   an Identity viewed as an AnyM
     * @param <T> the contained type
     * @return the same Identity
     */
    public static <T> Identity<T> narrow(final AnyM<Witness, T> m) {
        return (Identity<T>) requireNonNull(m, "m must not be null");
    }

    @Override
    public boolean equals(final Object o) {
        return this == o || o instanceof Identity && value.equals(((Identity<?>) o).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public java.lang.String toString() {
        return "Identity(" + value + ")";
    }
}
