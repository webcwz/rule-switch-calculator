package com.example.calculator.model;

import java.math.BigDecimal;

public record CalculateResponse(BigDecimal result, boolean status) {
}
