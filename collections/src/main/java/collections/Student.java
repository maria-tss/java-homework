package collections;

/**
 * Неизменяемая запись о студенте.
 *
 * @param id положительный идентификатор
 * @param name непустое имя
 * @param grade конечная оценка от 0 до 10 включительно
 */
public record Student(int id, String name, double grade) {

    /**
     * Создаёт студента и проверяет допустимость полей.
     *
     * @throws IllegalArgumentException если идентификатор неположительный, имя пустое
     *                                  или оценка недопустима
     */
    public Student {
        if (id <= 0) {
            throw new IllegalArgumentException("Идентификатор должен быть положительным");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя не должно быть пустым");
        }
        if (!isValidGrade(grade)) {
            throw new IllegalArgumentException("Оценка должна быть от 0 до 10");
        }
    }

    static boolean isValidGrade(double grade) {
        return grade >= 0.0 && grade <= 10.0;
    }
}
