package com.example.demo001.api;

import com.example.demo001.entity.Product;
import com.example.demo001.entity.Review;
import com.example.demo001.entity.User;
import com.example.demo001.service.OrderService;
import com.example.demo001.service.ProductService;
import com.example.demo001.service.ReviewService;
import com.example.demo001.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sellers")
public class ApiSellerController {

    private final UserService userService;
    private final ProductService productService;
    private final ReviewService reviewService;
    private final OrderService orderService;

    public ApiSellerController(UserService userService,
                               ProductService productService,
                               ReviewService reviewService,
                               OrderService orderService) {
        this.userService = userService;
        this.productService = productService;
        this.reviewService = reviewService;
        this.orderService = orderService;
    }

    @GetMapping("/{sellerId}")
    public ResponseEntity<ApiResponse<SellerHomeResponse>> detail(@PathVariable Long sellerId) {
        User seller = userService.getUserById(sellerId);
        if (seller == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("seller not found"));
        }

        Map<Integer, String> categories = productService.getAllCategories()
                .stream()
                .collect(Collectors.toMap(category -> category.getId(), category -> category.getName()));
        double averageRating = reviewService.getAverageRatingBySeller(sellerId);
        long reviewCount = reviewService.countBySeller(sellerId);
        long soldCount = productService.countSoldByUser(sellerId);
        long orderCount = orderService.getOrdersAsSeller(sellerId, null).size();
        long onSaleCount = productService.countByUser(sellerId);
        List<Product> products = productService.getOnSaleProductsByUser(sellerId, 12);
        List<Review> reviews = reviewService.getReviewsBySeller(sellerId);

        SellerCreditResponse credit = new SellerCreditResponse(
                averageRating,
                reviewCount,
                soldCount,
                onSaleCount,
                creditScore(averageRating, reviewCount, soldCount, seller.getStatus())
        );
        return ResponseEntity.ok(ApiResponse.ok(new SellerHomeResponse(
                SellerProfileResponse.from(seller),
                credit,
                products.stream()
                        .map(product -> ApiProductController.ProductCardResponse.from(product, categories.get(product.getCategoryId())))
                        .toList(),
                reviews.stream().map(review -> reviewResponse(review)).toList(),
                orderCount
        )));
    }

    private int creditScore(double averageRating, long reviewCount, long soldCount, Integer status) {
        int score = 60;
        score += (int) Math.min(20, Math.round(averageRating * 4));
        score += (int) Math.min(15, soldCount * 3);
        score += reviewCount > 0 ? 3 : 0;
        score += status != null && status == 1 ? 2 : 0;
        return Math.min(100, score);
    }

    private ApiProductController.ProductReviewResponse reviewResponse(Review review) {
        User buyer = userService.getUserById(review.getBuyerId());
        String buyerName = buyer == null ? "校园用户" : buyer.getUsername();
        return ApiProductController.ProductReviewResponse.from(review, buyerName);
    }

    public record SellerHomeResponse(
            SellerProfileResponse seller,
            SellerCreditResponse credit,
            List<ApiProductController.ProductCardResponse> products,
            List<ApiProductController.ProductReviewResponse> reviews,
            long orderCount
    ) {
    }

    public record SellerProfileResponse(
            Long id,
            String username,
            String avatar,
            String college,
            String dormitory,
            Integer status,
            LocalDateTime createTime
    ) {
        public static SellerProfileResponse from(User user) {
            return new SellerProfileResponse(
                    user.getId(),
                    user.getUsername(),
                    user.getAvatar(),
                    user.getCollege(),
                    user.getDormitory(),
                    user.getStatus(),
                    user.getCreateTime()
            );
        }
    }

    public record SellerCreditResponse(
            double averageRating,
            long reviewCount,
            long soldCount,
            long onSaleCount,
            int score
    ) {
    }
}
