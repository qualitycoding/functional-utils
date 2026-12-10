package uk.co.qualitycode.utils.functional.primitive.integer;

public interface IntIterator {
    boolean hasNext();

    int next();

    void remove();
}

final class IntIteratorImpl implements IntIterator {
    private final int[] backingStore;
    private int position;

    public IntIteratorImpl(final int[] array) {
        backingStore = array;
        position = 0;
    }

    public boolean hasNext() {
        return position < backingStore.length;
    }

    public int next() {
        return backingStore[position++];
    }

    public void remove() {
        throw new UnsupportedOperationException();
    }
}
