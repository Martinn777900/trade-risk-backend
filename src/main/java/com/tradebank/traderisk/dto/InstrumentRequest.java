package com.tradebank.traderisk.dto;

import com.tradebank.traderisk.entity.Instrument;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InstrumentRequest {

    @NotBlank(message = "symbol is required")
    private String symbol;

    @NotNull(message = "assetClass is required")
    private Instrument.AssetClass assetClass;

    private String description;
}