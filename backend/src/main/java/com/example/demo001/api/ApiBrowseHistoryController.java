package com.example.demo001.api;

import com.example.demo001.entity.BrowseHistory;
import com.example.demo001.entity.Product;
import com.example.demo001.entity.User;
import com.example.demo001.mapper.ProductMapper;
import com.example.demo001.service.BrowseHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/browse-history")
public class ApiBrowseHistoryController {

    private final BrowseHistoryService browseHistoryService;
    private final ProductMapper productMapper;

    public ApiBrowseHistoryController(BrowseHistoryService browseHistoryService, ProductMapper productMapper) {
        this.browseHistoryService = browseHistoryService;
        this.productMapper = productMapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BrowseHistoryResponse>>> recent(HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        List<BrowseHistoryResponse> records = browseHistoryService.getRecent(user.getId(), 6).stream()
                .map(this::toResponse)
                .filter(Objects::nonNull)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(records));
    }

    private BrowseHistoryResponse toResponse(BrowseHistory history) {
        Product product = productMapper.selectById(history.getProductId());
        if (product == null) {
            return null;
        }
        return new BrowseHistoryResponse(
                ApiProductController.ProductCardResponse.from(product, null),
                history.getCreateTime()
        );
    }

    public record BrowseHistoryResponse(
            ApiProductController.ProductCardResponse product,
            LocalDateTime viewedAt
    ) {
    }
}
