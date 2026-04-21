package com.clbs.reporting.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Persists {@link BatchStatus} using its single-character COBOL code. */
@Converter(autoApply = false)
public class BatchStatusConverter implements AttributeConverter<BatchStatus, String> {

    @Override
    public String convertToDatabaseColumn(BatchStatus attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public BatchStatus convertToEntityAttribute(String dbData) {
        return dbData == null ? null : BatchStatus.fromCode(dbData);
    }
}
