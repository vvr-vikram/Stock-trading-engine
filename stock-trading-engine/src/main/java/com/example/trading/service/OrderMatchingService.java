package com.example.trading.service;

import com.example.trading.entity.Stock;
import com.example.trading.entity.Trade;
import com.example.trading.entity.TradeOrder;
import com.example.trading.entity.User;
import com.example.trading.enums.OrderStatus;
import com.example.trading.enums.OrderType;
import com.example.trading.repository.TradeOrderRepository;
import com.example.trading.repository.TradeRepository;
import com.example.trading.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderMatchingService {

    private final TradeOrderRepository tradeOrderRepository;
    private final TradeRepository tradeRepository;
    private final UserRepository userRepository;

    @Transactional
    public void matchOrders(TradeOrder newOrder) {
        Stock stock = newOrder.getStock();
        List<OrderStatus> matchableStatuses = Arrays.asList(OrderStatus.OPEN, OrderStatus.PARTIAL);

        if (newOrder.getOrderType() == OrderType.BUY) {
            // Find matching SELL orders: Price <= Buy Price, Ordered by Price ASC, Time ASC
            List<TradeOrder> sellOrders = tradeOrderRepository.findSellOrdersForMatching(stock, OrderType.SELL, matchableStatuses);
            
            for (TradeOrder sellOrder : sellOrders) {
                if (newOrder.getRemainingQuantity() == 0) break;
                
                if (sellOrder.getPrice().compareTo(newOrder.getPrice()) <= 0) {
                    executeTrade(newOrder, sellOrder);
                } else {
                    // Because sell orders are ordered by price ascending, if the lowest is higher than buy price, no match
                    break;
                }
            }
        } else {
            // Find matching BUY orders: Price >= Sell Price, Ordered by Price DESC, Time ASC
            List<TradeOrder> buyOrders = tradeOrderRepository.findBuyOrdersForMatching(stock, OrderType.BUY, matchableStatuses);
            
            for (TradeOrder buyOrder : buyOrders) {
                if (newOrder.getRemainingQuantity() == 0) break;
                
                if (buyOrder.getPrice().compareTo(newOrder.getPrice()) >= 0) {
                    executeTrade(buyOrder, newOrder);
                } else {
                    // Because buy orders are ordered by price descending, if the highest is lower than sell price, no match
                    break;
                }
            }
        }
    }

    private void executeTrade(TradeOrder buyOrder, TradeOrder sellOrder) {
        int tradeQuantity = Math.min(buyOrder.getRemainingQuantity(), sellOrder.getRemainingQuantity());
        
        // The trade price is typically determined by the existing order in the book (maker price)
        // Here we'll use the price of the order that was placed earlier, or simply the sell order price for simplicity.
        // Let's use the sell order price as the execution price (standard practice for simple matching: existing maker order price).
        // To be precise: If buy was maker, use buy price. If sell was maker, use sell price.
        // In our loop, we know one is new and one is existing. We can use the existing order's price.
        BigDecimal tradePrice = buyOrder.getCreatedAt().isBefore(sellOrder.getCreatedAt()) ? buyOrder.getPrice() : sellOrder.getPrice();

        // Update remaining quantities
        buyOrder.setRemainingQuantity(buyOrder.getRemainingQuantity() - tradeQuantity);
        sellOrder.setRemainingQuantity(sellOrder.getRemainingQuantity() - tradeQuantity);

        // Update statuses
        updateOrderStatus(buyOrder);
        updateOrderStatus(sellOrder);

        tradeOrderRepository.save(buyOrder);
        tradeOrderRepository.save(sellOrder);

        // Record trade
        Trade trade = Trade.builder()
                .buyOrder(buyOrder)
                .sellOrder(sellOrder)
                .stock(buyOrder.getStock())
                .price(tradePrice)
                .quantity(tradeQuantity)
                .build();
        tradeRepository.save(trade);

        // Update balances (Buyer pays, Seller receives)
        User buyer = buyOrder.getUser();
        User seller = sellOrder.getUser();
        
        BigDecimal totalTradeValue = tradePrice.multiply(BigDecimal.valueOf(tradeQuantity));
        
        // In a real system, buyer's balance is locked upon order placement.
        // Here, we'll simply deduct upon trade execution, but we should have validated balance during order placement.
        buyer.setBalance(buyer.getBalance().subtract(totalTradeValue));
        seller.setBalance(seller.getBalance().add(totalTradeValue));
        
        userRepository.save(buyer);
        userRepository.save(seller);
    }

    private void updateOrderStatus(TradeOrder order) {
        if (order.getRemainingQuantity() == 0) {
            order.setStatus(OrderStatus.FILLED);
        } else if (order.getRemainingQuantity() < order.getQuantity()) {
            order.setStatus(OrderStatus.PARTIAL);
        }
    }
}
