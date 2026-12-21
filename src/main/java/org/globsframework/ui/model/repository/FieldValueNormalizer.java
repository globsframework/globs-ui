package org.globsframework.ui.model.repository;

import org.globsframework.core.metamodel.annotations.DoublePrecision;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.model.Glob;

/**
 * Normalizes a value before the repository stores it (on create and update).
 * <p>
 * A {@link DoubleField} annotated with {@link DoublePrecision} is rounded to that number of decimals, so that
 * repeated additions do not accumulate binary errors (9.899999999999999 is stored as 9.9). Other values are
 * stored as given.
 */
public final class FieldValueNormalizer {

    private FieldValueNormalizer() {
    }

    public static Object normalize(Field field, Object value) {
        if (value == null) {
            return null;
        }
        return switch (field) {
            case DoubleField doubleField -> round(doubleField, (Double) value);
            default -> value;
        };
    }

    private static Double round(DoubleField field, Double value) {
        Glob precision = field.findAnnotation(DoublePrecision.UNIQUE_KEY);
        if (precision == null) {
            return value;
        }
        double factor = Math.pow(10, precision.get(DoublePrecision.PRECISION, 0));
        return (double) Math.round(value * factor) / factor;
    }
}
