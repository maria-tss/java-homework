package collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class StudentTest {

    @Test
    void acceptsGradeBounds() {
        assertEquals(0.0, new Student(1, "Анна", 0.0).grade());
        assertEquals(10.0, new Student(2, "Олег", 10.0).grade());
    }

    @Test
    void rejectsInvalidIdentifiersAndNames() {
        assertThrows(IllegalArgumentException.class, () -> new Student(0, "Анна", 5.0));
        assertThrows(IllegalArgumentException.class, () -> new Student(-1, "Анна", 5.0));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, null, 5.0));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, "", 5.0));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, "  ", 5.0));
    }

    @Test
    void rejectsInvalidGrades() {
        for (double grade : new double[] {-0.1, 10.1, Double.NaN, Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> new Student(1, "Анна", grade));
        }
    }

    @Test
    void hasValueEqualityAndConsistentHashCode() {
        Student student = new Student(10, "Анна", 8.0);
        Student same = new Student(10, "Анна", 8.0);
        assertEquals(student, same);
        assertEquals(student.hashCode(), same.hashCode());
        assertNotEquals(student, new Student(10, "Анна", 9.0));
    }
}
