package com.example.trading.controller;

import com.example.trading.dto.OrderBookResponse;
import com.example.trading.dto.OrderRequest;
import com.example.trading.dto.OrderResponse;
import com.example.trading.enums.OrderType;
import com.example.trading.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Order API", description = "Endpoints for order management")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/buy")
    @Operation(summary = "Place a BUY order")
    public ResponseEntity<OrderResponse> placeBuyOrder(@Valid @RequestBody OrderRequest request) {
        request.setOrderType(OrderType.BUY);
        OrderResponse response = orderService.placeOrder(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/sell")
    @Operation(summary = "Place a SELL order")
    public ResponseEntity<OrderResponse> placeSellOrder(@Valid @RequestBody OrderRequest request) {
        request.setOrderType(OrderType.SELL);
        OrderResponse response = orderService.placeOrder(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel an open order")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get order history for a user")
    public ResponseEntity<List<OrderResponse>> getUserOrders(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getUserOrders(userId));
    }

    @GetMapping("/book/{symbol}")
    @Operation(summary = "Get current order book (Market Depth) for a stock")
    public ResponseEntity<OrderBookResponse> getOrderBook(@PathVariable String symbol) {
        return ResponseEntity.ok(orderService.getOrderBook(symbol));
    }
}
