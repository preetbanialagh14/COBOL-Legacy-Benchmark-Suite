package com.portfolio.model.converters;

import com.portfolio.model.enums.TransactionType;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class TransactionTypeConverter extends CobolCodedAttributeConverter<TransactionType> {
    public TransactionTypeConverter() {
        super(TransactionType.class);
    }
}
