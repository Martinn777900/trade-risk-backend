package com.tradebank.traderisk.service;

import com.tradebank.traderisk.dto.PositionResponse;
import com.tradebank.traderisk.entity.Counterparty;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PositionService {

    private final CounterpartyService counterpartyService;
    private final TradeService tradeService;

    public PositionResponse getPosition(Long counterpartyId) {
        Counterparty counterparty = counterpartyService.findEntityOrThrow(counterpartyId);
        BigDecimal currentExposure = tradeService.calculateCurrentExposure(counterpartyId);
        BigDecimal marketValue = tradeService.calculateMarketValue(counterpartyId);
        BigDecimal unrealizedPnl = marketValue.subtract(currentExposure);
        BigDecimal utilization = counterparty.getRiskLimit().compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : currentExposure
                .multiply(BigDecimal.valueOf(100))
                .divide(counterparty.getRiskLimit(), 2, RoundingMode.HALF_UP);

        return PositionResponse.builder()
                .counterpartyId(counterparty.getId())
                .counterpartyName(counterparty.getName())
                .currentExposure(currentExposure)
                .riskLimit(counterparty.getRiskLimit())
                .utilizationPercentage(utilization)
                .marketValue(marketValue)
                .unrealizedPnl(unrealizedPnl)
                .build();



    }
}