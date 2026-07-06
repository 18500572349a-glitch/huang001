package com.example.demo001.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo001.entity.Order;

import java.util.List;

public interface OrderService {

    Page<Order> getOrdersByUser(Long userId, Integer status, int page, int size);

    Page<Order> getOrdersForUser(Long userId, Integer status, int page, int size);

    List<Order> getOrdersAsSeller(Long sellerId, Integer status);

    Order getOrderById(Long orderId);

    Order createOrder(Order order);

    Order createOrder(Long productId, Long buyerId);

    Order createOrder(Long productId, Long buyerId, java.math.BigDecimal amount);

    List<Order> createOrders(List<Long> productIds, Long buyerId);

    boolean updateOrderStatus(Long orderId, Integer status);

    long countByUser(Long userId);

    long countOrdersByUserAndStatus(Long userId, Integer status);

    long countSellerOrdersByStatus(Long userId, Integer status);

    long countCompleted();
}
