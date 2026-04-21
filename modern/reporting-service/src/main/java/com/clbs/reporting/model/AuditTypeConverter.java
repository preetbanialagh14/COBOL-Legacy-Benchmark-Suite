package com.clbs.reporting.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Persists {@link AuditType} using its 4-character COBOL code. */
@Converter(autoApply = false)
public class AuditTypeConverter implements AttributeConverter<AuditType, String> {

    @Override
    public String convertToDatabaseColumn(AuditType attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public AuditType convertToEntityAttribute(String dbData) {
        return dbData == null ? null : AuditType.fromCode(dbData);
    }
}
