package com.example.calculator.service;

import com.example.calculator.model.CalculateRequest;
import com.example.calculator.service.strategy.CalculationStrategy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class StrategyCalculationService {
    private final Map<String, CalculationStrategy> strategies;

    public StrategyCalculationService(List<CalculationStrategy> strategies) {
        this.strategies = strategies.stream()
                .collect(Collectors.toUnmodifiableMap(
                        strategy -> normalizeMode(strategy.mode()),
                        Function.identity()
                ));
    }

    public BigDecimal calculate(CalculateRequest request) {
        if (request.a() == null || request.b() == null) {
            throw new IllegalArgumentException("a 和 b 不能为空");
        }
        if (request.mode() == null || request.mode().isBlank()) {
            throw new IllegalArgumentException("mode 不能为空");
        }

        String mode = normalizeMode(request.mode());
        CalculationStrategy strategy = strategies.get(mode);
        if (strategy == null) {
            throw new IllegalArgumentException("不支持的计算模式: " + mode);
        }

        return strategy.calculate(request.a(), request.b(), request.operator());
    }

    private static String normalizeMode(String mode) {
        return mode.trim().toLowerCase(Locale.ROOT);
    }
}
