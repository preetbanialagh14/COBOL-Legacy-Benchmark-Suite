package com.portfolio.model.converters;

import com.portfolio.model.enums.ErrorType;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class ErrorTypeConverter extends CobolCodedAttributeConverter<ErrorType> {
    public ErrorTypeConverter() {
        super(ErrorType.class);
    }
}
