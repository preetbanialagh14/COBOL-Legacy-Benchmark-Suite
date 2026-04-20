package com.portfolio.model.converters;

import com.portfolio.model.enums.OnlineFunction;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class OnlineFunctionConverter extends CobolCodedAttributeConverter<OnlineFunction> {
    public OnlineFunctionConverter() {
        super(OnlineFunction.class);
    }
}
