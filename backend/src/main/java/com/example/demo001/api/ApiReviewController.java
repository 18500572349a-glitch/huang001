package com.example.demo001.api;

import com.example.demo001.common.TradeStatus;
import com.example.demo001.entity.Order;
import com.example.demo001.entity.Review;
import com.example.demo001.entity.User;
import com.example.demo001.service.OrderService;
import com.example.demo001.service.NotificationService;
import com.example.demo001.service.ReviewService;
import com.example.demo001.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ApiReviewController {

    private final ReviewService reviewService;
    private final OrderService orderService;
    private final UserService userService;
    private final NotificationService notificationService;

    public ApiReviewController(ReviewService reviewService,
                               OrderService orderService,
                               UserService userService,
                               NotificationService notificationService) {
        this.reviewService = reviewService;
        this.orderService = orderService;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @GetMapping("/product/{productId}")
    public ApiResponse<List<ReviewResponse>> productReviews(@PathVariable Long productId) {
        return ApiResponse.ok(reviewService.getReviewsByProduct(productId).stream()
                .map(this::toResponse)
                .toList());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponse>> create(@RequestBody CreateReviewRequest request,
                                                              HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        if (request.orderId() == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("orderId is required"));
        }
        if (request.rating() == null || request.rating() < 1 || request.rating() > 5) {
            return ResponseEntity.badRequest().body(ApiResponse.error("rating must be between 1 and 5"));
        }

        Order order = orderService.getOrderById(request.orderId());
        if (order == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("order not found"));
        }
        if (!order.getBuyerId().equals(user.getId())) {
            return ApiSessionSupport.forbidden("only buyer can review this order");
        }
        if (order.getStatus() != TradeStatus.ORDER_FINISHED) {
            return ResponseEntity.badRequest().body(ApiResponse.error("only finished orders can be reviewed"));
        }
        if (reviewService.hasReviewed(order.getId(), user.getId())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("order already reviewed"));
        }

        String content = trimToNull(request.content());
        if (content != null && content.length() > 255) {
            return ResponseEntity.badRequest().body(ApiResponse.error("content must be 255 characters or fewer"));
        }

        Review review = new Review();
        review.setOrderId(order.getId());
        review.setProductId(order.getProductId());
        review.setBuyerId(user.getId());
        review.setSellerId(order.getSellerId());
        review.setRating(request.rating());
        review.setContent(content);

        if (!reviewService.createReview(review)) {
            return ResponseEntity.badRequest().body(ApiResponse.error("order already reviewed"));
        }
        notificationService.notifyUser(
                order.getSellerId(),
                "review",
                "收到新的交易评价",
                user.getUsername() + " 给订单 " + order.getOrderSn() + " 打了 " + request.rating() + " 星。",
                order.getId()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("review created", toResponse(review)));
    }

    private ReviewResponse toResponse(Review review) {
        User buyer = userService.getUserById(review.getBuyerId());
        String buyerName = buyer == null ? "校园用户" : buyer.getUsername();
        return ReviewResponse.from(review, buyerName);
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    public record CreateReviewRequest(Long orderId, Integer rating, String content) {
    }

    public record ReviewResponse(
            Long id,
            Long orderId,
            Long productId,
            Long buyerId,
            String buyerName,
            Long sellerId,
            Integer rating,
            String content,
            LocalDateTime createTime
    ) {
        public static ReviewResponse from(Review review, String buyerName) {
            return new ReviewResponse(
                    review.getId(),
                    review.getOrderId(),
                    review.getProductId(),
                    review.getBuyerId(),
                    buyerName,
                    review.getSellerId(),
                    review.getRating(),
                    review.getContent(),
                    review.getCreateTime()
            );
        }
    }
}
