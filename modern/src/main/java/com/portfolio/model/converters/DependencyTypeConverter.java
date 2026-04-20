package com.portfolio.model.converters;

import com.portfolio.model.enums.DependencyType;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class DependencyTypeConverter extends CobolCodedAttributeConverter<DependencyType> {
    public DependencyTypeConverter() {
        super(DependencyType.class);
    }
}
