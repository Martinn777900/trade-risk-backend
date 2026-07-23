package com.tradebank.traderisk.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;

/**
 * We never expose the JPA entity directly on the API (bad practice: couples your
 * DB schema to your public contract). Instead we accept/return DTOs.
 */
@Data
public class CounterpartyRequest {

    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "countryCode is required")
    @Pattern(regexp = "^[A-Z]{2}$", message = "countryCode must be a 2-letter ISO code, e.g. AE")
    private String countryCode;

    @NotNull(message = "riskLimit is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "riskLimit cannot be negative")
    private BigDecimal riskLimit;
}
