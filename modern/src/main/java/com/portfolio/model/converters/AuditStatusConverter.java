package com.portfolio.model.converters;

import com.portfolio.model.enums.AuditStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class AuditStatusConverter extends CobolCodedAttributeConverter<AuditStatus> {
    public AuditStatusConverter() {
        super(AuditStatus.class);
    }
}
