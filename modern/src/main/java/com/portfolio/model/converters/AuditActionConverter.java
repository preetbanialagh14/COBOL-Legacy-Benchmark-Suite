package com.portfolio.model.converters;

import com.portfolio.model.enums.AuditAction;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class AuditActionConverter extends CobolCodedAttributeConverter<AuditAction> {
    public AuditActionConverter() {
        super(AuditAction.class);
    }
}
