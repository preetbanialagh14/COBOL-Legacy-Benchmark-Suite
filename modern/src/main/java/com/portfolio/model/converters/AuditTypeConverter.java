package com.portfolio.model.converters;

import com.portfolio.model.enums.AuditType;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class AuditTypeConverter extends CobolCodedAttributeConverter<AuditType> {
    public AuditTypeConverter() {
        super(AuditType.class);
    }
}
