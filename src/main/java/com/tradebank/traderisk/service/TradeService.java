package com.tradebank.traderisk.service;

import com.tradebank.traderisk.dto.TradeRequest;
import com.tradebank.traderisk.dto.TradeResponse;
import com.tradebank.traderisk.entity.Counterparty;
import com.tradebank.traderisk.entity.Instrument;
import com.tradebank.traderisk.entity.Trade;
import com.tradebank.traderisk.exception.ResourceNotFoundException;
import com.tradebank.traderisk.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TradeService {

    private final TradeRepository tradeRepository;
    private final CounterpartyService counterpartyService;
    private final InstrumentService instrumentService;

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
        // Reuse the other services to look up the real entities behind the given IDs.
        // If either doesn't exist, findEntityOrThrow throws ResourceNotFoundException,
        // and our GlobalExceptionHandler turns that into a clean 404 automatically.
        Counterparty counterparty = counterpartyService.findEntityOrThrow(request.getCounterpartyId());
        Instrument instrument = instrumentService.findEntityOrThrow(request.getInstrumentId());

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