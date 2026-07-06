package com.example.demo001.api;

import com.example.demo001.common.TradeStatus;
import com.example.demo001.entity.BargainOffer;
import com.example.demo001.entity.Order;
import com.example.demo001.entity.Product;
import com.example.demo001.entity.User;
import com.example.demo001.service.BargainOfferService;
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
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/offers")
public class ApiBargainOfferController {

    private final BargainOfferService bargainOfferService;
    private final ProductService productService;
    private final OrderService orderService;
    private final NotificationService notificationService;

    public ApiBargainOfferController(BargainOfferService bargainOfferService,
                                     ProductService productService,
                                     OrderService orderService,
                                     NotificationService notificationService) {
        this.bargainOfferService = bargainOfferService;
        this.productService = productService;
        this.orderService = orderService;
        this.notificationService = notificationService;
    }

    @GetMapping("/mine")
    public ResponseEntity<ApiResponse<List<OfferResponse>>> mine(HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        return ResponseEntity.ok(ApiResponse.ok(bargainOfferService.getOffersForUser(user.getId())
                .stream()
                .map(OfferResponse::from)
                .toList()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OfferResponse>> create(@RequestBody CreateOfferRequest request,
                                                             HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        if (request.productId() == null || request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body(ApiResponse.error("productId and positive amount are required"));
        }

        Product product = productService.getDetail(request.productId());
        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("product not found"));
        }
        if (product.getStatus() == null || product.getStatus() != TradeStatus.PRODUCT_ON_SALE) {
            return ResponseEntity.badRequest().body(ApiResponse.error("product is not on sale"));
        }
        if (product.getUserId().equals(user.getId())) {
            return ApiSessionSupport.forbidden("cannot bargain for your own product");
        }

        BargainOffer offer = new BargainOffer();
        offer.setProductId(product.getId());
        offer.setBuyerId(user.getId());
        offer.setSellerId(product.getUserId());
        offer.setAmount(request.amount());
        offer.setMessage(trimToNull(request.message()));
        offer.setStatus(TradeStatus.OFFER_PENDING);
        bargainOfferService.createOffer(offer);
        notificationService.notifyUser(product.getUserId(), "offer", "收到新的议价",
                user.getUsername() + " 对《" + product.getTitle() + "》出价 ￥" + request.amount() + "。", offer.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("offer created", OfferResponse.from(bargainOfferService.getById(offer.getId()))));
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<OfferResponse>> accept(@PathVariable Long id,
                                                             @RequestBody(required = false) HandleOfferRequest request,
                                                             HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        BargainOffer offer = bargainOfferService.getById(id);
        if (offer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("offer not found"));
        }
        if (!offer.getSellerId().equals(user.getId())) {
            return ApiSessionSupport.forbidden("only seller can accept this offer");
        }
        if (offer.getStatus() != TradeStatus.OFFER_PENDING) {
            return ResponseEntity.badRequest().body(ApiResponse.error("offer already handled"));
        }

        Order order = orderService.createOrder(offer.getProductId(), offer.getBuyerId(), offer.getAmount());
        bargainOfferService.updateOfferStatus(id, TradeStatus.OFFER_ACCEPTED, replyOf(request), order.getId());
        notificationService.notifyUser(offer.getBuyerId(), "offer", "卖家接受了你的议价",
                "你的出价已被接受，订单 " + order.getOrderSn() + " 已生成，请及时付款。", order.getId());
        return ResponseEntity.ok(ApiResponse.ok("offer accepted", OfferResponse.from(bargainOfferService.getById(id))));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<OfferResponse>> reject(@PathVariable Long id,
                                                             @RequestBody(required = false) HandleOfferRequest request,
                                                             HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        BargainOffer offer = bargainOfferService.getById(id);
        if (offer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("offer not found"));
        }
        if (!offer.getSellerId().equals(user.getId())) {
            return ApiSessionSupport.forbidden("only seller can reject this offer");
        }
        if (offer.getStatus() != TradeStatus.OFFER_PENDING) {
            return ResponseEntity.badRequest().body(ApiResponse.error("offer already handled"));
        }

        bargainOfferService.updateOfferStatus(id, TradeStatus.OFFER_REJECTED, replyOf(request), null);
        notificationService.notifyUser(offer.getBuyerId(), "offer", "卖家暂未接受议价",
                "你对《" + offer.getProductTitle() + "》的出价暂未被接受。", id);
        return ResponseEntity.ok(ApiResponse.ok("offer rejected", OfferResponse.from(bargainOfferService.getById(id))));
    }

    private String replyOf(HandleOfferRequest request) {
        return request == null ? null : trimToNull(request.reply());
    }

    private String trimToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    public record CreateOfferRequest(Long productId, BigDecimal amount, String message) {
    }

    public record HandleOfferRequest(String reply) {
    }

    public record OfferResponse(
            Long id,
            Long productId,
            String productTitle,
            String productImage,
            Long buyerId,
            String buyerName,
            Long sellerId,
            String sellerName,
            BigDecimal amount,
            String message,
            Integer status,
            String statusText,
            String sellerReply,
            Long orderId,
            LocalDateTime createTime,
            LocalDateTime updateTime
    ) {
        public static OfferResponse from(BargainOffer offer) {
            return new OfferResponse(
                    offer.getId(),
                    offer.getProductId(),
                    offer.getProductTitle(),
                    offer.getProductImage(),
                    offer.getBuyerId(),
                    offer.getBuyerName(),
                    offer.getSellerId(),
                    offer.getSellerName(),
                    offer.getAmount(),
                    offer.getMessage(),
                    offer.getStatus(),
                    statusText(offer.getStatus()),
                    offer.getSellerReply(),
                    offer.getOrderId(),
                    offer.getCreateTime(),
                    offer.getUpdateTime()
            );
        }

        private static String statusText(Integer status) {
            if (status == null) return "未知";
            return switch (status) {
                case TradeStatus.OFFER_PENDING -> "待卖家处理";
                case TradeStatus.OFFER_ACCEPTED -> "已接受";
                case TradeStatus.OFFER_REJECTED -> "已拒绝";
                default -> "未知";
            };
        }
    }
}
