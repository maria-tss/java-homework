package validation;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public final class Validator {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+", Pattern.UNICODE_CHARACTER_CLASS);

    private Validator() {
    }

    public static ValidationResult validate(Object object) {
        Objects.requireNonNull(object, "Проверяемый объект");
        List<ValidationError> errors = new ArrayList<>();
        for (Class<?> type = object.getClass(); type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && !field.isSynthetic()) {
                    validateField(object, field, errors);
                }
            }
        }
        return new ValidationResult(errors);
    }

    private static void validateField(Object object, Field field, List<ValidationError> errors) {
        NotNull notNull = field.getAnnotation(NotNull.class);
        Size size = field.getAnnotation(Size.class);
        Range range = field.getAnnotation(Range.class);
        Email email = field.getAnnotation(Email.class);
        if (notNull == null && size == null && range == null && email == null) {
            return;
        }

        Class<?> type = field.getType();
        boolean isText = CharSequence.class.isAssignableFrom(type);
        if (size != null && (!isText || size.min() < 0 || size.min() > size.max())) {
            throw new ValidationConfigurationException(fieldName(field) + ": неверная настройка @Size");
        }
        if (range != null && (!isNumeric(type) || !Double.isFinite(range.min())
                || !Double.isFinite(range.max()) || range.min() > range.max())) {
            throw new ValidationConfigurationException(fieldName(field) + ": неверная настройка @Range");
        }
        if (email != null && !isText) {
            throw new ValidationConfigurationException(fieldName(field) + ": @Email требует CharSequence");
        }

        Object value = readField(object, field);
        if (value == null) {
            if (notNull != null) {
                errors.add(new ValidationError(field.getName(), "NotNull", notNull.message()));
            }
            return;
        }
        if (size != null) {
            int length = ((CharSequence) value).length();
            if (length < size.min() || length > size.max()) {
                errors.add(new ValidationError(field.getName(), "Size", size.message()));
            }
        }
        if (range != null) {
            double number = ((Number) value).doubleValue();
            if (!(number >= range.min() && number <= range.max())) {
                errors.add(new ValidationError(field.getName(), "Range", range.message()));
            }
        }
        if (email != null && !EMAIL_PATTERN.matcher((CharSequence) value).matches()) {
            errors.add(new ValidationError(field.getName(), "Email", email.message()));
        }
    }

    private static boolean isNumeric(Class<?> type) {
        return Number.class.isAssignableFrom(type) || type == byte.class || type == short.class
                || type == int.class || type == long.class || type == float.class || type == double.class;
    }

    private static Object readField(Object object, Field field) {
        String message = "Невозможно прочитать поле " + fieldName(field);
        try {
            if (!field.trySetAccessible()) {
                throw new ValidationConfigurationException(message);
            }
            return field.get(object);
        } catch (IllegalAccessException | SecurityException e) {
            throw new ValidationConfigurationException(message, e);
        }
    }

    private static String fieldName(Field field) {
        return field.getDeclaringClass().getName() + "." + field.getName();
    }
}
