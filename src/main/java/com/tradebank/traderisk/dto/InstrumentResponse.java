package com.tradebank.traderisk.dto;

import com.tradebank.traderisk.entity.Instrument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstrumentResponse {
    private Long id;
    private String symbol;
    private Instrument.AssetClass assetClass;
    private String description;
    private Boolean active;
}