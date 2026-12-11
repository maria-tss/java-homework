package generics;

import java.util.Objects;

public final class ArrayUtils {
    private ArrayUtils() {
    }

    public static <T> int findFirst(T[] array, T element) {
        if (array == null) {
            return -1;
        }
        for (int i = 0; i < array.length; i++) {
            if (Objects.equals(array[i], element)) {
                return i;
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        final String[] names = {"Alice", "Bob", "Charlie"};
        final int index = findFirst(names, "Bob");
        System.out.println(index);
    }
}
