package com.portfolio.model.converters;

import com.portfolio.model.enums.HistoryActionCode;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class HistoryActionCodeConverter extends CobolCodedAttributeConverter<HistoryActionCode> {
    public HistoryActionCodeConverter() {
        super(HistoryActionCode.class);
    }
}
