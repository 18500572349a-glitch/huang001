package com.example.demo001.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo001.common.TradeStatus;
import com.example.demo001.entity.Order;
import com.example.demo001.entity.User;
import com.example.demo001.service.NotificationService;
import com.example.demo001.service.OrderService;
import com.example.demo001.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/orders")
public class ApiOrderController {

    private static final int DEFAULT_PAGE_SIZE = 10;

    private final OrderService orderService;
    private final ProductService productService;
    private final NotificationService notificationService;

    public ApiOrderController(OrderService orderService,
                              ProductService productService,
                              NotificationService notificationService) {
        this.orderService = orderService;
        this.productService = productService;
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> list(@RequestParam(required = false) Integer status,
                                                                         @RequestParam(defaultValue = "1") Integer page,
                                                                         HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }

        int safePage = page == null || page < 1 ? 1 : page;
        Page<Order> result = orderService.getOrdersForUser(user.getId(), status, safePage, DEFAULT_PAGE_SIZE);
        PageResponse<OrderResponse> response = new PageResponse<>(
                result.getRecords().stream().map(order -> OrderResponse.from(order, user.getId())).toList(),
                result.getTotal(),
                result.getCurrent(),
                result.getPages()
        );
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> create(@RequestBody CreateOrderRequest request,
                                                             HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        if (request.productId() == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("productId is required"));
        }

        try {
            Order order = orderService.createOrder(request.productId(), user.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.ok("order created", OrderResponse.from(order, user.getId())));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{orderId}/pay")
    public ResponseEntity<ApiResponse<OrderResponse>> pay(@PathVariable Long orderId,
                                                          @RequestBody PayOrderRequest request,
                                                          HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        Order order = orderService.getOrderById(orderId);
        if (!isBuyer(order, user) || order.getStatus() != TradeStatus.ORDER_WAIT_PAY) {
            return ApiSessionSupport.forbidden("only buyer can pay a waiting-payment order");
        }
        if (!"wechat".equals(request.payMethod()) && !"alipay".equals(request.payMethod())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("payMethod must be wechat or alipay"));
        }

        orderService.updateOrderStatus(orderId, TradeStatus.ORDER_WAIT_SHIP);
        notificationService.notifyUser(order.getSellerId(), "order", "买家已付款",
                "订单 " + order.getOrderSn() + " 已付款，请尽快发货。", orderId);
        return updatedOrder(orderId, user.getId(), "payment success");
    }

    @PostMapping("/{orderId}/ship")
    public ResponseEntity<ApiResponse<OrderResponse>> ship(@PathVariable Long orderId, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        Order order = orderService.getOrderById(orderId);
        if (order == null || !order.getSellerId().equals(user.getId()) || order.getStatus() != TradeStatus.ORDER_WAIT_SHIP) {
            return ApiSessionSupport.forbidden("only seller can ship a waiting-ship order");
        }

        orderService.updateOrderStatus(orderId, TradeStatus.ORDER_WAIT_RECEIVE);
        notificationService.notifyUser(order.getBuyerId(), "order", "卖家已发货",
                "订单 " + order.getOrderSn() + " 已发货，请收到商品后确认收货。", orderId);
        return updatedOrder(orderId, user.getId(), "ship success");
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancel(@PathVariable Long orderId, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        Order order = orderService.getOrderById(orderId);
        if (!isBuyer(order, user) || order.getStatus() > TradeStatus.ORDER_WAIT_SHIP) {
            return ApiSessionSupport.forbidden("only buyer can cancel a pending order");
        }

        orderService.updateOrderStatus(orderId, TradeStatus.ORDER_CANCELED);
        notificationService.notifyUser(order.getSellerId(), "order", "订单已取消",
                "买家取消了订单 " + order.getOrderSn() + "。", orderId);
        return updatedOrder(orderId, user.getId(), "cancel success");
    }

    @PostMapping("/{orderId}/confirm")
    public ResponseEntity<ApiResponse<OrderResponse>> confirm(@PathVariable Long orderId, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        Order order = orderService.getOrderById(orderId);
        if (!isBuyer(order, user) || order.getStatus() != TradeStatus.ORDER_WAIT_RECEIVE) {
            return ApiSessionSupport.forbidden("only buyer can confirm a waiting-receive order");
        }

        orderService.updateOrderStatus(orderId, TradeStatus.ORDER_FINISHED);
        productService.updateProductStatus(order.getProductId(), TradeStatus.PRODUCT_SOLD);
        notificationService.notifyUser(order.getSellerId(), "order", "买家已确认收货",
                "订单 " + order.getOrderSn() + " 已完成，买家可以评价本次交易。", orderId);
        return updatedOrder(orderId, user.getId(), "confirm success");
    }

    private ResponseEntity<ApiResponse<OrderResponse>> updatedOrder(Long orderId, Long currentUserId, String message) {
        Order updated = orderService.getOrderById(orderId);
        return ResponseEntity.ok(ApiResponse.ok(message, OrderResponse.from(updated, currentUserId)));
    }

    private boolean isBuyer(Order order, User user) {
        return order != null && user != null && order.getBuyerId().equals(user.getId());
    }

    public record CreateOrderRequest(Long productId) {
    }

    public record PayOrderRequest(String payMethod) {
    }

    public record OrderResponse(
            Long id,
            String orderSn,
            Long productId,
            String productTitle,
            String productImage,
            String productPlace,
            Long buyerId,
            String buyerName,
            Long sellerId,
            String sellerName,
            BigDecimal amount,
            Integer status,
            String statusText,
            boolean currentUserIsBuyer,
            boolean currentUserIsSeller,
            LocalDateTime createTime,
            LocalDateTime updateTime,
            Boolean reviewed,
            Integer reviewRating,
            String reviewContent
    ) {
        public static OrderResponse from(Order order, Long currentUserId) {
            return new OrderResponse(
                    order.getId(),
                    order.getOrderSn(),
                    order.getProductId(),
                    order.getProductTitle(),
                    order.getProductImage(),
                    order.getProductPlace(),
                    order.getBuyerId(),
                    order.getBuyerName(),
                    order.getSellerId(),
                    order.getSellerName(),
                    order.getAmount(),
                    order.getStatus(),
                    statusText(order.getStatus()),
                    order.getBuyerId().equals(currentUserId),
                    order.getSellerId().equals(currentUserId),
                    order.getCreateTime(),
                    order.getUpdateTime(),
                    order.getReviewed(),
                    order.getReviewRating(),
                    order.getReviewContent()
            );
        }

        private static String statusText(Integer status) {
            if (status == null) {
                return "Unknown";
            }
            return switch (status) {
                case TradeStatus.ORDER_WAIT_PAY -> "Waiting payment";
                case TradeStatus.ORDER_WAIT_SHIP -> "Waiting shipment";
                case TradeStatus.ORDER_WAIT_RECEIVE -> "Waiting receipt";
                case TradeStatus.ORDER_FINISHED -> "Finished";
                case TradeStatus.ORDER_CANCELED -> "Canceled";
                default -> "Unknown";
            };
        }
    }
}
