package com.tradebank.traderisk.controller;

import com.tradebank.traderisk.service.MarketDataProducerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/market-data")
@RequiredArgsConstructor
@Tag(name = "Market Data", description = "Publish simulated price updates and read cached prices")
public class MarketDataController {

    private final MarketDataProducerService producerService;
    private final StringRedisTemplate redisTemplate;

    @PostMapping("/prices")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Publish a simulated price update to Kafka")
    public void publishPrice(@RequestParam String symbol, @RequestParam BigDecimal price) {
        producerService.publishPriceUpdate(symbol, price);
    }

    @GetMapping("/prices/{symbol}")
    @Operation(summary = "Get the latest cached price for a symbol from Redis")
    public ResponseEntity<String> getPrice(@PathVariable String symbol) {
        String price = redisTemplate.opsForValue().get("price:" + symbol);
        if (price == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(price);
    }
}