package com.clbs.reporting.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Persists {@link AuditStatus} using its 4-character COBOL code. */
@Converter(autoApply = false)
public class AuditStatusConverter implements AttributeConverter<AuditStatus, String> {

    @Override
    public String convertToDatabaseColumn(AuditStatus attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public AuditStatus convertToEntityAttribute(String dbData) {
        return dbData == null ? null : AuditStatus.fromCode(dbData);
    }
}
