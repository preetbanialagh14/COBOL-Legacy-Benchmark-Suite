package com.portfolio.model.converters;

import com.portfolio.model.enums.TransactionStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class TransactionStatusConverter extends CobolCodedAttributeConverter<TransactionStatus> {
    public TransactionStatusConverter() {
        super(TransactionStatus.class);
    }
}
