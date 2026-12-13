package com.example.calculator.service.strategy;

import java.math.BigDecimal;

public interface CalculationStrategy {
    String mode();

    BigDecimal calculate(BigDecimal a, BigDecimal b, String operator);
}
