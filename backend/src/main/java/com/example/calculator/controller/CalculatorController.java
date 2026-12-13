package com.example.calculator.controller;

import com.example.calculator.model.CalculateRequest;
import com.example.calculator.model.CalculateResponse;
import com.example.calculator.model.HealthyReq;
import com.example.calculator.model.HealthyRes;
import com.example.calculator.service.StrategyCalculationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class CalculatorController {

    private final StrategyCalculationService calculatorService;

    public CalculatorController(StrategyCalculationService calculatorService) {
        this.calculatorService = calculatorService;
    }

    @GetMapping("/health")
    public HealthyRes health(HealthyReq healthyReq) {
        double result = healthyReq.orderCount() * 2.0; // Example logic for health check
        return new HealthyRes(result);
    }

    /**
     * 接收 POST /api/calculate 请求；Spring 将 JSON 请求体转换为 CalculateRequest，
     * 再委托给计算服务，并把结果作为 JSON 响应返回。
     */
    @PostMapping("/calculate")
    public CalculateResponse calculate(@RequestBody CalculateRequest request) {
        System.out.println("Received calculation request: " + request);
        var result = calculatorService.calculate(request);
        boolean status = true;
        return new CalculateResponse(result, status);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
