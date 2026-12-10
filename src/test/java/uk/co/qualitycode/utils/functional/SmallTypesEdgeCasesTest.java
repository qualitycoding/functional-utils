package uk.co.qualitycode.utils.functional;

import org.junit.jupiter.api.Test;
import uk.co.qualitycode.utils.functional.function.UnaryFunction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class SmallTypesEdgeCasesTest {
    private final Iterable<Integer> unsized = () -> Arrays.asList(1, 2, 3, 4).iterator();

    @Test
    void anArrayIterableRefusesToReadPastItsEnd() {
        final Iterator<java.lang.String> iterator = ArrayIterable.create(new java.lang.String[]{"a"}).iterator();
        iterator.next();

        assertThatExceptionOfType(NoSuchElementException.class)
                .isThrownBy(iterator::next)
                .withMessage("ArrayIterable: cannot seek beyond the end of the array");
    }

    @Test
    void anArrayIterableRefusesRemove() {
        final Iterator<java.lang.String> iterator = ArrayIterable.create(new java.lang.String[]{"a"}).iterator();

        assertThatExceptionOfType(UnsupportedOperationException.class)
                .isThrownBy(iterator::remove)
                .withMessage("remove is not permitted in ArrayIterable");
    }

    @Test
    void listsAreEqualWhenTheirElementsAre() {
        final LispList.List<Integer> list = LispList.cons(1, LispList.cons(2, LispList.nil()));

        assertThat(list).isEqualTo(LispList.cons(1, LispList.cons(2, LispList.nil())));
    }

    @Test
    void listsDifferByElementByLengthAndByType() {
        final LispList.List<Integer> list = LispList.cons(1, LispList.cons(2, LispList.nil()));

        assertThat(list).isNotEqualTo(LispList.cons(1, LispList.cons(3, LispList.nil())));
        assertThat(list).isNotEqualTo(LispList.cons(1, LispList.nil()));
        assertThat(LispList.cons(1, LispList.nil())).isNotEqualTo(list);
        assertThat(list).isNotEqualTo("(1, 2)");
        assertThat(list).isNotEqualTo(LispList.<Integer>nil());
    }

    @Test
    void theEmptyListEqualsAnyEmptyListAndNothingElse() {
        final LispList.List<Integer> nil = LispList.nil();

        assertThat(nil).isEqualTo(LispList.<Integer>nil());
        assertThat(nil).isNotEqualTo(LispList.cons(1, LispList.nil()));
        assertThat(nil).isNotEqualTo("()");
    }

    private static java.util.function.Predicate<Integer> is(final int expected) {
        return actual -> actual == expected;
    }

    private static Function<Integer, java.lang.String> say(final java.lang.String word) {
        return actual -> word;
    }

    @Test
    void matchersOfEveryArityPickTheFirstMatchingCase() {
        final Function<Integer, java.lang.String> otherwise = say("other");

        assertThat(Matching.findMatch(3).from(Matching.matchers(
                Matching.matcher(is(1), say("one")), Matching.matcher(is(2), say("two")), Matching.matcher(is(3), say("three"))))
                .orElse(otherwise)).isEqualTo("three");
        assertThat(Matching.findMatch(4).from(Matching.matchers(
                Matching.matcher(is(1), say("one")), Matching.matcher(is(2), say("two")), Matching.matcher(is(3), say("three")),
                Matching.matcher(is(4), say("four"))))
                .orElse(otherwise)).isEqualTo("four");
        assertThat(Matching.findMatch(5).from(Matching.matchers(
                Matching.matcher(is(1), say("one")), Matching.matcher(is(2), say("two")), Matching.matcher(is(3), say("three")),
                Matching.matcher(is(4), say("four")), Matching.matcher(is(5), say("five"))))
                .orElse(otherwise)).isEqualTo("five");
        assertThat(Matching.findMatch(9).from(Matching.matchers(
                Matching.matcher(is(1), say("one")), Matching.matcher(is(2), say("two")), Matching.matcher(is(3), say("three")),
                Matching.matcher(is(4), say("four")), Matching.matcher(is(5), say("five"))))
                .orElse(otherwise)).isEqualTo("other");
    }

    @Test
    void aListGeneratorFiltersIntoAnUnmodifiableList() {
        final GenericCollections.Generator<Integer> generator = GenericCollections.createArrayListGenerator();

        final Iterable<Integer> evens = GenericCollections.filter(i -> i % 2 == 0, generator, Arrays.asList(1, 2, 3, 4, 2));

        assertThat(evens).isEqualTo(Arrays.asList(2, 4, 2));
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(() -> ((Collection<Integer>) evens).add(6));
    }

    @Test
    void aSetGeneratorFiltersIntoAnUnmodifiableSet() {
        final GenericCollections.Generator<Integer> generator = GenericCollections.createHashSetGenerator();

        final Iterable<Integer> evens = GenericCollections.filter(i -> i % 2 == 0, generator, Arrays.asList(1, 2, 3, 4, 2));

        assertThat(evens).isEqualTo(new java.util.HashSet<>(Arrays.asList(2, 4)));
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(() -> ((Collection<Integer>) evens).add(6));
    }

    @Test
    void generatorsStartWithAnEmptyContainer() {
        final GenericCollections.Generator<Integer> list = GenericCollections.createArrayListGenerator();
        final GenericCollections.Generator<Integer> set = GenericCollections.createHashSetGenerator();

        assertThat(list.initialiseEmptyContainer()).isEmpty();
        assertThat(set.initialiseEmptyContainer()).isEmpty();
    }

    @Test
    void mapAndFilterInTermsOfFoldWorkOnCollectionsAndOnOtherIterables() {
        final Function<Integer, java.lang.String> text = i -> "n" + i;

        assertThat(InTermsOfFold.map(text, Arrays.asList(1, 2))).isEqualTo(Arrays.asList("n1", "n2"));
        assertThat(InTermsOfFold.map(text, unsized)).isEqualTo(Arrays.asList("n1", "n2", "n3", "n4"));
        assertThat(InTermsOfFold.filter((Integer i) -> i > 2, Arrays.asList(1, 2, 3, 4))).isEqualTo(Arrays.asList(3, 4));
        assertThat(InTermsOfFold.filter((Integer i) -> i > 2, unsized)).isEqualTo(Arrays.asList(3, 4));
    }

    @Test
    void initInTermsOfFoldCallsTheGeneratorWithOneBasedPositions() {
        final List<java.lang.String> generated = InTermsOfFold.init(i -> "p" + i, 3);

        assertThat(generated).isEqualTo(Arrays.asList("p1", "p2", "p3"));
    }

    @Test
    void theAliasHoldersCanBeExtendedWithinThePackage() {
        assertThat(new InTermsOfFold() {
        }).isInstanceOf(InTermsOfFold.class);
        assertThat(new Matching() {
        }).isInstanceOf(Matching.class);
        assertThat(new Recursive() {
        }).isInstanceOf(Recursive.class);
        assertThat(new SetOperations() {
        }).isInstanceOf(SetOperations.class);
    }

    @Test
    void theFlatMapConvertersCanBeCreatedWithinThePackage() {
        assertThat(new FlatMapConversions.ConvertFlatMapVavrOptionToFlatMapOptional()).isInstanceOf(FlatMapConversions.ConvertFlatMapVavrOptionToFlatMapOptional.class);
        assertThat(new FlatMapConversions.ConvertFlatMapOptionalToFlatMapVavrOption()).isInstanceOf(FlatMapConversions.ConvertFlatMapOptionalToFlatMapVavrOption.class);
        assertThat(new FlatMapConversions.ConvertFlatMapOptionalToFlatMapOption()).isInstanceOf(FlatMapConversions.ConvertFlatMapOptionalToFlatMapOption.class);
        assertThat(new FlatMapConversions.ConvertFlatMapVavrOptionToFlatMapOption()).isInstanceOf(FlatMapConversions.ConvertFlatMapVavrOptionToFlatMapOption.class);
    }

    @Test
    void anEarlyExitCarriesItsMessageAndCause() {
        final java.io.IOException cause = new java.io.IOException("disk");

        final EarlyExitException exit = new EarlyExitException("stopped", cause);

        assertThat(exit.getMessage()).isEqualTo("stopped");
        assertThat(exit.getCause()).isSameAs(cause);
    }

    @Test
    void aChoiceWithNoValueIsARuntimeException() {
        assertThat(new ChoiceNoValueAccessException()).isInstanceOf(RuntimeException.class);
    }

    @Test
    void delayingAFunctionDefersItsCallUntilTheSupplierIsUsed() {
        final List<Integer> calls = new ArrayList<>();
        final Supplier<Integer> delayed = UnaryFunction.delay((Integer i) -> {
            calls.add(i);
            return i * 2;
        }, 21);

        assertThat(calls).isEmpty();
        assertThat(delayed.get()).isEqualTo(42);
        assertThat(calls).isEqualTo(Arrays.asList(21));
    }

    @Test
    void optionalSettersApplyTheSetterOnlyWhenAValueIsPresent() {
        final Function<Counter, Function<Integer, Counter>> setValue = counter -> value -> new Counter(value);
        final Counter start = new Counter(0);

        assertThat(start.optionally(setValue, Optional.of(5)).value).isEqualTo(5);
        assertThat(start.optionally(setValue, Optional.<Integer>empty()).value).isEqualTo(0);
        assertThat(start.optionally(setValue, io.vavr.control.Option.of(7)).value).isEqualTo(7);
        assertThat(start.optionally(setValue, io.vavr.control.Option.<Integer>none()).value).isEqualTo(0);
    }

    @Test
    void anOptionalSetterBuilderIsItsOwnSelf() {
        final Counter counter = new Counter(3);

        assertThat(counter.self()).isSameAs(counter);
    }

    private static final class Counter implements WithOptionalSetter<Counter> {
        private final int value;

        private Counter(final int value) {
            this.value = value;
        }

        @Override
        public Counter self() {
            return this;
        }
    }
}
