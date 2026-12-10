package uk.co.qualitycode.utils.functional.countedstream;

import io.vavr.collection.List;
import uk.co.qualitycode.utils.functional.comparing.Comparator;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

public interface Counted<T> {
    List<T> toList();

    Stream<T> toStream();

    Counted<T> applyToCounter(Consumer<Integer> applyToSize);

    <U> BranchedCounter<T, U> sizeSatisfies(Comparator<Integer> predicate, Function<T, U> then);
}
