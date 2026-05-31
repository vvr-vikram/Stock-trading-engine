package com.example.trading.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class OrderBookResponse {
    private String stockSymbol;
    private List<OrderBookEntry> buyOrders;
    private List<OrderBookEntry> sellOrders;

    @Data
    @Builder
    public static class OrderBookEntry {
        private BigDecimal price;
        private Integer quantity;
    }
}
