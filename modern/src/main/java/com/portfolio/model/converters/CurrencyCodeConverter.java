package com.portfolio.model.converters;

import com.portfolio.model.enums.CurrencyCode;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class CurrencyCodeConverter extends CobolCodedAttributeConverter<CurrencyCode> {
    public CurrencyCodeConverter() {
        super(CurrencyCode.class);
    }
}
