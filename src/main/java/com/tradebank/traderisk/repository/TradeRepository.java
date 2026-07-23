package com.tradebank.traderisk.repository;

import com.tradebank.traderisk.entity.Trade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradeRepository extends JpaRepository<Trade, Long> {

    List<Trade> findByCounterpartyId(Long counterpartyId);
}