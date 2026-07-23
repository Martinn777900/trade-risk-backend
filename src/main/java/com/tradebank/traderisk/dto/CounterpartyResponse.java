package com.tradebank.traderisk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CounterpartyResponse {
    private Long id;
    private String name;
    private String countryCode;
    private BigDecimal riskLimit;
    private Boolean active;
    private Instant createdAt;
}
