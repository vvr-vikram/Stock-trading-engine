package com.example.trading.service;

import com.example.trading.dto.TradeResponse;
import com.example.trading.entity.Stock;
import com.example.trading.entity.Trade;
import com.example.trading.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TradeService {

    private final TradeRepository tradeRepository;
    private final StockService stockService;

    public List<TradeResponse> getRecentTradesForStock(String symbol) {
        Stock stock = stockService.getStockBySymbol(symbol);
        return tradeRepository.findByStockOrderByExecutedAtDesc(stock).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private TradeResponse mapToResponse(Trade trade) {
        return TradeResponse.builder()
                .tradeId(trade.getId())
                .buyOrderId(trade.getBuyOrder().getId())
                .sellOrderId(trade.getSellOrder().getId())
                .stockSymbol(trade.getStock().getSymbol())
                .price(trade.getPrice())
                .quantity(trade.getQuantity())
                .executedAt(trade.getExecutedAt())
                .build();
    }
}
