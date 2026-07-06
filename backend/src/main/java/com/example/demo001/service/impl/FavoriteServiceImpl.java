package com.example.demo001.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo001.entity.Favorite;
import com.example.demo001.entity.Product;
import com.example.demo001.mapper.FavoriteMapper;
import com.example.demo001.mapper.ProductMapper;
import com.example.demo001.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private ProductMapper productMapper;

    @Override
    @Transactional
    public boolean addFavorite(Long userId, Long productId) {
        // 已收藏时直接返回成功，避免重复插入收藏记录。
        if (isFavorited(userId, productId)) {
            return true;
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favorite.setCreateTime(LocalDateTime.now());
        return favoriteMapper.insert(favorite) > 0;
    }

    @Override
    @Transactional
    public boolean removeFavorite(Long userId, Long productId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
                .eq(Favorite::getProductId, productId);
        return favoriteMapper.delete(wrapper) > 0;
    }

    @Override
    public boolean isFavorited(Long userId, Long productId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
                .eq(Favorite::getProductId, productId);
        return favoriteMapper.selectCount(wrapper) > 0;
    }

    @Override
    public List<Favorite> getFavoritesByUser(Long userId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getCreateTime);
        List<Favorite> list = favoriteMapper.selectList(wrapper);

        // 收藏表只保存商品 id，这里补充商品信息用于页面展示。
        list.forEach(favorite -> {
            Product product = productMapper.selectById(favorite.getProductId());
            favorite.setProductTitle(product != null ? product.getTitle() : "已下架");
            favorite.setProductPrice(product != null ? product.getPrice() : null);
            favorite.setProductImage(product != null ? product.getImageUrl() : null);
        });
        return list;
    }

    @Override
    public long countByUser(Long userId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        return favoriteMapper.selectCount(wrapper);
    }
}
