package uk.co.qualitycode.utils.functional.countedstream;

import io.vavr.Tuple;
import io.vavr.Tuple2;
import io.vavr.collection.List;
import uk.co.qualitycode.utils.functional.comparing.Comparator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Stream;

import static java.util.Objects.requireNonNull;

/**
 * Counts the elements of a stream so that what is done with them can depend on how many there are.
 *
 * @param <O> the type of the elements
 */
public final class SeqCounter<O> {
    private final Stream<O> str;

    private SeqCounter(final Stream<O> str) {
        this.str = str;
    }

    public static <T> SeqCounter<T> $(final Stream<T> str) {
        return of(str);
    }

    public static <T> SeqCounter<T> of(final Stream<T> str) {
        return new SeqCounter<>(requireNonNull(str, "stream must not be null"));
    }

    public static <O> Collector<O, java.util.List<O>, Counted<O>> toCountedSeq() {
        return new MyCollector<>();
    }

    private static final class MyCollector<O> implements Collector<O, java.util.List<O>, Counted<O>> {
        @Override
        public Supplier<java.util.List<O>> supplier() {
            return ArrayList::new;
        }

        @Override
        public BiConsumer<java.util.List<O>, O> accumulator() {
            return java.util.List::add;
        }

        @Override
        public BinaryOperator<java.util.List<O>> combiner() {
            return (l1, l2) -> {
                l1.addAll(l2);
                return l1;
            };
        }

        @Override
        public Function<java.util.List<O>, Counted<O>> finisher() {
            return list -> new CountedImpl<>(List.ofAll(list));
        }

        @Override
        public Set<Characteristics> characteristics() {
            return Collections.emptySet();
        }
    }

    public Counted<O> count() {
        return new CountedImpl<>(List.ofAll(str));
    }

    private static final class CountedImpl<T> implements Counted<T> {
        private final List<T> elements;

        private CountedImpl(final List<T> elements) {
            this.elements = elements;
        }

        @Override
        public List<T> toList() {
            return elements;
        }

        @Override
        public Stream<T> toStream() {
            return elements.toJavaStream();
        }

        @Override
        public Counted<T> applyToCounter(final Consumer<Integer> applyToSize) {
            requireNonNull(applyToSize, "consumer must not be null").accept(elements.size());
            return this;
        }

        @Override
        public <U> BranchedCounter<T, U> sizeSatisfies(final Comparator<Integer> comparator, final Function<T, U> thenClause) {
            return new BranchedCounterImpl<>(
                    requireNonNull(comparator, "comparator must not be null"),
                    requireNonNull(thenClause, "thenClause must not be null"),
                    elements);
        }
    }

    private static final class BranchedCounterImpl<T, U> implements BranchedCounter<T, U> {
        private final Comparator<Integer> comparator;
        private final Function<T, U> thenClause;
        private final List<T> originalCollection;

        private BranchedCounterImpl(final Comparator<Integer> comparator, final Function<T, U> thenClause, final List<T> originalCollection) {
            this.comparator = comparator;
            this.thenClause = thenClause;
            this.originalCollection = originalCollection;
        }

        @Override
        public CounterResults<T, U> orElse(final Function<T, U> elseClause) {
            requireNonNull(elseClause, "elseClause must not be null");
            final List<U> results = originalCollection.map(comparator.compareWith(originalCollection.size()) ? thenClause : elseClause);
            return new ResultsImpl<>(originalCollection, results);
        }
    }

    private static final class ResultsImpl<T, U> implements CounterResults<T, U> {
        private final List<T> collection;
        private final List<U> results;

        private ResultsImpl(final List<T> collection, final List<U> results) {
            this.collection = collection;
            this.results = results;
        }

        @Override
        public Tuple2<List<T>, List<U>> get() {
            return Tuple.of(collection, results);
        }

        @Override
        public List<T> getCollection() {
            return collection;
        }

        @Override
        public List<U> getResults() {
            return results;
        }
    }
}
