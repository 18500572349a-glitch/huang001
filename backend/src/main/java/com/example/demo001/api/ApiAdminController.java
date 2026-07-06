package com.example.demo001.api;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo001.common.TradeStatus;
import com.example.demo001.entity.Admin;
import com.example.demo001.entity.Category;
import com.example.demo001.entity.Order;
import com.example.demo001.entity.Product;
import com.example.demo001.entity.RefundRequest;
import com.example.demo001.entity.Report;
import com.example.demo001.entity.User;
import com.example.demo001.mapper.CategoryMapper;
import com.example.demo001.mapper.OrderMapper;
import com.example.demo001.mapper.ProductMapper;
import com.example.demo001.mapper.UserMapper;
import com.example.demo001.service.AdminService;
import com.example.demo001.service.NotificationService;
import com.example.demo001.service.RefundRequestService;
import com.example.demo001.service.ReportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class ApiAdminController {

    private static final int PAGE_SIZE = 15;

    private final AdminService adminService;
    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;
    private final CategoryMapper categoryMapper;
    private final ReportService reportService;
    private final RefundRequestService refundRequestService;
    private final NotificationService notificationService;

    public ApiAdminController(AdminService adminService,
                              UserMapper userMapper,
                              ProductMapper productMapper,
                              OrderMapper orderMapper,
                              CategoryMapper categoryMapper,
                              ReportService reportService,
                              RefundRequestService refundRequestService,
                              NotificationService notificationService) {
        this.adminService = adminService;
        this.userMapper = userMapper;
        this.productMapper = productMapper;
        this.orderMapper = orderMapper;
        this.categoryMapper = categoryMapper;
        this.reportService = reportService;
        this.refundRequestService = refundRequestService;
        this.notificationService = notificationService;
    }

    @GetMapping("/auth/session")
    public ApiResponse<AdminResponse> session(HttpSession session) {
        Admin admin = ApiSessionSupport.currentAdmin(session);
        return ApiResponse.ok(admin == null ? null : AdminResponse.from(admin));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<ApiResponse<AdminResponse>> login(@RequestBody AdminLoginRequest request,
                                                            HttpSession session) {
        if (isBlank(request.username()) || isBlank(request.password())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("username and password are required"));
        }

        Admin admin = adminService.login(request.username().trim(), request.password());
        if (admin == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("invalid admin credentials"));
        }

        session.setAttribute("admin", admin);
        adminService.updateLastLoginTime(admin.getId());
        return ResponseEntity.ok(ApiResponse.ok("admin login success", AdminResponse.from(admin)));
    }

    @PostMapping("/auth/logout")
    public ApiResponse<Void> logout(HttpSession session) {
        session.removeAttribute("admin");
        return ApiResponse.ok("admin logout success", null);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> dashboard(HttpSession session) {
        if (ApiSessionSupport.currentAdmin(session) == null) {
            return ApiSessionSupport.adminUnauthorized();
        }

        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        AdminDashboardResponse response = new AdminDashboardResponse(
                userMapper.selectCount(null),
                userMapper.selectCount(new LambdaQueryWrapper<User>().ge(User::getCreateTime, todayStart)),
                productMapper.selectCount(null),
                productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getStatus, TradeStatus.PRODUCT_PENDING_AUDIT)),
                reportService.countByStatus(TradeStatus.REPORT_PENDING),
                refundRequestService.countByStatus(TradeStatus.REFUND_PENDING),
                orderMapper.selectCount(null),
                orderMapper.selectCount(new LambdaQueryWrapper<Order>().ge(Order::getCreateTime, todayStart)),
                finishedAmount(),
                categoryStats()
        );
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<PageResponse<UserAdminResponse>>> users(@RequestParam(defaultValue = "1") Integer page,
                                                                              @RequestParam(required = false) String keyword,
                                                                              HttpSession session) {
        if (ApiSessionSupport.currentAdmin(session) == null) {
            return ApiSessionSupport.adminUnauthorized();
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (!isBlank(keyword)) {
            wrapper.like(User::getUsername, keyword.trim()).or().like(User::getStudentId, keyword.trim());
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> result = userMapper.selectPage(new Page<>(safePage(page), PAGE_SIZE), wrapper);
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(
                result.getRecords().stream().map(UserAdminResponse::from).toList(),
                result.getTotal(),
                result.getCurrent(),
                result.getPages()
        )));
    }

    @PostMapping("/users/{userId}/status")
    public ResponseEntity<ApiResponse<Void>> updateUserStatus(@PathVariable Long userId,
                                                              @RequestBody StatusRequest request,
                                                              HttpSession session) {
        if (ApiSessionSupport.currentAdmin(session) == null) {
            return ApiSessionSupport.adminUnauthorized();
        }
        if (request.status() == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("status is required"));
        }
        userMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, userId)
                .set(User::getStatus, request.status()));
        return ResponseEntity.ok(ApiResponse.ok("user status updated", null));
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<PageResponse<AdminProductResponse>>> products(@RequestParam(defaultValue = "1") Integer page,
                                                                                    @RequestParam(required = false) String keyword,
                                                                                    HttpSession session) {
        if (ApiSessionSupport.currentAdmin(session) == null) {
            return ApiSessionSupport.adminUnauthorized();
        }

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (!isBlank(keyword)) {
            wrapper.like(Product::getTitle, keyword.trim());
        }
        wrapper.orderByDesc(Product::getCreateTime);
        Page<Product> result = productMapper.selectPage(new Page<>(safePage(page), PAGE_SIZE), wrapper);
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(
                result.getRecords().stream().map(this::adminProduct).toList(),
                result.getTotal(),
                result.getCurrent(),
                result.getPages()
        )));
    }

    @PostMapping("/products/{productId}/audit")
    public ResponseEntity<ApiResponse<Void>> auditProduct(@PathVariable Long productId,
                                                          @RequestBody StatusRequest request,
                                                          HttpSession session) {
        if (ApiSessionSupport.currentAdmin(session) == null) {
            return ApiSessionSupport.adminUnauthorized();
        }
        if (request.status() == null
                || (request.status() != TradeStatus.PRODUCT_ON_SALE && request.status() != TradeStatus.PRODUCT_OFF_SHELF)) {
            return ResponseEntity.badRequest().body(ApiResponse.error("invalid product audit status"));
        }
        Product product = productMapper.selectById(productId);
        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("product not found"));
        }
        productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, productId)
                .set(Product::getStatus, request.status()));
        boolean approved = request.status() == TradeStatus.PRODUCT_ON_SALE;
        notificationService.notifyUser(
                product.getUserId(),
                "audit",
                approved ? "商品审核通过" : "商品审核未通过",
                "商品《" + product.getTitle() + "》" + (approved ? "已上架。" : "未通过审核，请修改后重新提交。"),
                productId
        );
        return ResponseEntity.ok(ApiResponse.ok("product audit updated", null));
    }

    @PostMapping("/products/{productId}/featured")
    public ResponseEntity<ApiResponse<Void>> updateProductFeatured(@PathVariable Long productId,
                                                                   @RequestBody FeaturedRequest request,
                                                                   HttpSession session) {
        if (ApiSessionSupport.currentAdmin(session) == null) {
            return ApiSessionSupport.adminUnauthorized();
        }
        Product product = productMapper.selectById(productId);
        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("product not found"));
        }
        if (request.hotFlag() == null && request.recommendFlag() == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("hotFlag or recommendFlag is required"));
        }
        LambdaUpdateWrapper<Product> wrapper = new LambdaUpdateWrapper<Product>().eq(Product::getId, productId);
        if (request.hotFlag() != null) {
            wrapper.set(Product::getHotFlag, request.hotFlag());
        }
        if (request.recommendFlag() != null) {
            wrapper.set(Product::getRecommendFlag, request.recommendFlag());
        }
        productMapper.update(null, wrapper);
        return ResponseEntity.ok(ApiResponse.ok("product featured flags updated", null));
    }

    @DeleteMapping("/products/{productId}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long productId, HttpSession session) {
        if (ApiSessionSupport.currentAdmin(session) == null) {
            return ApiSessionSupport.adminUnauthorized();
        }
        productMapper.deleteById(productId);
        return ResponseEntity.ok(ApiResponse.ok("product deleted", null));
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<PageResponse<ApiOrderController.OrderResponse>>> orders(@RequestParam(defaultValue = "1") Integer page,
                                                                                              @RequestParam(required = false) Integer status,
                                                                                              HttpSession session) {
        if (ApiSessionSupport.currentAdmin(session) == null) {
            return ApiSessionSupport.adminUnauthorized();
        }

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        Page<Order> result = orderMapper.selectPage(new Page<>(safePage(page), PAGE_SIZE), wrapper);
        result.getRecords().forEach(this::fillOrderDisplayInfo);
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(
                result.getRecords().stream().map(order -> ApiOrderController.OrderResponse.from(order, order.getBuyerId())).toList(),
                result.getTotal(),
                result.getCurrent(),
                result.getPages()
        )));
    }

    @GetMapping("/reports")
    public ResponseEntity<ApiResponse<PageResponse<AdminReportResponse>>> reports(@RequestParam(defaultValue = "1") Integer page,
                                                                                  @RequestParam(required = false) Integer status,
                                                                                  HttpSession session) {
        if (ApiSessionSupport.currentAdmin(session) == null) {
            return ApiSessionSupport.adminUnauthorized();
        }

        Page<Report> result = reportService.getReports(status, safePage(page), PAGE_SIZE);
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(
                result.getRecords().stream().map(this::adminReport).toList(),
                result.getTotal(),
                result.getCurrent(),
                result.getPages()
        )));
    }

    @GetMapping("/refunds")
    public ResponseEntity<ApiResponse<PageResponse<AdminRefundResponse>>> refunds(@RequestParam(defaultValue = "1") Integer page,
                                                                                  @RequestParam(required = false) Integer status,
                                                                                  HttpSession session) {
        if (ApiSessionSupport.currentAdmin(session) == null) {
            return ApiSessionSupport.adminUnauthorized();
        }

        Page<RefundRequest> result = refundRequestService.getRequests(status, safePage(page), PAGE_SIZE);
        return ResponseEntity.ok(ApiResponse.ok(new PageResponse<>(
                result.getRecords().stream().map(AdminRefundResponse::from).toList(),
                result.getTotal(),
                result.getCurrent(),
                result.getPages()
        )));
    }

    @PostMapping("/refunds/{refundId}/handle")
    public ResponseEntity<ApiResponse<Void>> handleRefund(@PathVariable Long refundId,
                                                          @RequestBody HandleRefundRequest request,
                                                          HttpSession session) {
        Admin admin = ApiSessionSupport.currentAdmin(session);
        if (admin == null) {
            return ApiSessionSupport.adminUnauthorized();
        }
        if (request.status() == null
                || (request.status() != TradeStatus.REFUND_APPROVED
                && request.status() != TradeStatus.REFUND_REJECTED
                && request.status() != TradeStatus.REFUND_RESOLVED)) {
            return ResponseEntity.badRequest().body(ApiResponse.error("invalid refund status"));
        }
        RefundRequest refund = refundRequestService.getById(refundId);
        if (refund == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("refund request not found"));
        }
        refundRequestService.updateStatus(refundId, request.status(), trimToNull(request.handleNote()));
        if (request.status() == TradeStatus.REFUND_APPROVED) {
            orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                    .eq(Order::getId, refund.getOrderId())
                    .set(Order::getStatus, TradeStatus.ORDER_CANCELED)
                    .set(Order::getUpdateTime, LocalDateTime.now()));
        }
        notificationService.notifyUser(
                refund.getApplicantId(),
                "refund",
                "平台已处理退款/纠纷",
                "管理员已处理你的退款/纠纷申请。",
                refundId
        );
        return ResponseEntity.ok(ApiResponse.ok("refund handled", null));
    }

    @PostMapping("/reports/{reportId}/handle")
    public ResponseEntity<ApiResponse<Void>> handleReport(@PathVariable Long reportId,
                                                          @RequestBody HandleReportRequest request,
                                                          HttpSession session) {
        Admin admin = ApiSessionSupport.currentAdmin(session);
        if (admin == null) {
            return ApiSessionSupport.adminUnauthorized();
        }
        if (request.status() == null
                || (request.status() != TradeStatus.REPORT_HANDLED && request.status() != TradeStatus.REPORT_REJECTED)) {
            return ResponseEntity.badRequest().body(ApiResponse.error("invalid report status"));
        }
        Report report = reportService.getById(reportId);
        if (report == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("report not found"));
        }

        reportService.handleReport(reportId, request.status(), trimToNull(request.handleNote()), admin.getId());
        notificationService.notifyUser(
                report.getReportUserId(),
                "report",
                request.status() == TradeStatus.REPORT_HANDLED ? "举报已处理" : "举报已驳回",
                "你提交的举报已由管理员处理。",
                reportId
        );
        return ResponseEntity.ok(ApiResponse.ok("report handled", null));
    }

    private BigDecimal finishedAmount() {
        return orderMapper.selectList(new LambdaQueryWrapper<Order>().eq(Order::getStatus, TradeStatus.ORDER_FINISHED))
                .stream()
                .map(Order::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<CategoryStatResponse> categoryStats() {
        List<CategoryStatResponse> stats = new ArrayList<>();
        for (Category category : categoryMapper.selectList(null)) {
            long count = productMapper.selectCount(
                    new LambdaQueryWrapper<Product>().eq(Product::getCategoryId, category.getId())
            );
            stats.add(new CategoryStatResponse(category.getName(), count));
        }
        return stats;
    }

    private AdminProductResponse adminProduct(Product product) {
        User seller = product.getUserId() == null ? null : userMapper.selectById(product.getUserId());
        return new AdminProductResponse(
                product.getId(),
                product.getTitle(),
                product.getPrice(),
                product.getImageUrl(),
                product.getStatus(),
                product.getCategoryId(),
                product.getUserId(),
                seller == null ? null : seller.getUsername(),
                product.getHotFlag(),
                product.getRecommendFlag(),
                product.getCreateTime()
        );
    }

    private AdminReportResponse adminReport(Report report) {
        User reporter = userMapper.selectById(report.getReportUserId());
        Product product = report.getTargetType() == TradeStatus.REPORT_TARGET_PRODUCT
                ? productMapper.selectById(report.getTargetId())
                : null;
        return new AdminReportResponse(
                report.getId(),
                report.getReportUserId(),
                reporter == null ? null : reporter.getUsername(),
                report.getTargetType(),
                report.getTargetId(),
                product == null ? null : product.getTitle(),
                report.getReason(),
                report.getDetail(),
                report.getStatus(),
                report.getHandleNote(),
                report.getAdminId(),
                report.getCreateTime(),
                report.getHandleTime()
        );
    }

    private void fillOrderDisplayInfo(Order order) {
        Product product = productMapper.selectById(order.getProductId());
        if (product != null) {
            order.setProductTitle(product.getTitle());
            order.setProductPlace(product.getPlace());
            order.setProductImage(product.getImageUrl());
        }

        User buyer = userMapper.selectById(order.getBuyerId());
        if (buyer != null) {
            order.setBuyerName(buyer.getUsername());
        }

        User seller = userMapper.selectById(order.getSellerId());
        if (seller != null) {
            order.setSellerName(seller.getUsername());
        }
    }

    private int safePage(Integer page) {
        return page == null || page < 1 ? 1 : page;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trimToNull(String value) {
        return isBlank(value) ? null : value.trim();
    }

    public record AdminLoginRequest(String username, String password) {
    }

    public record StatusRequest(Integer status) {
    }

    public record FeaturedRequest(Boolean hotFlag, Boolean recommendFlag) {
    }

    public record HandleReportRequest(Integer status, String handleNote) {
    }

    public record HandleRefundRequest(Integer status, String handleNote) {
    }

    public record AdminResponse(Long id, String username, String nickname, Integer role, String avatar) {
        public static AdminResponse from(Admin admin) {
            return new AdminResponse(admin.getId(), admin.getUsername(), admin.getNickname(), admin.getRole(), admin.getAvatar());
        }
    }

    public record AdminDashboardResponse(
            long userCount,
            long todayNewUsers,
            long productCount,
            long pendingProducts,
            long pendingReports,
            long pendingRefunds,
            long orderCount,
            long todayOrders,
            BigDecimal totalAmount,
            List<CategoryStatResponse> categoryStats
    ) {
    }

    public record CategoryStatResponse(String name, long count) {
    }

    public record UserAdminResponse(
            Long id,
            String studentId,
            String username,
            String phone,
            String college,
            Integer status,
            LocalDateTime createTime
    ) {
        public static UserAdminResponse from(User user) {
            return new UserAdminResponse(
                    user.getId(),
                    user.getStudentId(),
                    user.getUsername(),
                    user.getPhone(),
                    user.getCollege(),
                    user.getStatus(),
                    user.getCreateTime()
            );
        }
    }

    public record AdminProductResponse(
            Long id,
            String title,
            BigDecimal price,
            String imageUrl,
            Integer status,
            Integer categoryId,
            Long sellerId,
            String sellerName,
            Boolean hotFlag,
            Boolean recommendFlag,
            LocalDateTime createTime
    ) {
    }

    public record AdminReportResponse(
            Long id,
            Long reportUserId,
            String reporterName,
            Integer targetType,
            Long targetId,
            String targetTitle,
            String reason,
            String detail,
            Integer status,
            String handleNote,
            Long adminId,
            LocalDateTime createTime,
            LocalDateTime handleTime
    ) {
    }

    public record AdminRefundResponse(
            Long id,
            Long orderId,
            Long productId,
            String productTitle,
            String buyerName,
            String sellerName,
            String applicantName,
            String type,
            String reason,
            String detail,
            Integer status,
            String statusText,
            String handleNote,
            LocalDateTime createTime,
            LocalDateTime updateTime
    ) {
        public static AdminRefundResponse from(RefundRequest request) {
            return new AdminRefundResponse(
                    request.getId(),
                    request.getOrderId(),
                    request.getProductId(),
                    request.getProductTitle(),
                    request.getBuyerName(),
                    request.getSellerName(),
                    request.getApplicantName(),
                    request.getType(),
                    request.getReason(),
                    request.getDetail(),
                    request.getStatus(),
                    ApiRefundController.RefundResponse.from(request).statusText(),
                    request.getHandleNote(),
                    request.getCreateTime(),
                    request.getUpdateTime()
            );
        }
    }
}
