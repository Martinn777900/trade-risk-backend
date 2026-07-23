package com.tradebank.traderisk.dto;

import com.tradebank.traderisk.entity.Trade;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TradeResponse {
    private Long id;
    private Long counterpartyId;
    private String counterpartyName;
    private Long instrumentId;
    private String instrumentSymbol;
    private Trade.Direction direction;
    private BigDecimal quantity;
    private BigDecimal price;
    private BigDecimal notional; // quantity * price — the total cash value of the trade
    private LocalDate tradeDate;
    private Instant createdAt;
}