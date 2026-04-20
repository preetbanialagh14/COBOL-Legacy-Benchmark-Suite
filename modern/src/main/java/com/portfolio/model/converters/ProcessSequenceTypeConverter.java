package com.portfolio.model.converters;

import com.portfolio.model.enums.ProcessSequenceType;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class ProcessSequenceTypeConverter extends CobolCodedAttributeConverter<ProcessSequenceType> {
    public ProcessSequenceTypeConverter() {
        super(ProcessSequenceType.class);
    }
}
