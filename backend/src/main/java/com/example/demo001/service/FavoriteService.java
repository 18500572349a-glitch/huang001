package com.example.demo001.service;

import com.example.demo001.entity.Favorite;
import java.util.List;

public interface FavoriteService {

    /**
     * 收藏商品
     */
    boolean addFavorite(Long userId, Long productId);

    /**
     * 取消收藏
     */
    boolean removeFavorite(Long userId, Long productId);

    /**
     * 检查是否已收藏
     */
    boolean isFavorited(Long userId, Long productId);

    /**
     * 获取用户的收藏列表（含商品详情）
     */
    List<Favorite> getFavoritesByUser(Long userId);

    /**
     * 统计用户收藏数
     */
    long countByUser(Long userId);
}