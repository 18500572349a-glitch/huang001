package com.example.demo001.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo001.common.TradeStatus;
import com.example.demo001.entity.Order;
import com.example.demo001.entity.Product;
import com.example.demo001.entity.Review;
import com.example.demo001.entity.User;
import com.example.demo001.mapper.OrderMapper;
import com.example.demo001.mapper.ProductMapper;
import com.example.demo001.mapper.ReviewMapper;
import com.example.demo001.mapper.UserMapper;
import com.example.demo001.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ReviewMapper reviewMapper;

    /** 生成订单号：时间戳加随机数，适合毕业设计演示使用。 */
    private String generateOrderSn() {
        return "ORD" + System.currentTimeMillis() + (int) (Math.random() * 1000);
    }

    @Override
    public Page<Order> getOrdersByUser(Long userId, Integer status, int page, int size) {
        Page<Order> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getBuyerId, userId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> result = orderMapper.selectPage(pageObj, wrapper);
        fillProductInfo(result.getRecords());
        fillReviewInfo(result.getRecords());
        return result;
    }

    @Override
    public Page<Order> getOrdersForUser(Long userId, Integer status, int page, int size) {
        Page<Order> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(Order::getBuyerId, userId).or().eq(Order::getSellerId, userId));
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> result = orderMapper.selectPage(pageObj, wrapper);
        fillProductInfo(result.getRecords());
        fillUserInfo(result.getRecords());
        fillReviewInfo(result.getRecords());
        return result;
    }

    @Override
    public List<Order> getOrdersAsSeller(Long sellerId, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getSellerId, sellerId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return orderMapper.selectList(wrapper);
    }

    @Override
    public Order getOrderById(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order != null) {
            List<Order> orders = List.of(order);
            fillProductInfo(orders);
            fillUserInfo(orders);
            fillReviewInfo(orders);
        }
        return order;
    }

    @Override
    @Transactional
    public Order createOrder(Order order) {
        order.setOrderSn(generateOrderSn());
        order.setStatus(TradeStatus.ORDER_WAIT_PAY);
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);
        return order;
    }

    @Override
    @Transactional
    public Order createOrder(Long productId, Long buyerId) {
        return createOrder(productId, buyerId, null);
    }

    @Override
    @Transactional
    public Order createOrder(Long productId, Long buyerId, BigDecimal amount) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }
        if (product.getStatus() == null || product.getStatus() != TradeStatus.PRODUCT_ON_SALE) {
            throw new RuntimeException("商品未上架，不能购买");
        }
        if (product.getUserId().equals(buyerId)) {
            throw new RuntimeException("不能购买自己发布的商品");
        }

        Order order = new Order();
        order.setOrderSn(generateOrderSn());
        order.setProductId(productId);
        order.setBuyerId(buyerId);
        order.setSellerId(product.getUserId());
        order.setAmount(amount == null ? product.getPrice() : amount);
        order.setStatus(TradeStatus.ORDER_WAIT_PAY);
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);
        return order;
    }

    @Override
    @Transactional
    public List<Order> createOrders(List<Long> productIds, Long buyerId) {
        List<Order> orders = new ArrayList<>();
        for (Long productId : productIds) {
            orders.add(createOrder(productId, buyerId));
        }
        return orders;
    }

    @Override
    public boolean updateOrderStatus(Long orderId, Integer status) {
        return orderMapper.update(null,
                new LambdaUpdateWrapper<Order>()
                        .eq(Order::getId, orderId)
                        .set(Order::getStatus, status)
                        .set(Order::getUpdateTime, LocalDateTime.now())
        ) > 0;
    }

    @Override
    public long countByUser(Long userId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getBuyerId, userId);
        return orderMapper.selectCount(wrapper);
    }

    @Override
    public long countOrdersByUserAndStatus(Long userId, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getBuyerId, userId)
                .eq(Order::getStatus, status);
        return orderMapper.selectCount(wrapper);
    }

    @Override
    public long countSellerOrdersByStatus(Long userId, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getSellerId, userId)
                .eq(Order::getStatus, status);
        return orderMapper.selectCount(wrapper);
    }

    @Override
    public long countCompleted() {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, TradeStatus.ORDER_FINISHED);
        return orderMapper.selectCount(wrapper);
    }

    /**
     * 订单表只保存商品 id，这里补充商品标题、地点、图片，方便页面直接展示。
     */
    private void fillProductInfo(List<Order> orders) {
        orders.forEach(order -> {
            Product product = productMapper.selectById(order.getProductId());
            if (product != null) {
                order.setProductTitle(product.getTitle());
                order.setProductPlace(product.getPlace());
                order.setProductImage(product.getImageUrl());
            }
        });
    }

    /**
     * 页面需要展示买家和卖家名称，因此根据用户 id 额外查询用户名。
     */
    private void fillUserInfo(List<Order> orders) {
        orders.forEach(order -> {
            User buyer = userMapper.selectById(order.getBuyerId());
            if (buyer != null) {
                order.setBuyerName(buyer.getUsername());
            }

            User seller = userMapper.selectById(order.getSellerId());
            if (seller != null) {
                order.setSellerName(seller.getUsername());
            }
        });
    }

    /**
     * 已完成订单可评价；这里补充评价状态，订单页据此展示评价入口或评价结果。
     */
    private void fillReviewInfo(List<Order> orders) {
        orders.forEach(order -> {
            Review review = reviewMapper.selectOne(
                    new LambdaQueryWrapper<Review>().eq(Review::getOrderId, order.getId())
            );
            order.setReviewed(review != null);
            if (review != null) {
                order.setReviewRating(review.getRating());
                order.setReviewContent(review.getContent());
            }
        });
    }
}
