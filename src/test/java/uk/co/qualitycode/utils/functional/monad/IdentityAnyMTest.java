package uk.co.qualitycode.utils.functional.monad;

import java.util.function.Function;
import java.util.stream.Stream;

class IdentityAnyMTest extends AnyMContractTest<Identity.Witness> {
    @Override
    protected <T> AnyM<Identity.Witness, T> pure(final T value) {
        return Identity.of(value);
    }

    @Override
    protected Stream<AnyM<Identity.Witness, Integer>> shapes() {
        return Stream.of(Identity.of(3), Identity.of(0), Identity.of(-7));
    }

    @Override
    protected Function<Integer, AnyM<Identity.Witness, Integer>> f() {
        return i -> Identity.of(2 * i);
    }
}
