package collections;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * A dynamic array that stores non-null elements in insertion order.
 *
 * @param <E> element type
 */
public class CustomArrayList<E> implements CustomList<E> {
    private static final int DEFAULT_CAPACITY = 10;
    private Object[] elements;
    private int size;

    /** Creates an empty list with capacity for ten elements. */
    public CustomArrayList() {
        elements = new Object[DEFAULT_CAPACITY];
    }

    /** {@inheritDoc} */
    @Override
    public void add(E element) {
        Objects.requireNonNull(element, "element");
        if (size == elements.length) {
            long capacity = (long) elements.length + elements.length / 2;
            if (capacity > Integer.MAX_VALUE) {
                if (size == Integer.MAX_VALUE) {
                    throw new OutOfMemoryError("List capacity exhausted");
                }
                capacity = Integer.MAX_VALUE;
            }
            elements = Arrays.copyOf(elements, (int) capacity);
        }
        elements[size++] = element;
    }

    /** {@inheritDoc} */
    @Override
    public E get(int index) {
        Objects.checkIndex(index, size);
        return elementAt(index);
    }

    /** {@inheritDoc} */
    @Override
    public E remove(int index) {
        Objects.checkIndex(index, size);
        E removed = elementAt(index);
        int tailLength = size - index - 1;
        if (tailLength > 0) {
            System.arraycopy(elements, index + 1, elements, index, tailLength);
        }
        elements[--size] = null;
        return removed;
    }

    /** {@inheritDoc} */
    @Override
    public int size() {
        return size;
    }

    /** {@inheritDoc} */
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Iterates in index order; removing elements through this iterator is unsupported.
     *
     * @return an iterator whose next method throws NoSuchElementException after exhaustion
     */
    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private int cursor;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override
            public E next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return elementAt(cursor++);
            }
        };
    }

    @SuppressWarnings("unchecked")
    private E elementAt(int index) {
        return (E) elements[index];
    }
}
