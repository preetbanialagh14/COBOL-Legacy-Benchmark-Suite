package com.portfolio.reporting.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AuditStatusConverter implements AttributeConverter<AuditStatus, String> {

    @Override
    public String convertToDatabaseColumn(AuditStatus attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public AuditStatus convertToEntityAttribute(String dbData) {
        return AuditStatus.fromCode(dbData);
    }
}
