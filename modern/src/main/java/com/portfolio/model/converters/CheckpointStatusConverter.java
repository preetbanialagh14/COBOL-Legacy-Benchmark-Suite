package com.portfolio.model.converters;

import com.portfolio.model.enums.CheckpointStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class CheckpointStatusConverter extends CobolCodedAttributeConverter<CheckpointStatus> {
    public CheckpointStatusConverter() {
        super(CheckpointStatus.class);
    }
}
