package com.tradebank.traderisk.service;

import com.tradebank.traderisk.dto.TradeRequest;
import com.tradebank.traderisk.dto.TradeResponse;
import com.tradebank.traderisk.entity.Counterparty;
import com.tradebank.traderisk.entity.Instrument;
import com.tradebank.traderisk.entity.Trade;
import com.tradebank.traderisk.exception.ResourceNotFoundException;
import com.tradebank.traderisk.exception.RiskLimitExceededException;
import com.tradebank.traderisk.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.redis.core.StringRedisTemplate;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TradeService {

    private final TradeRepository tradeRepository;
    private final CounterpartyService counterpartyService;
    private final InstrumentService instrumentService;
    private final StringRedisTemplate redisTemplate;
    public List<TradeResponse> getAll() {
        return tradeRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public TradeResponse getById(Long id) {
        return toResponse(findEntityOrThrow(id));
    }

    @Transactional
    public TradeResponse create(TradeRequest request) {
        Counterparty counterparty = counterpartyService.findEntityOrThrow(request.getCounterpartyId());
        Instrument instrument = instrumentService.findEntityOrThrow(request.getInstrumentId());

        BigDecimal newTradeNotional = request.getQuantity().multiply(request.getPrice());
        BigDecimal currentExposure = calculateCurrentExposure(counterparty.getId());
        BigDecimal projectedExposure = currentExposure.add(newTradeNotional);

        if (projectedExposure.compareTo(counterparty.getRiskLimit()) > 0) {
            throw new RiskLimitExceededException(
                    "Booking this trade would breach " + counterparty.getName() + "'s risk limit: "
                            + "current exposure " + currentExposure + " + new trade " + newTradeNotional
                            + " = " + projectedExposure + ", limit is " + counterparty.getRiskLimit());
        }

        Trade trade = Trade.builder()
                .counterparty(counterparty)
                .instrument(instrument)
                .direction(request.getDirection())
                .quantity(request.getQuantity())
                .price(request.getPrice())
                .tradeDate(request.getTradeDate())
                .build();

        return toResponse(tradeRepository.save(trade));
    }

    // Package-private so PositionService can reuse this same calculation.
    BigDecimal calculateCurrentExposure(Long counterpartyId) {
        return tradeRepository.findByCounterpartyId(counterpartyId).stream()
                .map(t -> t.getQuantity().multiply(t.getPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    // Uses the LIVE cached price from Redis where available, falling back to the
// trade's original booked price if no live price has been published yet.
    BigDecimal calculateMarketValue(Long counterpartyId) {
        return tradeRepository.findByCounterpartyId(counterpartyId).stream()
                .map(t -> {
                    String cachedPrice = redisTemplate.opsForValue().get("price:" + t.getInstrument().getSymbol());
                    BigDecimal currentPrice = cachedPrice != null ? new BigDecimal(cachedPrice) : t.getPrice();
                    return t.getQuantity().multiply(currentPrice);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Trade findEntityOrThrow(Long id) {
        return tradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trade not found with id: " + id));
    }

    private TradeResponse toResponse(Trade t) {
        return TradeResponse.builder()
                .id(t.getId())
                .counterpartyId(t.getCounterparty().getId())
                .counterpartyName(t.getCounterparty().getName())
                .instrumentId(t.getInstrument().getId())
                .instrumentSymbol(t.getInstrument().getSymbol())
                .direction(t.getDirection())
                .quantity(t.getQuantity())
                .price(t.getPrice())
                .notional(t.getQuantity().multiply(t.getPrice()))
                .tradeDate(t.getTradeDate())
                .createdAt(t.getCreatedAt())
                .build();
    }
}