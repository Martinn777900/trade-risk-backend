package com.tradebank.traderisk.service;

import com.tradebank.traderisk.dto.CounterpartyRequest;
import com.tradebank.traderisk.dto.CounterpartyResponse;
import com.tradebank.traderisk.entity.Counterparty;
import com.tradebank.traderisk.exception.DuplicateResourceException;
import com.tradebank.traderisk.exception.ResourceNotFoundException;
import com.tradebank.traderisk.repository.CounterpartyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor // Lombok generates a constructor for the final field below -> Spring injects it
@Transactional(readOnly = true)
public class CounterpartyService {

    private final CounterpartyRepository counterpartyRepository;

    public List<CounterpartyResponse> getAll() {
        return counterpartyRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public CounterpartyResponse getById(Long id) {
        Counterparty counterparty = findEntityOrThrow(id);
        return toResponse(counterparty);
    }

    @Transactional
    public CounterpartyResponse create(CounterpartyRequest request) {
        if (counterpartyRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException(
                    "A counterparty named '" + request.getName() + "' already exists");
        }

        Counterparty counterparty = Counterparty.builder()
                .name(request.getName())
                .countryCode(request.getCountryCode())
                .riskLimit(request.getRiskLimit())
                .active(true)
                .build();

        return toResponse(counterpartyRepository.save(counterparty));
    }

    @Transactional
    public CounterpartyResponse update(Long id, CounterpartyRequest request) {
        Counterparty counterparty = findEntityOrThrow(id);

        counterparty.setName(request.getName());
        counterparty.setCountryCode(request.getCountryCode());
        counterparty.setRiskLimit(request.getRiskLimit());

        return toResponse(counterpartyRepository.save(counterparty));
    }

    @Transactional
    public void delete(Long id) {
        Counterparty counterparty = findEntityOrThrow(id);
        counterpartyRepository.delete(counterparty);
    }

     Counterparty findEntityOrThrow(Long id) {
        return counterpartyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Counterparty not found with id: " + id));
    }

    private CounterpartyResponse toResponse(Counterparty c) {
        return CounterpartyResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .countryCode(c.getCountryCode())
                .riskLimit(c.getRiskLimit())
                .active(c.getActive())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
