package com.tradebank.traderisk.controller;

import com.tradebank.traderisk.dto.PositionResponse;
import com.tradebank.traderisk.service.PositionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/positions")
@RequiredArgsConstructor
@Tag(name = "Positions", description = "View current exposure and risk limit utilization")
public class PositionController {

    private final PositionService positionService;

    @GetMapping("/{counterpartyId}")
    @Operation(summary = "Get a counterparty's current position and risk utilization")
    public PositionResponse getPosition(@PathVariable Long counterpartyId) {
        return positionService.getPosition(counterpartyId);
    }
}