package com.portfolio.reporting.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AuditActionConverter implements AttributeConverter<AuditAction, String> {

    @Override
    public String convertToDatabaseColumn(AuditAction attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public AuditAction convertToEntityAttribute(String dbData) {
        return AuditAction.fromCode(dbData);
    }
}
