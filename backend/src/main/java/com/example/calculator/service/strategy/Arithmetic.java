package com.example.calculator.service.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class Arithmetic {
    static BigDecimal calculate(BigDecimal a, BigDecimal b, String operator, int divisionScale) {
        if (operator == null) {
            throw new IllegalArgumentException("运算符不能为空");
        }

        return switch (operator) {
            case "+", "add" -> a.add(b);
            case "-", "subtract" -> a.subtract(b);
            case "*", "x", "multiply" -> a.multiply(b);
            case "/", "divide" -> {
                if (b.signum() == 0) {
                    throw new IllegalArgumentException("除数不能为 0");
                }
                yield a.divide(b, divisionScale, RoundingMode.HALF_UP);
            }
            default -> throw new IllegalArgumentException("不支持的运算符: " + operator);
        };
    }

    private Arithmetic() {}
}
