package com.tradebank.traderisk.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class TradeBookingIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("traderisk")
            .withUsername("traderisk_user")
            .withPassword("traderisk_pass");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String registerAndLogin(String username, String role) throws Exception {
        String registerJson = String.format("""
                {"username": "%s", "password": "TestPass123", "role": "%s"}
                """, username, role);

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    void shouldBookTradeUnderLimit_andRejectTradeOverLimit() throws Exception {
        String authHeader = "Bearer " + registerAndLogin("integrationtrader", "TRADER");

        String counterpartyJson = """
                {"name": "Test Bank", "countryCode": "AE", "riskLimit": 100000.00}
                """;
        MvcResult cpResult = mockMvc.perform(post("/api/counterparties")
                        .header("Authorization", authHeader)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(counterpartyJson))
                .andExpect(status().isCreated())
                .andReturn();
        long counterpartyId = objectMapper.readTree(cpResult.getResponse().getContentAsString()).get("id").asLong();

        String instrumentJson = """
                {"symbol": "TESTUSD", "assetClass": "FX", "description": "Test instrument"}
                """;
        MvcResult instResult = mockMvc.perform(post("/api/instruments")
                        .header("Authorization", authHeader)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(instrumentJson))
                .andExpect(status().isCreated())
                .andReturn();
        long instrumentId = objectMapper.readTree(instResult.getResponse().getContentAsString()).get("id").asLong();

        String tradeUnderLimitJson = String.format("""
                {"counterpartyId": %d, "instrumentId": %d, "direction": "BUY",
                 "quantity": 50000, "price": 1.00, "tradeDate": "2026-01-01"}
                """, counterpartyId, instrumentId);

        mockMvc.perform(post("/api/trades")
                        .header("Authorization", authHeader)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tradeUnderLimitJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.notional").value(50000));

        String tradeOverLimitJson = String.format("""
                {"counterpartyId": %d, "instrumentId": %d, "direction": "BUY",
                 "quantity": 60000, "price": 1.00, "tradeDate": "2026-01-01"}
                """, counterpartyId, instrumentId);

        mockMvc.perform(post("/api/trades")
                        .header("Authorization", authHeader)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tradeOverLimitJson))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").exists());
    }
}