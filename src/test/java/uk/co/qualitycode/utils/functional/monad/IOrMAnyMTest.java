package uk.co.qualitycode.utils.functional.monad;

import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Stream;

class IOrMAnyMTest extends ShortCircuitingAnyMContractTest<IOrM.Witness<java.lang.String>> {
    private static final BinaryOperator<java.lang.String> CONCAT = java.lang.String::concat;

    @Override
    protected <T> AnyM<IOrM.Witness<java.lang.String>, T> pure(final T value) {
        return IOrM.right(CONCAT, value);
    }

    @Override
    protected Stream<AnyM<IOrM.Witness<java.lang.String>, Integer>> shapes() {
        return Stream.of(IOrM.right(CONCAT, 3), IOrM.left(CONCAT, "left"), IOrM.both(CONCAT, "warning", 3));
    }

    @Override
    protected AnyM<IOrM.Witness<java.lang.String>, Integer> shortCircuiting() {
        return IOrM.left(CONCAT, "short-circuit");
    }

    @Override
    protected Function<Integer, AnyM<IOrM.Witness<java.lang.String>, Integer>> f() {
        return i -> i > 0 ? IOrM.right(CONCAT, 2 * i) : IOrM.left(CONCAT, "not positive: " + i);
    }
}
