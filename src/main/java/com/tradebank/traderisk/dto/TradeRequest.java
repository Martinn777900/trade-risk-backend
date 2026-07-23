package com.tradebank.traderisk.dto;

import com.tradebank.traderisk.entity.Trade;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TradeRequest {

    @NotNull(message = "counterpartyId is required")
    private Long counterpartyId;

    @NotNull(message = "instrumentId is required")
    private Long instrumentId;

    @NotNull(message = "direction is required")
    private Trade.Direction direction;

    @NotNull(message = "quantity is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "quantity must be positive")
    private BigDecimal quantity;

    @NotNull(message = "price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "price must be positive")
    private BigDecimal price;

    @NotNull(message = "tradeDate is required")
    private LocalDate tradeDate;
}