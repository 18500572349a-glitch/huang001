package com.example.demo001.api;

import com.example.demo001.common.TradeStatus;
import com.example.demo001.entity.Order;
import com.example.demo001.entity.RefundRequest;
import com.example.demo001.entity.User;
import com.example.demo001.service.NotificationService;
import com.example.demo001.service.OrderService;
import com.example.demo001.service.RefundRequestService;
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
@RequestMapping("/api/refunds")
public class ApiRefundController {

    private final RefundRequestService refundRequestService;
    private final OrderService orderService;
    private final NotificationService notificationService;

    public ApiRefundController(RefundRequestService refundRequestService,
                               OrderService orderService,
                               NotificationService notificationService) {
        this.refundRequestService = refundRequestService;
        this.orderService = orderService;
        this.notificationService = notificationService;
    }

    @GetMapping("/mine")
    public ResponseEntity<ApiResponse<List<RefundResponse>>> mine(HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        return ResponseEntity.ok(ApiResponse.ok(refundRequestService.getRequestsForUser(user.getId())
                .stream()
                .map(RefundResponse::from)
                .toList()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RefundResponse>> create(@RequestBody CreateRefundRequest request,
                                                              HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        if (request.orderId() == null || isBlank(request.reason())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("orderId and reason are required"));
        }
        Order order = orderService.getOrderById(request.orderId());
        if (order == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("order not found"));
        }
        if (!order.getBuyerId().equals(user.getId()) && !order.getSellerId().equals(user.getId())) {
            return ApiSessionSupport.forbidden("only order participants can request refund or dispute");
        }
        if (order.getStatus() == TradeStatus.ORDER_CANCELED) {
            return ResponseEntity.badRequest().body(ApiResponse.error("canceled order cannot request refund"));
        }

        RefundRequest refund = new RefundRequest();
        refund.setOrderId(order.getId());
        refund.setProductId(order.getProductId());
        refund.setBuyerId(order.getBuyerId());
        refund.setSellerId(order.getSellerId());
        refund.setApplicantId(user.getId());
        refund.setType("dispute".equals(request.type()) ? "dispute" : "refund");
        refund.setReason(request.reason().trim());
        refund.setDetail(trimToNull(request.detail()));
        refund.setStatus(TradeStatus.REFUND_PENDING);
        refundRequestService.createRequest(refund);

        Long receiverId = order.getBuyerId().equals(user.getId()) ? order.getSellerId() : order.getBuyerId();
        notificationService.notifyUser(receiverId, "refund", "收到退款/纠纷申请",
                user.getUsername() + " 对订单 " + order.getOrderSn() + " 发起了" + typeText(refund.getType()) + "。", refund.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("refund request created", RefundResponse.from(refundRequestService.getById(refund.getId()))));
    }

    @PostMapping("/{id}/respond")
    public ResponseEntity<ApiResponse<RefundResponse>> respond(@PathVariable Long id,
                                                               @RequestBody HandleRefundRequest request,
                                                               HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        RefundRequest refund = refundRequestService.getById(id);
        if (refund == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("refund request not found"));
        }
        if (!refund.getSellerId().equals(user.getId())) {
            return ApiSessionSupport.forbidden("only seller can respond this request");
        }
        if (refund.getStatus() != TradeStatus.REFUND_PENDING) {
            return ResponseEntity.badRequest().body(ApiResponse.error("request already handled"));
        }
        if (request.status() == null
                || (request.status() != TradeStatus.REFUND_APPROVED && request.status() != TradeStatus.REFUND_REJECTED)) {
            return ResponseEntity.badRequest().body(ApiResponse.error("status must be approved or rejected"));
        }

        refundRequestService.updateStatus(id, request.status(), trimToNull(request.handleNote()));
        if (request.status() == TradeStatus.REFUND_APPROVED) {
            orderService.updateOrderStatus(refund.getOrderId(), TradeStatus.ORDER_CANCELED);
        }
        notificationService.notifyUser(refund.getApplicantId(), "refund",
                request.status() == TradeStatus.REFUND_APPROVED ? "退款/纠纷已同意" : "退款/纠纷被拒绝",
                "订单退款/纠纷申请已有处理结果。", id);
        return ResponseEntity.ok(ApiResponse.ok("refund request handled", RefundResponse.from(refundRequestService.getById(id))));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<RefundResponse>> cancel(@PathVariable Long id, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        RefundRequest refund = refundRequestService.getById(id);
        if (refund == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("refund request not found"));
        }
        if (!refund.getApplicantId().equals(user.getId())) {
            return ApiSessionSupport.forbidden("only applicant can cancel this request");
        }
        if (refund.getStatus() != TradeStatus.REFUND_PENDING) {
            return ResponseEntity.badRequest().body(ApiResponse.error("request already handled"));
        }
        refundRequestService.updateStatus(id, TradeStatus.REFUND_CANCELED, "申请人已取消");
        return ResponseEntity.ok(ApiResponse.ok("refund request canceled", RefundResponse.from(refundRequestService.getById(id))));
    }

    private String typeText(String type) {
        return "dispute".equals(type) ? "纠纷" : "退款";
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trimToNull(String value) {
        return isBlank(value) ? null : value.trim();
    }

    public record CreateRefundRequest(Long orderId, String type, String reason, String detail) {
    }

    public record HandleRefundRequest(Integer status, String handleNote) {
    }

    public record RefundResponse(
            Long id,
            Long orderId,
            Long productId,
            String productTitle,
            Long buyerId,
            String buyerName,
            Long sellerId,
            String sellerName,
            Long applicantId,
            String applicantName,
            String type,
            String typeText,
            String reason,
            String detail,
            Integer status,
            String statusText,
            String handleNote,
            LocalDateTime createTime,
            LocalDateTime updateTime
    ) {
        public static RefundResponse from(RefundRequest request) {
            return new RefundResponse(
                    request.getId(),
                    request.getOrderId(),
                    request.getProductId(),
                    request.getProductTitle(),
                    request.getBuyerId(),
                    request.getBuyerName(),
                    request.getSellerId(),
                    request.getSellerName(),
                    request.getApplicantId(),
                    request.getApplicantName(),
                    request.getType(),
                    "dispute".equals(request.getType()) ? "纠纷" : "退款",
                    request.getReason(),
                    request.getDetail(),
                    request.getStatus(),
                    statusText(request.getStatus()),
                    request.getHandleNote(),
                    request.getCreateTime(),
                    request.getUpdateTime()
            );
        }

        private static String statusText(Integer status) {
            if (status == null) return "未知";
            return switch (status) {
                case TradeStatus.REFUND_PENDING -> "待处理";
                case TradeStatus.REFUND_APPROVED -> "已同意";
                case TradeStatus.REFUND_REJECTED -> "已拒绝";
                case TradeStatus.REFUND_RESOLVED -> "平台已处理";
                case TradeStatus.REFUND_CANCELED -> "已取消";
                default -> "未知";
            };
        }
    }
}
