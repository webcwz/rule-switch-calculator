package com.example.calculator.service.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class FinancialCalculationStrategy implements CalculationStrategy {
    @Override
    public String mode() {
        return "financial";
    }

    @Override
    public BigDecimal calculate(BigDecimal a, BigDecimal b, String operator) {
        return Arithmetic.calculate(a, b, operator, 2)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
