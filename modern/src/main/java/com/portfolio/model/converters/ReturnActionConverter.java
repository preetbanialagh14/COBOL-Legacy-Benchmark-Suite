package com.portfolio.model.converters;

import com.portfolio.model.enums.ReturnAction;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class ReturnActionConverter extends CobolCodedAttributeConverter<ReturnAction> {
    public ReturnActionConverter() {
        super(ReturnAction.class);
    }
}
