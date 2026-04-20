package com.portfolio.model.converters;

import com.portfolio.model.enums.ProcessFrequency;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class ProcessFrequencyConverter extends CobolCodedAttributeConverter<ProcessFrequency> {
    public ProcessFrequencyConverter() {
        super(ProcessFrequency.class);
    }
}
