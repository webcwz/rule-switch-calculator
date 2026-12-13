package com.example.calculator.service.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class StandardCalculationStrategy implements CalculationStrategy {
    @Override
    public String mode() {
        return "standard";
    }

    @Override
    public BigDecimal calculate(BigDecimal a, BigDecimal b, String operator) {
        return Arithmetic.calculate(a, b, operator, 10);
    }
}
