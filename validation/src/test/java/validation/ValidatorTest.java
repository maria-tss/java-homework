package validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {
    private record User(
            @NotNull(message = "Укажите имя") @Size(min = 2, max = 4, message = "Длина имени")
            CharSequence name,
            @Range(min = 1, max = 3, message = "Допустимый уровень") Number level,
            @Email(message = "Укажите корректную почту") CharSequence email) {
    }

    @Test
    void acceptsValidObjectAndDoesNotChangeIt() {
        StringBuilder name = new StringBuilder("Anna");
        User user = new User(name, 2, new StringBuilder("anna@example.ru"));

        ValidationResult result = Validator.validate(user);

        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
        assertSame(name, user.name());
        assertEquals("Anna", name.toString());
    }

    @Test
    void reportsNotNullAndSkipsOtherConstraintsForNull() {
        assertEquals(List.of(new ValidationError("name", "NotNull", "Укажите имя")),
                Validator.validate(new User(null, null, null)).getErrors());
    }

    @ParameterizedTest
    @CsvSource({"A,false", "AB,true", "ABCD,true", "ABCDE,false"})
    void checksSizeBoundaries(String name, boolean valid) {
        ValidationResult result = Validator.validate(new User(name, 2, null));
        assertEquals(valid, result.isValid());
        if (!valid) {
            assertEquals(List.of(new ValidationError("name", "Size", "Длина имени")), result.getErrors());
        }
    }

    @ParameterizedTest
    @CsvSource({"0.9,false", "1,true", "3,true", "3.1,false", "NaN,false", "Infinity,false"})
    void checksRangeBoundaries(double level, boolean valid) {
        ValidationResult result = Validator.validate(new User("Anna", level, null));
        assertEquals(valid, result.isValid());
        if (!valid) {
            assertEquals(List.of(new ValidationError("level", "Range", "Допустимый уровень")),
                    result.getErrors());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "ann", "a@domain", "@mail.ru", "a@mail.", "a b@mail.ru", "a@b@c.ru"})
    void checksEmail(String email) {
        assertEquals(List.of(new ValidationError("email", "Email", "Укажите корректную почту")),
                Validator.validate(new User("Anna", 2, email)).getErrors());
    }

    @Test
    void collectsErrorsAcrossFieldsAndOnTheSameField() {
        record Contact(@Email @Size(min = 3, max = 50) String email, @NotNull String name) {}
        List<ValidationError> errors = Validator.validate(new Contact("x", null)).getErrors();

        assertEquals(3, errors.size());
        assertEquals(Set.of(
                new ValidationError("email", "Email", "Некорректный адрес электронной почты"),
                new ValidationError("email", "Size", "Недопустимая длина"),
                new ValidationError("name", "NotNull", "Поле обязательно")), Set.copyOf(errors));
    }

    @Test
    void validatesInheritedPrivateFieldsAndSkipsStaticFields() {
        class Parent {
            @NotNull
            private String id;

            @Range(min = 3, max = 1)
            private static String ignored;
        }
        class Child extends Parent {
            @NotNull
            @Range(min = 2, max = 4)
            private int count = 1;
        }

        List<ValidationError> errors = Validator.validate(new Child()).getErrors();
        assertEquals(2, errors.size());
        assertEquals(Set.of(
                new ValidationError("id", "NotNull", "Поле обязательно"),
                new ValidationError("count", "Range", "Число вне допустимого диапазона")),
                Set.copyOf(errors));
    }

    @Test
    void rejectsNullObject() {
        assertThrows(NullPointerException.class, () -> Validator.validate(null));
    }

    @Test
    void rejectsInvalidBoundariesEvenWhenFieldIsNull() {
        record NegativeSize(@Size(min = -1, max = 5) String value) {}
        record InvertedSize(@Size(min = 3, max = 1) String value) {}
        record InvertedRange(@Range(min = 3, max = 1) Integer value) {}
        record NanRange(@Range(min = Double.NaN, max = 1) Integer value) {}
        record InfiniteRange(@Range(min = 0, max = Double.POSITIVE_INFINITY) Integer value) {}

        rejectsConfiguration(new NegativeSize(null));
        rejectsConfiguration(new InvertedSize(null));
        rejectsConfiguration(new InvertedRange(null));
        rejectsConfiguration(new NanRange(null));
        rejectsConfiguration(new InfiniteRange(null));
    }

    @Test
    void rejectsUnsupportedDeclaredTypesEvenWhenFieldIsNull() {
        record WrongSize(@Size(min = 0, max = 5) Object value) {}
        record WrongEmail(@Email Integer value) {}
        record WrongRange(@Range(min = 0, max = 5) String value) {}
        record WrongPrimitive(@Range(min = 0, max = 100) char value) {}

        rejectsConfiguration(new WrongSize(null));
        rejectsConfiguration(new WrongEmail(null));
        rejectsConfiguration(new WrongRange(null));
        rejectsConfiguration(new WrongPrimitive('a'));
    }

    private static void rejectsConfiguration(Object object) {
        ValidationConfigurationException error = assertThrows(
                ValidationConfigurationException.class, () -> Validator.validate(object));
        assertTrue(error.getMessage().contains(object.getClass().getName() + ".value"));
    }
}
