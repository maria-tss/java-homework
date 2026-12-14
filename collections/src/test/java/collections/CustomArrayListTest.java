package collections;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class CustomArrayListTest {
    @Test
    void newListIsEmpty() {
        CustomList<String> list = new CustomArrayList<>();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
    }

    @Test
    void addingElementsPreservesOrder() {
        CustomList<String> list = new CustomArrayList<>();
        list.add("first");
        assertFalse(list.isEmpty());
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));
        list.add("second");
        list.add("third");
        assertEquals(3, list.size());
        assertIterableEquals(List.of("first", "second", "third"), list);
    }

    @Test
    void growthPreservesEveryElement() {
        CustomList<Integer> list = new CustomArrayList<>();
        for (int i = 0; i < 40; i++) {
            list.add(i);
        }
        assertEquals(40, list.size());
        for (int i = 0; i < list.size(); i++) {
            assertEquals(Integer.valueOf(i), list.get(i));
        }
    }

    @Test
    void getReadsFirstMiddleAndLast() {
        CustomList<String> list = sample();
        assertEquals("A", list.get(0));
        assertEquals("C", list.get(2));
        assertEquals("E", list.get(4));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 5})
    void invalidIndicesAreRejected(int index) {
        CustomList<String> list = sample();
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(index));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(index));
        assertEquals(5, list.size());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 2, 4})
    void removeReturnsElementAndPreservesRemainingOrder(int index) {
        CustomList<String> list = sample();
        List<String> expected = new ArrayList<>(List.of("A", "B", "C", "D", "E"));
        assertEquals(expected.remove(index), list.remove(index));
        assertEquals(4, list.size());
        assertIterableEquals(expected, list);
        list.add("F");
        assertEquals("F", list.get(4));
    }

    @Test
    void nullCannotBeAdded() {
        CustomList<String> list = new CustomArrayList<>();
        assertThrows(NullPointerException.class, () -> list.add(null));
        assertTrue(list.isEmpty());
    }

    @Test
    void iteratesInIndexOrder() {
        List<String> observed = new ArrayList<>();
        for (String value : sample()) {
            observed.add(value);
        }
        assertEquals(List.of("A", "B", "C", "D", "E"), observed);
    }

    @Test
    void exhaustedIteratorThrows() {
        CustomList<Integer> list = new CustomArrayList<>();
        Iterator<Integer> emptyIterator = list.iterator();
        assertFalse(emptyIterator.hasNext());
        assertThrows(NoSuchElementException.class, emptyIterator::next);

        list.add(42);
        Iterator<Integer> iterator = list.iterator();
        assertTrue(iterator.hasNext());
        assertEquals(Integer.valueOf(42), iterator.next());
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    private static CustomList<String> sample() {
        CustomList<String> result = new CustomArrayList<>();
        for (String value : List.of("A", "B", "C", "D", "E")) {
            result.add(value);
        }
        return result;
    }
}
