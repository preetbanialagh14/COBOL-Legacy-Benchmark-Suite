package com.clbs.reporting.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Persists {@link PositionStatus} using its single-character COBOL code. */
@Converter(autoApply = false)
public class PositionStatusConverter implements AttributeConverter<PositionStatus, String> {

    @Override
    public String convertToDatabaseColumn(PositionStatus attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public PositionStatus convertToEntityAttribute(String dbData) {
        return dbData == null ? null : PositionStatus.fromCode(dbData);
    }
}
