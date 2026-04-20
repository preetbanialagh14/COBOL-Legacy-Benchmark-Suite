package com.portfolio.model.converters;

import com.portfolio.model.enums.Db2RequestType;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class Db2RequestTypeConverter extends CobolCodedAttributeConverter<Db2RequestType> {
    public Db2RequestTypeConverter() {
        super(Db2RequestType.class);
    }
}
