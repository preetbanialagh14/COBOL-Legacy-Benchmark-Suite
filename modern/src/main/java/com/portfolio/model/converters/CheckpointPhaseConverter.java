package com.portfolio.model.converters;

import com.portfolio.model.enums.CheckpointPhase;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class CheckpointPhaseConverter extends CobolCodedAttributeConverter<CheckpointPhase> {
    public CheckpointPhaseConverter() {
        super(CheckpointPhase.class);
    }
}
