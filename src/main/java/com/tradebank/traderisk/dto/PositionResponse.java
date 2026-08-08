package com.tradebank.traderisk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PositionResponse {
    private Long counterpartyId;
    private String counterpartyName;
    private BigDecimal currentExposure;
    private BigDecimal riskLimit;
    private BigDecimal utilizationPercentage;
    private BigDecimal marketValue;
    private BigDecimal unrealizedPnl;// how much of the limit is being used, e.g. 42.50 means 42.5%
}