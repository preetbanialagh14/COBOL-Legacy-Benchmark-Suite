package com.portfolio.model.converters;

import com.portfolio.model.enums.ReturnCodeStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class ReturnCodeStatusConverter extends CobolCodedAttributeConverter<ReturnCodeStatus> {
    public ReturnCodeStatusConverter() {
        super(ReturnCodeStatus.class);
    }
}
