package com.tradebank.traderisk.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * A Counterparty is an entity we trade with (e.g. a bank or a client).
 * In a real Murex-style system, every trade is booked against a counterparty,
 * and every counterparty has a risk exposure limit we must not breach.
 */
@Entity
@Table(name = "counterparties")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Counterparty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false, length = 2)
    private String countryCode; // e.g. "AE", "GB"

    /**
     * Maximum total exposure (sum of open trade notionals) allowed for this counterparty.
     * Used later in Phase 3 to reject trades that breach the limit.
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal riskLimit;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }
}
