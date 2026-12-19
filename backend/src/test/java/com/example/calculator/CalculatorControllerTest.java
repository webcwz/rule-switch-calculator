package com.example.calculator;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CalculatorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthCheck() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void corsAllowsOnlyConfiguredFrontendOrigin() throws Exception {
        mockMvc.perform(get("/api/health").header("Origin", "http://localhost:5173"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

        mockMvc.perform(get("/api/health").header("Origin", "https://untrusted.example"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void calculateFourOperations() throws Exception {
        assertCalculation(6, 3, "+", 9);
        assertCalculation(6, 3, "-", 3);
        assertCalculation(6, 3, "*", 18);
        assertCalculation(6, 3, "/", 2);
    }

    @Test
    void divisionByZeroReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"a\":1,\"b\":0,\"operator\":\"/\",\"mode\":\"standard\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void unsupportedOperatorReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"a\":1,\"b\":2,\"operator\":\"%\",\"mode\":\"standard\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void calculationModeSelectsRoundingStrategy() throws Exception {
        mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"a\":10,\"b\":3,\"operator\":\"/\",\"mode\":\"standard\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(3.3333333333));

        mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"a\":10,\"b\":3,\"operator\":\"/\",\"mode\":\"financial\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(3.33));
    }

    @Test
    void financialModeRoundsHalfUpToTwoDecimalPlaces() throws Exception {
        mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"a\":1.005,\"b\":0,\"operator\":\"+\",\"mode\":\"financial\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(1.01));
    }

    @Test
    void missingOrUnsupportedModeReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"a\":1,\"b\":2,\"operator\":\"+\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("mode 不能为空"));

        mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"a\":1,\"b\":2,\"operator\":\"+\",\"mode\":\"scientific\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("不支持的计算模式: scientific"));
    }

    private void assertCalculation(double a, double b, String operator, double expected) throws Exception {
        String body = String.format(
                "{\"a\":%s,\"b\":%s,\"operator\":\"%s\",\"mode\":\"standard\"}",
                a, b, operator);
        mockMvc.perform(post("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(expected));
    }
}
