package com.example.calculator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CalculatorApplication {

    public static void main(String[] args) {
        // 只在启动时打印
        System.out.println("Starting Calculator Application...  " + String.join(", ", args));
        SpringApplication.run(CalculatorApplication.class, args);
    }
}
