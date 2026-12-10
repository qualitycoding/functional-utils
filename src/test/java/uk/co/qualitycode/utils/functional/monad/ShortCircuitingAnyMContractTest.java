package uk.co.qualitycode.utils.functional.monad;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

/**
 * The contract for an {@link AnyM} that can be empty or failed, such as Option or Either: that shape must stop
 * the computation. A monad with no such shape, such as Identity, extends {@link AnyMContractTest} directly.
 *
 * @param <W> the witness of the monad under test
 */
abstract class ShortCircuitingAnyMContractTest<W> extends AnyMContractTest<W> {
    /**
     * @return the "empty" or "failed" shape, which must short-circuit
     */
    protected abstract AnyM<W, Integer> shortCircuiting();

    @Test
    void zipWithShortCircuitsOnEitherSide() {
        assertEquivalent(shortCircuiting().zipWith(pure(3), Integer::sum), shortCircuiting());
        assertEquivalent(pure(2).zipWith(shortCircuiting(), Integer::sum), shortCircuiting());
    }

    @Test
    void sequenceShortCircuits() {
        assertEquivalent(AnyM.sequence(this::pure, Arrays.asList(pure(1), shortCircuiting(), pure(3))), shortCircuiting());
    }
}
