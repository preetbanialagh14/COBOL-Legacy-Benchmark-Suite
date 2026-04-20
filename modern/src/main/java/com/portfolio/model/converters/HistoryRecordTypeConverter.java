package com.portfolio.model.converters;

import com.portfolio.model.enums.HistoryRecordType;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class HistoryRecordTypeConverter extends CobolCodedAttributeConverter<HistoryRecordType> {
    public HistoryRecordTypeConverter() {
        super(HistoryRecordType.class);
    }
}
