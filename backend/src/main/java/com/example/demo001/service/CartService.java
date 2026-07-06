package com.example.demo001.service;

import com.example.demo001.entity.Cart;
import java.util.List;

public interface CartService {
    List<Cart> getCartByUser(Long userId);
    boolean addToCart(Long userId, Long productId, Integer quantity);
    boolean removeFromCart(Long userId, Long productId);
    boolean updateQuantity(Long userId, Long productId, Integer quantity);
    void clearCart(Long userId);
    void removeAllByUser(Long userId);
}