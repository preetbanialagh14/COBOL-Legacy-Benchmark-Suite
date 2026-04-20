package com.portfolio.model.converters;

import com.portfolio.model.enums.BatchStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class BatchStatusConverter extends CobolCodedAttributeConverter<BatchStatus> {
    public BatchStatusConverter() {
        super(BatchStatus.class);
    }
}
