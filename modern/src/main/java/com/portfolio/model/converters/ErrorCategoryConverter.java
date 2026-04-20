package com.portfolio.model.converters;

import com.portfolio.model.enums.ErrorCategory;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class ErrorCategoryConverter extends CobolCodedAttributeConverter<ErrorCategory> {
    public ErrorCategoryConverter() {
        super(ErrorCategory.class);
    }
}
