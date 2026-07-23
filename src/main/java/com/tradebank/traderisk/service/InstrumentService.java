package com.tradebank.traderisk.service;

import com.tradebank.traderisk.dto.InstrumentRequest;
import com.tradebank.traderisk.dto.InstrumentResponse;
import com.tradebank.traderisk.entity.Instrument;
import com.tradebank.traderisk.exception.DuplicateResourceException;
import com.tradebank.traderisk.exception.ResourceNotFoundException;
import com.tradebank.traderisk.repository.InstrumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InstrumentService {

    private final InstrumentRepository instrumentRepository;

    public List<InstrumentResponse> getAll() {
        return instrumentRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public InstrumentResponse getById(Long id) {
        return toResponse(findEntityOrThrow(id));
    }

    @Transactional
    public InstrumentResponse create(InstrumentRequest request) {
        if (instrumentRepository.existsBySymbolIgnoreCase(request.getSymbol())) {
            throw new DuplicateResourceException(
                    "An instrument with symbol '" + request.getSymbol() + "' already exists");
        }

        Instrument instrument = Instrument.builder()
                .symbol(request.getSymbol())
                .assetClass(request.getAssetClass())
                .description(request.getDescription())
                .active(true)
                .build();

        return toResponse(instrumentRepository.save(instrument));
    }

    // This is package-private (no access modifier) so TradeService, which we'll
    // build next, can reuse it to fetch a real Instrument entity when booking a trade.
    Instrument findEntityOrThrow(Long id) {
        return instrumentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Instrument not found with id: " + id));
    }

    private InstrumentResponse toResponse(Instrument i) {
        return InstrumentResponse.builder()
                .id(i.getId())
                .symbol(i.getSymbol())
                .assetClass(i.getAssetClass())
                .description(i.getDescription())
                .active(i.getActive())
                .build();
    }
}