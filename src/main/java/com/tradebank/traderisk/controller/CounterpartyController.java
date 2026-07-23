package com.tradebank.traderisk.controller;

import com.tradebank.traderisk.dto.CounterpartyRequest;
import com.tradebank.traderisk.dto.CounterpartyResponse;
import com.tradebank.traderisk.service.CounterpartyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/counterparties")
@RequiredArgsConstructor
@Tag(name = "Counterparties", description = "Manage entities we trade with")
public class CounterpartyController {

    private final CounterpartyService counterpartyService;

    @GetMapping
    @Operation(summary = "List all counterparties")
    public List<CounterpartyResponse> getAll() {
        return counterpartyService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a counterparty by id")
    public CounterpartyResponse getById(@PathVariable Long id) {
        return counterpartyService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new counterparty")
    public CounterpartyResponse create(@Valid @RequestBody CounterpartyRequest request) {
        return counterpartyService.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing counterparty")
    public CounterpartyResponse update(@PathVariable Long id, @Valid @RequestBody CounterpartyRequest request) {
        return counterpartyService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a counterparty")
    public void delete(@PathVariable Long id) {
        counterpartyService.delete(id);
    }
}
