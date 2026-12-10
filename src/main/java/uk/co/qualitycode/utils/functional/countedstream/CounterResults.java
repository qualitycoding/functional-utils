package uk.co.qualitycode.utils.functional.countedstream;

import io.vavr.Tuple2;
import io.vavr.collection.List;

public interface CounterResults<T, U> {
    Tuple2<List<T>, List<U>> get();

    List<T> getCollection();

    List<U> getResults();
}
