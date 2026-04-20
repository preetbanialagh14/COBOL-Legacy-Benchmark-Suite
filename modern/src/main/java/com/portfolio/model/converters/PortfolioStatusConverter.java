package com.portfolio.model.converters;

import com.portfolio.model.enums.PortfolioStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class PortfolioStatusConverter extends CobolCodedAttributeConverter<PortfolioStatus> {
    public PortfolioStatusConverter() {
        super(PortfolioStatus.class);
    }
}
