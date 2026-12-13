package com.example.calculator.model;

import java.math.BigDecimal;

public record CalculateRequest(BigDecimal a, BigDecimal b, String operator, String mode) {
}
