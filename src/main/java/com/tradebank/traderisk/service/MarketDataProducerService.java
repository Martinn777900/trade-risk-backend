package com.tradebank.traderisk.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tradebank.traderisk.dto.PriceUpdateEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class MarketDataProducerService {

    private static final String TOPIC = "price-updates";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishPriceUpdate(String symbol, BigDecimal price) {
        PriceUpdateEvent event = new PriceUpdateEvent(symbol, price, Instant.now());
        try {
            String json = objectMapper.writeValueAsString(event);
            // Using the symbol as the Kafka message "key" ensures all price updates
            // for the same instrument always go through the same partition, in order.
            kafkaTemplate.send(TOPIC, symbol, json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to publish price update", e);
        }
    }
}