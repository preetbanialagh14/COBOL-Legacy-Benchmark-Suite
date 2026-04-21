package com.clbs.reporting.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Persists {@link ErrorCategory} using its 2-character COBOL code. */
@Converter(autoApply = false)
public class ErrorCategoryConverter implements AttributeConverter<ErrorCategory, String> {

    @Override
    public String convertToDatabaseColumn(ErrorCategory attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public ErrorCategory convertToEntityAttribute(String dbData) {
        return dbData == null ? null : ErrorCategory.fromCode(dbData);
    }
}
