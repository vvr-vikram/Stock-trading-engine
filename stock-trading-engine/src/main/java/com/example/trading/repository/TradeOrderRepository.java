package com.example.trading.repository;

import com.example.trading.entity.TradeOrder;
import com.example.trading.entity.Stock;
import com.example.trading.enums.OrderStatus;
import com.example.trading.enums.OrderType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TradeOrderRepository extends JpaRepository<TradeOrder, Long> {
    
    List<TradeOrder> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("SELECT o FROM TradeOrder o WHERE o.stock = :stock AND o.orderType = :orderType AND o.status IN (:statuses) ORDER BY o.price DESC, o.createdAt ASC")
    List<TradeOrder> findBuyOrdersForMatching(@Param("stock") Stock stock, 
                                              @Param("orderType") OrderType orderType, 
                                              @Param("statuses") List<OrderStatus> statuses);

    @Query("SELECT o FROM TradeOrder o WHERE o.stock = :stock AND o.orderType = :orderType AND o.status IN (:statuses) ORDER BY o.price ASC, o.createdAt ASC")
    List<TradeOrder> findSellOrdersForMatching(@Param("stock") Stock stock, 
                                               @Param("orderType") OrderType orderType, 
                                               @Param("statuses") List<OrderStatus> statuses);
}
