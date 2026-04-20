package com.portfolio.model.converters;

import com.portfolio.model.enums.BatchProcessType;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class BatchProcessTypeConverter extends CobolCodedAttributeConverter<BatchProcessType> {
    public BatchProcessTypeConverter() {
        super(BatchProcessType.class);
    }
}
