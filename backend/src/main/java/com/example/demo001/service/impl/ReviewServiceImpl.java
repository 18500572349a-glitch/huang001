package com.example.demo001.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo001.entity.Review;
import com.example.demo001.mapper.ReviewMapper;
import com.example.demo001.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Override
    @Transactional
    public boolean createReview(Review review) {
        if (hasReviewed(review.getOrderId(), review.getBuyerId())) {
            return false;
        }
        review.setCreateTime(LocalDateTime.now());
        return reviewMapper.insert(review) > 0;
    }

    @Override
    public Review getByOrderId(Long orderId) {
        return reviewMapper.selectOne(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, orderId)
                .last("LIMIT 1"));
    }

    @Override
    public List<Review> getReviewsByProduct(Long productId) {
        return reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getProductId, productId)
                .orderByDesc(Review::getCreateTime));
    }

    @Override
    public List<Review> getReviewsBySeller(Long sellerId) {
        return reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getSellerId, sellerId)
                .orderByDesc(Review::getCreateTime));
    }

    @Override
    public double getAverageRatingBySeller(Long sellerId) {
        List<Object> values = reviewMapper.selectObjs(new QueryWrapper<Review>()
                        .select("AVG(rating)")
                        .eq("seller_id", sellerId));
        Object value = values.isEmpty() ? null : values.get(0);
        return value instanceof Number number ? number.doubleValue() : 0.0;
    }

    @Override
    public long countBySeller(Long sellerId) {
        return reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getSellerId, sellerId));
    }

    @Override
    public boolean hasReviewed(Long orderId, Long buyerId) {
        return reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, orderId)
                .eq(Review::getBuyerId, buyerId)) > 0;
    }
}
