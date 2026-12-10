package uk.co.qualitycode.utils.functional.monad;

import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Function;

import static java.util.Objects.requireNonNull;

/**
 * The {@link AnyM} view of {@link IOr}: a value that is a left, a right, or both.
 * <p>
 * A right is a success and a left is a warning or failure, as in Either, but "both" is a success that carries a
 * warning. {@code flatMap} continues on the right, and when the step that was bound also produces a left, the two
 * lefts are merged with a combining function: this is why IOr cannot be an {@link AnyM} on its own, and why each
 * IOrM carries the {@link BinaryOperator} that combines lefts (a semigroup). For the monad laws to hold, the
 * operator must be associative, as list concatenation, string concatenation and set union are.
 * <ul>
 *     <li>left: stops, as a failure, and so is returned unchanged;</li>
 *     <li>right: continues with the bound function;</li>
 *     <li>both: continues with the bound function, keeping the left, which is combined (this left first) with
 *     any left the function produces.</li>
 * </ul>
 * The left type is fixed by the witness, so {@code IOrM<L, R>} is an {@code AnyM<IOrM.Witness<L>, R>}. The combining
 * function of the receiver is used for the whole of a {@code flatMap}; the one carried by the function's result is
 * ignored.
 *
 * @param <L> the type of the left value
 * @param <R> the type of the right value
 */
public final class IOrM<L, R> implements AnyM<IOrM.Witness<L>, R> {
    /**
     * Identifies IOrM, for a given left type, as an {@link AnyM}.
     *
     * @param <L> the type of the left value
     */
    public static final class Witness<L> {
        private Witness() {
        }
    }

    private final IOr<L, R> ior;
    private final BinaryOperator<L> combine;

    private IOrM(final IOr<L, R> ior, final BinaryOperator<L> combine) {
        this.ior = ior;
        this.combine = combine;
    }

    public static <L, R> IOrM<L, R> of(final BinaryOperator<L> combine, final IOr<L, R> ior) {
        return new IOrM<>(requireNonNull(ior, "ior must not be null"), requireNonNull(combine, "combine must not be null"));
    }

    public static <L, R> IOrM<L, R> left(final BinaryOperator<L> combine, final L left) {
        return of(combine, IOr.left(left));
    }

    public static <L, R> IOrM<L, R> right(final BinaryOperator<L> combine, final R right) {
        return of(combine, IOr.right(right));
    }

    public static <L, R> IOrM<L, R> both(final BinaryOperator<L> combine, final L left, final R right) {
        return of(combine, IOr.both(left, right));
    }

    /**
     * The unit of the monad for a given way of combining lefts, for code that has no instance to call
     * {@link #unit} on, such as {@link AnyM#sequence}.
     *
     * @param combine how to combine two left values
     * @param <L>     the type of the left value
     * @return a function wrapping a value as a right
     */
    public static <L> AnyM.Pure<Witness<L>> pure(final BinaryOperator<L> combine) {
        requireNonNull(combine, "combine must not be null");
        return new AnyM.Pure<Witness<L>>() {
            @Override
            public <T> AnyM<Witness<L>, T> of(final T value) {
                return right(combine, value);
            }
        };
    }

    /**
     * @return the underlying IOr, without the combining function
     */
    public IOr<L, R> toIOr() {
        return ior;
    }

    /**
     * Reduce this IOrM to a single value, handling each of its three shapes.
     *
     * @see IOr#fold(Function, Function, BiFunction)
     */
    public <X> X fold(final Function<? super L, ? extends X> ifLeft,
                      final Function<? super R, ? extends X> ifRight,
                      final BiFunction<? super L, ? super R, ? extends X> ifBoth) {
        return ior.fold(ifLeft, ifRight, ifBoth);
    }

    public boolean hasLeft() {
        return ior.hasLeft();
    }

    public boolean hasValue() {
        return ior.hasValue();
    }

    public boolean hasBoth() {
        return ior.hasBoth();
    }

    @Override
    public <U> IOrM<L, U> unit(final U value) {
        return right(combine, value);
    }

    @Override
    public <U> IOrM<L, U> flatMap(final Function<? super R, ? extends AnyM<Witness<L>, U>> f) {
        requireNonNull(f, "f must not be null");
        return ior.<IOrM<L, U>>fold(
                l -> IOrM.<L, U>left(combine, l),
                r -> narrow(f.apply(r)),
                (l, r) -> prependLeft(l, narrow(f.apply(r))));
    }

    /**
     * The result of continuing after a step that had a left: that left, combined with whatever the next step adds.
     */
    private <U> IOrM<L, U> prependLeft(final L earlier, final IOrM<L, U> next) {
        return next.ior.<IOrM<L, U>>fold(
                later -> IOrM.<L, U>left(combine, combine.apply(earlier, later)),
                value -> IOrM.<L, U>both(combine, earlier, value),
                (later, value) -> IOrM.<L, U>both(combine, combine.apply(earlier, later), value));
    }

    @Override
    public <U> IOrM<L, U> map(final Function<? super R, ? extends U> f) {
        return narrow(AnyM.super.map(f));
    }

    @Override
    public <U> IOrM<L, U> ap(final AnyM<Witness<L>, ? extends Function<? super R, ? extends U>> mf) {
        return narrow(AnyM.super.ap(mf));
    }

    /**
     * {@inheritDoc}
     * <p>
     * Unlike Either, lefts accumulate: if both sides carry a left, the result carries them combined, this side's
     * first.
     */
    @Override
    public <U, V> IOrM<L, V> zipWith(final AnyM<Witness<L>, U> other, final BiFunction<? super R, ? super U, ? extends V> f) {
        return narrow(AnyM.super.zipWith(other, f));
    }

    /**
     * Recover the concrete type of an IOrM viewed as an {@link AnyM}. Safe because only IOrM uses
     * {@link Witness}.
     *
     * @param m   an IOrM viewed as an AnyM
     * @param <L> the left type
     * @param <R> the right type
     * @return the same IOrM
     */
    public static <L, R> IOrM<L, R> narrow(final AnyM<Witness<L>, R> m) {
        return (IOrM<L, R>) requireNonNull(m, "m must not be null");
    }

    /**
     * Two IOrMs are equal when their IOrs are equal; the combining function, which cannot be compared, is ignored.
     */
    @Override
    public boolean equals(final Object o) {
        return this == o || o instanceof IOrM && ior.equals(((IOrM<?, ?>) o).ior);
    }

    @Override
    public int hashCode() {
        return ior.hashCode();
    }

    @Override
    public java.lang.String toString() {
        return ior.<java.lang.String>fold(l -> "Left(" + l + ")", r -> "Right(" + r + ")", (l, r) -> "Both(" + l + ", " + r + ")");
    }
}
