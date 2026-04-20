package com.portfolio.model.converters;

import com.portfolio.model.enums.ErrorAction;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class ErrorActionConverter extends CobolCodedAttributeConverter<ErrorAction> {
    public ErrorActionConverter() {
        super(ErrorAction.class);
    }
}
