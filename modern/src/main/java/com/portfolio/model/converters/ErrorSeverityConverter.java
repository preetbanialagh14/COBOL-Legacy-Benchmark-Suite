package com.portfolio.model.converters;

import com.portfolio.model.enums.ErrorSeverity;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class ErrorSeverityConverter extends CobolCodedAttributeConverter<ErrorSeverity> {
    public ErrorSeverityConverter() {
        super(ErrorSeverity.class);
    }
}
