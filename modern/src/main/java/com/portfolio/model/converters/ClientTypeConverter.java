package com.portfolio.model.converters;

import com.portfolio.model.enums.ClientType;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class ClientTypeConverter extends CobolCodedAttributeConverter<ClientType> {
    public ClientTypeConverter() {
        super(ClientType.class);
    }
}
