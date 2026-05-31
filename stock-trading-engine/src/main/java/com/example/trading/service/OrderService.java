package com.example.trading.service;

import com.example.trading.dto.OrderBookResponse;
import com.example.trading.dto.OrderRequest;
import com.example.trading.dto.OrderResponse;
import com.example.trading.entity.Stock;
import com.example.trading.entity.TradeOrder;
import com.example.trading.entity.User;
import com.example.trading.enums.OrderStatus;
import com.example.trading.enums.OrderType;
import com.example.trading.exception.InsufficientBalanceException;
import com.example.trading.exception.InvalidOrderException;
import com.example.trading.exception.ResourceNotFoundException;
import com.example.trading.repository.TradeOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final TradeOrderRepository tradeOrderRepository;
    private final UserService userService;
    private final StockService stockService;
    private final OrderMatchingService orderMatchingService;

    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        User user = userService.getUserById(request.getUserId());
        Stock stock = stockService.getStockBySymbol(request.getSymbol());

        if (request.getOrderType() == OrderType.BUY) {
            BigDecimal requiredBalance = request.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));
            if (user.getBalance().compareTo(requiredBalance) < 0) {
                throw new InsufficientBalanceException("Insufficient balance to place buy order");
            }
        }
        // In a real application, you'd also check if the seller actually owns the stocks they are trying to sell.
        // For this assignment, we are focusing on the backend matching engine logic, so we will skip portfolio/holdings check.

        TradeOrder order = TradeOrder.builder()
                .user(user)
                .stock(stock)
                .orderType(request.getOrderType())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .remainingQuantity(request.getQuantity())
                .status(OrderStatus.OPEN)
                .build();

        order = tradeOrderRepository.save(order);

        // Call matching engine
        // Note: For concurrent safety in a real app, this might be handled via a message queue or a locked block.
        // Within a transactional context, pessimistic locking or synchronized blocks are needed.
        // For simplicity and to meet requirements, this transactional boundary handles DB state safely assuming low concurrency
        // or properly configured isolation levels.
        synchronized (stock.getSymbol().intern()) {
            orderMatchingService.matchOrders(order);
        }

        return mapToResponse(order);
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        TradeOrder order = tradeOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
                
        if (order.getStatus() == OrderStatus.FILLED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderException("Cannot cancel an order that is already " + order.getStatus());
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        tradeOrderRepository.save(order);
    }

    public List<OrderResponse> getUserOrders(Long userId) {
        // verify user exists
        userService.getUserById(userId);
        return tradeOrderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public OrderBookResponse getOrderBook(String symbol) {
        Stock stock = stockService.getStockBySymbol(symbol);
        List<OrderStatus> matchableStatuses = Arrays.asList(OrderStatus.OPEN, OrderStatus.PARTIAL);
        
        List<TradeOrder> buyOrders = tradeOrderRepository.findBuyOrdersForMatching(stock, OrderType.BUY, matchableStatuses);
        List<TradeOrder> sellOrders = tradeOrderRepository.findSellOrdersForMatching(stock, OrderType.SELL, matchableStatuses);

        List<OrderBookResponse.OrderBookEntry> buyEntries = buyOrders.stream()
                .map(o -> OrderBookResponse.OrderBookEntry.builder().price(o.getPrice()).quantity(o.getRemainingQuantity()).build())
                .collect(Collectors.toList());

        List<OrderBookResponse.OrderBookEntry> sellEntries = sellOrders.stream()
                .map(o -> OrderBookResponse.OrderBookEntry.builder().price(o.getPrice()).quantity(o.getRemainingQuantity()).build())
                .collect(Collectors.toList());

        return OrderBookResponse.builder()
                .stockSymbol(symbol)
                .buyOrders(buyEntries)
                .sellOrders(sellEntries)
                .build();
    }

    private OrderResponse mapToResponse(TradeOrder order) {
        return OrderResponse.builder()
                .orderId(order.getId())
                .userId(order.getUser().getId())
                .stockSymbol(order.getStock().getSymbol())
                .orderType(order.getOrderType())
                .price(order.getPrice())
                .originalQuantity(order.getQuantity())
                .remainingQuantity(order.getRemainingQuantity())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
