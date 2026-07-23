package com.tradebank.traderisk.controller;

import com.tradebank.traderisk.dto.TradeRequest;
import com.tradebank.traderisk.dto.TradeResponse;
import com.tradebank.traderisk.service.TradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trades")
@RequiredArgsConstructor
@Tag(name = "Trades", description = "Book and view trades")
public class TradeController {

    private final TradeService tradeService;

    @GetMapping
    @Operation(summary = "List all trades")
    public List<TradeResponse> getAll() {
        return tradeService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a trade by id")
    public TradeResponse getById(@PathVariable Long id) {
        return tradeService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Book a new trade")
    public TradeResponse create(@Valid @RequestBody TradeRequest request) {
        return tradeService.create(request);
    }
}