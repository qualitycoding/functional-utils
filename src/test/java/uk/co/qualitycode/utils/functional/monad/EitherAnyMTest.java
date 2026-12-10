package uk.co.qualitycode.utils.functional.monad;

import java.util.function.Function;
import java.util.stream.Stream;

class EitherAnyMTest extends ShortCircuitingAnyMContractTest<Either.Witness<java.lang.String>> {
    @Override
    protected <T> AnyM<Either.Witness<java.lang.String>, T> pure(final T value) {
        return Either.right(value);
    }

    @Override
    protected Stream<AnyM<Either.Witness<java.lang.String>, Integer>> shapes() {
        return Stream.of(Either.right(3), Either.left("left"));
    }

    @Override
    protected AnyM<Either.Witness<java.lang.String>, Integer> shortCircuiting() {
        return Either.left("short-circuit");
    }

    @Override
    protected Function<Integer, AnyM<Either.Witness<java.lang.String>, Integer>> f() {
        return i -> i > 0 ? Either.right(2 * i) : Either.left("not positive: " + i);
    }
}
