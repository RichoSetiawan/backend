package com.minicommerce.service;

import com.minicommerce.dto.OrderItemResponse;
import com.minicommerce.dto.OrderRequest;
import com.minicommerce.dto.OrderResponse;
import com.minicommerce.entity.*;
import com.minicommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final AnalyticsService analyticsService;

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        // Get current authenticated user
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate product and stock
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock. Available: " + product.getStock());
        }

        // Reduce stock (OLTP)
        product.setStock(product.getStock() - request.getQuantity());
        productRepository.save(product);

        // Calculate subtotal
        BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        // Create order
        Order order = Order.builder()
                .user(user)
                .totalPrice(subtotal)
                .build();
        order = orderRepository.save(order);

        // Create order item
        OrderItem item = OrderItem.builder()
                .order(order)
                .product(product)
                .quantity(request.getQuantity())
                .subtotal(subtotal)
                .build();

        List<OrderItem> itemList = new ArrayList<>();
        itemList.add(item);
        order.setItems(itemList);
        order = orderRepository.save(order);

        // Update OLAP after successful order
        analyticsService.refreshDailySummary();

        return toResponse(order);
    }

    public List<OrderResponse> getMyOrders() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return orderRepository.findByUserId(user.getId()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private OrderResponse toResponse(Order order) {
        OrderResponse res = new OrderResponse();
        res.setId(order.getId());
        res.setUsername(order.getUser().getUsername());
        res.setTotalPrice(order.getTotalPrice());
        res.setCreatedAt(order.getCreatedAt());

        if (order.getItems() != null) {
            res.setItems(order.getItems().stream().map(item -> {
                OrderItemResponse itemRes = new OrderItemResponse();
                itemRes.setId(item.getId());
                itemRes.setProductName(item.getProduct().getName());
                itemRes.setProductPrice(item.getProduct().getPrice());
                itemRes.setQuantity(item.getQuantity());
                itemRes.setSubtotal(item.getSubtotal());
                return itemRes;
            }).collect(Collectors.toList()));
        }
        return res;
    }
}
