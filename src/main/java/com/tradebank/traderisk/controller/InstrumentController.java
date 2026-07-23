package com.tradebank.traderisk.controller;

import com.tradebank.traderisk.dto.InstrumentRequest;
import com.tradebank.traderisk.dto.InstrumentResponse;
import com.tradebank.traderisk.service.InstrumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/instruments")
@RequiredArgsConstructor
@Tag(name = "Instruments", description = "Manage tradable instruments (FX, equities, bonds, etc.)")
public class InstrumentController {

    private final InstrumentService instrumentService;

    @GetMapping
    @Operation(summary = "List all instruments")
    public List<InstrumentResponse> getAll() {
        return instrumentService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an instrument by id")
    public InstrumentResponse getById(@PathVariable Long id) {
        return instrumentService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new instrument")
    public InstrumentResponse create(@Valid @RequestBody InstrumentRequest request) {
        return instrumentService.create(request);
    }
}