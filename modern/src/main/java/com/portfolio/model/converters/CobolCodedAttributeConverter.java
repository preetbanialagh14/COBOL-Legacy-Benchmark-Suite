package com.portfolio.model.converters;

import com.portfolio.model.enums.CobolCoded;
import jakarta.persistence.AttributeConverter;

/**
 * Shared base for JPA AttributeConverters that persist a {@link CobolCoded}
 * enum using its COBOL code value (e.g. "BU" instead of "BUY").
 */
public abstract class CobolCodedAttributeConverter<E extends Enum<E> & CobolCoded>
        implements AttributeConverter<E, String> {

    private final Class<E> enumType;

    protected CobolCodedAttributeConverter(Class<E> enumType) {
        this.enumType = enumType;
    }

    @Override
    public String convertToDatabaseColumn(E attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public E convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        for (E constant : enumType.getEnumConstants()) {
            if (constant.getCode().equals(dbData)) {
                return constant;
            }
        }
        throw new IllegalArgumentException(
                "Unknown " + enumType.getSimpleName() + " code: '" + dbData + "'");
    }
}
