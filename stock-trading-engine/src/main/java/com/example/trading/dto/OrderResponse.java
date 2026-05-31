package com.example.trading.dto;

import com.example.trading.enums.OrderStatus;
import com.example.trading.enums.OrderType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class OrderResponse {
    private Long orderId;
    private Long userId;
    private String stockSymbol;
    private OrderType orderType;
    private BigDecimal price;
    private Integer originalQuantity;
    private Integer remainingQuantity;
    private OrderStatus status;
    private LocalDateTime createdAt;
}
