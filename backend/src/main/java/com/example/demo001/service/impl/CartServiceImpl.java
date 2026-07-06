package com.example.demo001.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo001.entity.Cart;
import com.example.demo001.entity.Product;
import com.example.demo001.mapper.CartMapper;
import com.example.demo001.mapper.ProductMapper;
import com.example.demo001.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartMapper cartMapper;
    @Autowired
    private ProductMapper productMapper;

    @Override
    public List<Cart> getCartByUser(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        List<Cart> list = cartMapper.selectList(wrapper);

        // 购物车表只保存商品 id 和数量，页面展示需要补充商品标题、图片、价格等信息。
        list.forEach(cart -> {
            Product product = productMapper.selectById(cart.getProductId());
            if (product != null) {
                cart.setProductTitle(product.getTitle());
                cart.setProductPlace(product.getPlace());
                cart.setProductImage(product.getImageUrl());
                cart.setPrice(product.getPrice());
            }
        });
        return list;
    }

    @Override
    @Transactional
    public boolean addToCart(Long userId, Long productId, Integer quantity) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId).eq(Cart::getProductId, productId);
        Cart exist = cartMapper.selectOne(wrapper);

        // 同一个商品重复加入购物车时，不新增记录，只累加数量。
        if (exist != null) {
            exist.setQuantity(exist.getQuantity() + quantity);
            return cartMapper.updateById(exist) > 0;
        }

        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setProductId(productId);
        cart.setQuantity(quantity);
        return cartMapper.insert(cart) > 0;
    }

    @Override
    public boolean removeFromCart(Long userId, Long productId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId).eq(Cart::getProductId, productId);
        return cartMapper.delete(wrapper) > 0;
    }

    @Override
    public boolean updateQuantity(Long userId, Long productId, Integer quantity) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId).eq(Cart::getProductId, productId);
        Cart cart = cartMapper.selectOne(wrapper);
        if (cart == null) {
            return false;
        }

        cart.setQuantity(quantity);
        return cartMapper.updateById(cart) > 0;
    }

    @Override
    public void clearCart(Long userId) {
        removeAllByUser(userId);
    }

    @Override
    public void removeAllByUser(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        cartMapper.delete(wrapper);
    }
}
