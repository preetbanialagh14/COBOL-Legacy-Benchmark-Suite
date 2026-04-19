package com.portfolio.reporting.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AuditTypeConverter implements AttributeConverter<AuditType, String> {

    @Override
    public String convertToDatabaseColumn(AuditType attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public AuditType convertToEntityAttribute(String dbData) {
        return AuditType.fromCode(dbData);
    }
}
