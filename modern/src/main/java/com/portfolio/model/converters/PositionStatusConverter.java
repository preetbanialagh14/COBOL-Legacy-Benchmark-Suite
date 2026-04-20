package com.portfolio.model.converters;

import com.portfolio.model.enums.PositionStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class PositionStatusConverter extends CobolCodedAttributeConverter<PositionStatus> {
    public PositionStatusConverter() {
        super(PositionStatus.class);
    }
}
