package com.example.trading.repository;

import com.example.trading.entity.Trade;
import com.example.trading.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TradeRepository extends JpaRepository<Trade, Long> {
    List<Trade> findByStockOrderByExecutedAtDesc(Stock stock);
}
