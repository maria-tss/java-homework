package collections;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.TreeMap;

/** Создание реестров и выборки студентов по оценкам и идентификаторам. */
public final class StudentRegistry {

    private StudentRegistry() {
    }

    /**
     * Создаёт реестр без определённого порядка обхода.
     *
     * @param students исходные записи
     * @return новая карта, в которой ключ равен идентификатору студента
     * @throws IllegalArgumentException если идентификатор повторяется
     * @throws NullPointerException если исходные записи или отдельный студент равны null
     */
    public static HashMap<Integer, Student> createHashMap(Iterable<Student> students) {
        return indexStudents(students, new HashMap<>());
    }

    /**
     * Создаёт реестр с сортировкой идентификаторов по убыванию.
     *
     * @param students исходные записи
     * @return новая карта с убывающим порядком ключей
     * @throws IllegalArgumentException если идентификатор повторяется
     * @throws NullPointerException если исходные записи или отдельный студент равны null
     */
    public static TreeMap<Integer, Student> createDescendingTreeMap(Iterable<Student> students) {
        return indexStudents(students, new TreeMap<>(Comparator.reverseOrder()));
    }

    /**
     * Выбирает студентов с оценками в замкнутом диапазоне. Порядок соответствует обходу
     * входной карты, которая не изменяется.
     *
     * @param students карта студентов
     * @param minGrade нижняя граница оценки
     * @param maxGrade верхняя граница оценки
     * @return новый изменяемый список подходящих студентов
     * @throws IllegalArgumentException если границы не лежат в диапазоне от 0 до 10
     *                                  или нижняя граница больше верхней
     * @throws NullPointerException если карта равна null
     */
    public static List<Student> findStudentsByGradeRange(
            Map<Integer, Student> students, double minGrade, double maxGrade) {
        Objects.requireNonNull(students, "Карта студентов не должна быть null");
        if (!Student.isValidGrade(minGrade) || !Student.isValidGrade(maxGrade)
                || minGrade > maxGrade) {
            throw new IllegalArgumentException("Недопустимый диапазон оценок");
        }
        List<Student> result = new ArrayList<>();
        for (Student student : students.values()) {
            if (student.grade() >= minGrade && student.grade() <= maxGrade) {
                result.add(student);
            }
        }
        return result;
    }

    /**
     * Возвращает первые записи из карты, уже отсортированной по убыванию ключей.
     * Входная карта не изменяется.
     *
     * @param students карта, упорядоченная по убыванию идентификаторов
     * @param n максимальное число студентов в результате
     * @return новый изменяемый список студентов с наибольшими идентификаторами
     * @throws IllegalArgumentException если n отрицательно
     * @throws NullPointerException если карта равна null
     */
    public static List<Student> getTopNStudentsById(NavigableMap<Integer, Student> students, int n) {
        Objects.requireNonNull(students, "Карта студентов не должна быть null");
        if (n < 0) {
            throw new IllegalArgumentException("Количество студентов не может быть отрицательным");
        }
        List<Student> result = new ArrayList<>(Math.min(n, students.size()));
        if (n == 0) {
            return result;
        }
        for (Student student : students.values()) {
            result.add(student);
            if (result.size() == n) {
                break;
            }
        }
        return result;
    }

    private static <M extends Map<Integer, Student>> M indexStudents(Iterable<Student> students, M result) {
        Objects.requireNonNull(students, "Исходные записи не должны быть null");
        for (Student student : students) {
            Objects.requireNonNull(student, "Студент не должен быть null");
            if (result.putIfAbsent(student.id(), student) != null) {
                throw new IllegalArgumentException("Повторяющийся идентификатор: " + student.id());
            }
        }
        return result;
    }
}
