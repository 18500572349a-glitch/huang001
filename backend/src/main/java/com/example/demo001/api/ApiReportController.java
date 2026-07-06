package com.example.demo001.api;

import com.example.demo001.common.TradeStatus;
import com.example.demo001.entity.Product;
import com.example.demo001.entity.Report;
import com.example.demo001.entity.User;
import com.example.demo001.mapper.ProductMapper;
import com.example.demo001.service.ReportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reports")
public class ApiReportController {

    private final ReportService reportService;
    private final ProductMapper productMapper;

    public ApiReportController(ReportService reportService, ProductMapper productMapper) {
        this.reportService = reportService;
        this.productMapper = productMapper;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReportResponse>> create(@RequestBody CreateReportRequest request,
                                                              HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        if (request.targetId() == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("targetId is required"));
        }
        if (request.targetType() != null && request.targetType() != TradeStatus.REPORT_TARGET_PRODUCT) {
            return ResponseEntity.badRequest().body(ApiResponse.error("only product reports are supported"));
        }
        if (isBlank(request.reason())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("reason is required"));
        }
        Product product = productMapper.selectById(request.targetId());
        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("product not found"));
        }

        Report report = reportService.createProductReport(
                user.getId(),
                product.getId(),
                request.reason().trim(),
                trimToNull(request.detail())
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("report submitted", ReportResponse.from(report)));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trimToNull(String value) {
        return isBlank(value) ? null : value.trim();
    }

    public record CreateReportRequest(Integer targetType, Long targetId, String reason, String detail) {
    }

    public record ReportResponse(
            Long id,
            Long reportUserId,
            Integer targetType,
            Long targetId,
            String reason,
            String detail,
            Integer status,
            LocalDateTime createTime
    ) {
        public static ReportResponse from(Report report) {
            return new ReportResponse(
                    report.getId(),
                    report.getReportUserId(),
                    report.getTargetType(),
                    report.getTargetId(),
                    report.getReason(),
                    report.getDetail(),
                    report.getStatus(),
                    report.getCreateTime()
            );
        }
    }
}
