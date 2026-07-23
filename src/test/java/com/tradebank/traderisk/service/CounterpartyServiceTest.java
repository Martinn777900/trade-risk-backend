package com.tradebank.traderisk.service;

import com.tradebank.traderisk.dto.CounterpartyRequest;
import com.tradebank.traderisk.dto.CounterpartyResponse;
import com.tradebank.traderisk.entity.Counterparty;
import com.tradebank.traderisk.exception.DuplicateResourceException;
import com.tradebank.traderisk.exception.ResourceNotFoundException;
import com.tradebank.traderisk.repository.CounterpartyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * These are unit tests: the repository is mocked, so no real database is touched.
 * This makes them fast and lets us test business logic (like "reject duplicate names")
 * in isolation.
 */
@ExtendWith(MockitoExtension.class)
class CounterpartyServiceTest {

    @Mock
    private CounterpartyRepository counterpartyRepository;

    @InjectMocks
    private CounterpartyService counterpartyService;

    private CounterpartyRequest request;

    @BeforeEach
    void setUp() {
        request = new CounterpartyRequest();
        request.setName("Emirates NBD");
        request.setCountryCode("AE");
        request.setRiskLimit(new BigDecimal("1000000.00"));
    }

    @Test
    void create_shouldSaveAndReturnCounterparty_whenNameIsUnique() {
        when(counterpartyRepository.existsByNameIgnoreCase("Emirates NBD")).thenReturn(false);
        when(counterpartyRepository.save(any(Counterparty.class))).thenAnswer(invocation -> {
            Counterparty c = invocation.getArgument(0);
            c.setId(1L);
            c.setCreatedAt(Instant.now());
            return c;
        });

        CounterpartyResponse response = counterpartyService.create(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Emirates NBD");
        assertThat(response.getActive()).isTrue();
        verify(counterpartyRepository).save(any(Counterparty.class));
    }

    @Test
    void create_shouldThrow_whenNameAlreadyExists() {
        when(counterpartyRepository.existsByNameIgnoreCase("Emirates NBD")).thenReturn(true);

        assertThatThrownBy(() -> counterpartyService.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");

        verify(counterpartyRepository, never()).save(any());
    }

    @Test
    void getById_shouldThrow_whenNotFound() {
        when(counterpartyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> counterpartyService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
