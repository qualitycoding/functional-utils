package uk.co.qualitycode.utils.functional.monad;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

import static java.util.Objects.requireNonNull;

/**
 * Either is a facade over the Vavr Either that is an {@link AnyM}: a value that is either a {@code Left}, usually
 * an error, or a {@code Right}. It is right-biased, so {@code map} and {@code flatMap} act on the right value and
 * a left value short-circuits, carrying the first failure through.
 * <p>
 * The left type is fixed by the witness, which is how a type with two parameters becomes a monad in its right-hand
 * parameter: {@code Either<L, R>} is an {@code AnyM<Either.Witness<L>, R>}.
 *
 * @param <L> the type of the left value
 * @param <R> the type of the right value
 */
public final class Either<L, R> implements AnyM<Either.Witness<L>, R> {
    /**
     * Identifies Either, for a given left type, as an {@link AnyM}.
     *
     * @param <L> the type of the left value
     */
    public static final class Witness<L> {
        private Witness() {
        }
    }

    private final io.vavr.control.Either<L, R> either;

    private Either(final io.vavr.control.Either<L, R> either) {
        this.either = either;
    }

    public static <L, R> Either<L, R> left(final L left) {
        return new Either<>(io.vavr.control.Either.left(requireNonNull(left, "left must not be null")));
    }

    public static <L, R> Either<L, R> right(final R right) {
        return new Either<>(io.vavr.control.Either.right(requireNonNull(right, "right must not be null")));
    }

    public static <L, R> Either<L, R> of(final io.vavr.control.Either<L, R> either) {
        return new Either<>(requireNonNull(either, "either must not be null"));
    }

    /**
     * A natural transformation from {@link Option}, the way to move between monads, since {@code flatMap} cannot.
     *
     * @param option the Option to convert
     * @param ifNone the left value to use when the Option is empty
     * @param <L>    the type of the left value
     * @param <R>    the type of the right value
     * @return a right containing the Option's value, or a left containing {@code ifNone}
     */
    public static <L, R> Either<L, R> fromOption(final Option<R> option, final L ifNone) {
        requireNonNull(option, "option must not be null");
        return option.map(Either::<L, R>right).getOrElse(() -> left(ifNone));
    }

    public boolean isLeft() {
        return either.isLeft();
    }

    public boolean isRight() {
        return either.isRight();
    }

    /**
     * @return the right value
     * @throws java.util.NoSuchElementException if this is a left
     */
    public R get() {
        return either.get();
    }

    /**
     * @return the left value
     * @throws java.util.NoSuchElementException if this is a right
     */
    public L getLeft() {
        return either.getLeft();
    }

    public R getOrElse(final R other) {
        return either.getOrElse(other);
    }

    public R getOrElse(final Supplier<? extends R> supplier) {
        requireNonNull(supplier, "supplier must not be null");
        return either.getOrElse(supplier);
    }

    /**
     * Reduce this Either to a single value. Unlike {@link #get()} and {@link #getLeft()} this never throws.
     *
     * @param ifLeft  applied when this is a left
     * @param ifRight applied when this is a right
     * @param <X>     the type of the result
     * @return the result of whichever function matches this Either
     */
    public <X> X fold(final Function<? super L, ? extends X> ifLeft, final Function<? super R, ? extends X> ifRight) {
        requireNonNull(ifLeft, "ifLeft must not be null");
        requireNonNull(ifRight, "ifRight must not be null");
        return either.fold(ifLeft, ifRight);
    }

    /**
     * Transform the left value, leaving a right untouched.
     */
    public <LL> Either<LL, R> mapLeft(final Function<? super L, ? extends LL> f) {
        requireNonNull(f, "f must not be null");
        return this.<Either<LL, R>>fold(l -> left(f.apply(l)), Either::right);
    }

    public Either<R, L> swap() {
        return this.<Either<R, L>>fold(Either::right, Either::left);
    }

    /**
     * A natural transformation to {@link Option}: a left becomes none, discarding the reason.
     */
    public Option<R> toOption() {
        return this.<Option<R>>fold(l -> Option.none(), Option::of);
    }

    public io.vavr.control.Either<L, R> toVavrEither() {
        return either;
    }

    @Override
    public <U> Either<L, U> unit(final U value) {
        return right(value);
    }

    @Override
    public <U> Either<L, U> flatMap(final Function<? super R, ? extends AnyM<Witness<L>, U>> f) {
        requireNonNull(f, "f must not be null");
        return this.<Either<L, U>>fold(Either::left, r -> narrow(f.apply(r)));
    }

    @Override
    public <U> Either<L, U> map(final Function<? super R, ? extends U> f) {
        return narrow(AnyM.super.map(f));
    }

    @Override
    public <U> Either<L, U> ap(final AnyM<Witness<L>, ? extends Function<? super R, ? extends U>> mf) {
        return narrow(AnyM.super.ap(mf));
    }

    @Override
    public <U, V> Either<L, V> zipWith(final AnyM<Witness<L>, U> other, final BiFunction<? super R, ? super U, ? extends V> f) {
        return narrow(AnyM.super.zipWith(other, f));
    }

    /**
     * Recover the concrete type of an Either viewed as an {@link AnyM}. Safe because only Either uses
     * {@link Witness}.
     *
     * @param m   an Either viewed as an AnyM
     * @param <L> the left type
     * @param <R> the right type
     * @return the same Either
     */
    public static <L, R> Either<L, R> narrow(final AnyM<Witness<L>, R> m) {
        return (Either<L, R>) requireNonNull(m, "m must not be null");
    }

    @Override
    public boolean equals(final Object o) {
        return this == o || o instanceof Either && either.equals(((Either<?, ?>) o).either);
    }

    @Override
    public int hashCode() {
        return either.hashCode();
    }

    @Override
    public java.lang.String toString() {
        return either.toString();
    }
}
