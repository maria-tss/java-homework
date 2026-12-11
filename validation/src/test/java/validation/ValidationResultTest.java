package validation;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ValidationResultTest {
    @Test
    void copiesErrorsAndExposesAnUnmodifiableList() {
        ValidationError error = new ValidationError("name", "NotNull", "Укажите имя");
        List<ValidationError> source = new ArrayList<>(List.of(error));
        ValidationResult result = new ValidationResult(source);
        source.clear();

        assertFalse(result.isValid());
        assertEquals(List.of(error), result.getErrors());
        assertThrows(UnsupportedOperationException.class, () -> result.getErrors().clear());
    }

    @Test
    void rejectsNullList() {
        assertThrows(NullPointerException.class, () -> new ValidationResult(null));
    }
}
