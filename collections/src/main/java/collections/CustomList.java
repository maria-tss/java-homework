package collections;

/**
 * An ordered, iterable collection whose elements are accessed by index.
 *
 * @param <E> element type
 */
public interface CustomList<E> extends Iterable<E> {
    /**
     * Appends an element to the end of the list.
     *
     * @param element the element to append
     * @throws NullPointerException if the element is null
     */
    void add(E element);

    /**
     * Returns the element at the given index.
     *
     * @param index zero-based index
     * @return the element at that index
     * @throws IndexOutOfBoundsException if the index is negative or at least the size
     */
    E get(int index);

    /**
     * Removes the element at the given index and shifts later elements left.
     *
     * @param index zero-based index
     * @return the removed element
     * @throws IndexOutOfBoundsException if the index is negative or at least the size
     */
    E remove(int index);

    /**
     * Returns the number of elements currently stored.
     *
     * @return the current size
     */
    int size();

    /**
     * Checks whether there are any stored elements.
     *
     * @return true if the list has no elements
     */
    boolean isEmpty();
}
