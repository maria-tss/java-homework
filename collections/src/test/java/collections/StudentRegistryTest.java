package collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class StudentRegistryTest {

    private final Student anna = new Student(5, "Анна", 6.0);
    private final Student ivan = new Student(2, "Иван", 8.0);
    private final Student boris = new Student(8, "Борис", 10.0);
    private final List<Student> students = List.of(anna, ivan, boris);

    @Test
    void createsIndexedMapsWithRequiredOrder() {
        HashMap<Integer, Student> byId = StudentRegistry.createHashMap(students);
        TreeMap<Integer, Student> descending = StudentRegistry.createDescendingTreeMap(students);
        assertEquals(Map.of(2, ivan, 5, anna, 8, boris), byId);
        assertEquals(byId, descending);
        assertEquals(List.of(8, 5, 2), new ArrayList<>(descending.keySet()));
        Student repeatedId = new Student(anna.id(), "Другое имя", 7.0);
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistry.createHashMap(List.of(anna, repeatedId)));
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistry.createDescendingTreeMap(List.of(anna, repeatedId)));
    }

    @Test
    void includesBothGradeBoundsAndSupportsSingleGrade() {
        HashMap<Integer, Student> byId = StudentRegistry.createHashMap(students);
        List<Student> matches = StudentRegistry.findStudentsByGradeRange(byId, 6.0, 8.0);
        assertEquals(2, matches.size());
        assertEquals(new HashSet<>(List.of(anna, ivan)), new HashSet<>(matches));
        assertEquals(List.of(ivan), StudentRegistry.findStudentsByGradeRange(byId, 8.0, 8.0));
        assertTrue(StudentRegistry.findStudentsByGradeRange(byId, 0.0, 5.0).isEmpty());
    }

    @Test
    void returnsNewMutableGradeResultEvenForEmptyInput() {
        Map<Integer, Student> empty = Map.of();
        List<Student> result = StudentRegistry.findStudentsByGradeRange(empty, 0.0, 10.0);
        assertInstanceOf(ArrayList.class, result);
        assertTrue(result.isEmpty());
        result.add(anna);
        assertTrue(empty.isEmpty());
        assertTrue(StudentRegistry.findStudentsByGradeRange(empty, 0.0, 10.0).isEmpty());
    }

    @Test
    void rejectsInvalidGradeRanges() {
        Map<Integer, Student> byId = StudentRegistry.createHashMap(students);
        for (double[] bounds : new double[][] {{8.0, 7.0}, {-0.1, 8.0}, {0.0, 10.1},
                {Double.NaN, 8.0}, {0.0, Double.NaN}, {0.0, Double.POSITIVE_INFINITY}}) {
            assertThrows(IllegalArgumentException.class, () ->
                    StudentRegistry.findStudentsByGradeRange(byId, bounds[0], bounds[1]));
        }
    }

    @Test
    void returnsTopInDescendingOrderAndPreservesInput() {
        NavigableMap<Integer, Student> descending = StudentRegistry.createDescendingTreeMap(students);
        assertEquals(List.of(boris, anna), StudentRegistry.getTopNStudentsById(descending, 2));
        List<Student> all = StudentRegistry.getTopNStudentsById(descending, 20);
        assertEquals(List.of(boris, anna, ivan), all);
        assertInstanceOf(ArrayList.class, all);
        all.clear();
        assertEquals(List.of(8, 5, 2), new ArrayList<>(descending.keySet()));
    }

    @Test
    void handlesZeroEmptyMapAndInvalidLimit() {
        NavigableMap<Integer, Student> descending = StudentRegistry.createDescendingTreeMap(students);
        assertTrue(StudentRegistry.getTopNStudentsById(descending, 0).isEmpty());
        List<Student> empty = StudentRegistry.getTopNStudentsById(
                StudentRegistry.createDescendingTreeMap(List.of()), 2);
        assertInstanceOf(ArrayList.class, empty);
        assertTrue(empty.isEmpty());
        empty.add(ivan);
        assertThrows(IllegalArgumentException.class, () -> StudentRegistry.getTopNStudentsById(descending, -1));
    }
}
