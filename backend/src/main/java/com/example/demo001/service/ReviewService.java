package com.example.demo001.service;

import com.example.demo001.entity.Review;

import java.util.List;

public interface ReviewService {

    boolean createReview(Review review);

    Review getByOrderId(Long orderId);

    List<Review> getReviewsByProduct(Long productId);

    List<Review> getReviewsBySeller(Long sellerId);

    double getAverageRatingBySeller(Long sellerId);

    long countBySeller(Long sellerId);

    boolean hasReviewed(Long orderId, Long buyerId);
}
