package com.minicommerce.repository;

import com.minicommerce.entity.Order;

import lombok.extern.slf4j.Slf4j;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserId(Long userId);

    @Query("SELECT SUM(o.totalPrice) FROM Order o")
    BigDecimal sumTotalRevenue();

    @Query("SELECT COUNT(o) FROM Order o")
    Long countAllOrders();

    @Query("SELECT oi.product.name FROM OrderItem oi GROUP BY oi.product.name ORDER BY SUM(oi.quantity) DESC")
    List<String> findTopProductNames();

    @Query("SELECT o FROM Order o WHERE o.createdAt >= :start AND o.createdAt < :end")
    List<Order> findByDateRange(
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
    );

    @Query(value = "SELECT CAST(created_at AS DATE) as sale_date, SUM(total_price) as revenue FROM orders GROUP BY CAST(created_at AS DATE) ORDER BY sale_date DESC", nativeQuery = true)
    List<Object[]> findDailySales();
}
