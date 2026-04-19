package com.portfolio.reporting.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PositionStatusConverter implements AttributeConverter<PositionStatus, String> {

    @Override
    public String convertToDatabaseColumn(PositionStatus attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public PositionStatus convertToEntityAttribute(String dbData) {
        return PositionStatus.fromCode(dbData);
    }
}
