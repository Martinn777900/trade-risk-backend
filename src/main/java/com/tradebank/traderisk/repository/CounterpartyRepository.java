package com.tradebank.traderisk.repository;

import com.tradebank.traderisk.entity.Counterparty;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CounterpartyRepository extends JpaRepository<Counterparty, Long> {

    Optional<Counterparty> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
