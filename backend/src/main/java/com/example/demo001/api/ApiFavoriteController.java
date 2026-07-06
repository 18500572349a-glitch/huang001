package com.example.demo001.api;

import com.example.demo001.entity.Favorite;
import com.example.demo001.entity.User;
import com.example.demo001.service.FavoriteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/favorites")
public class ApiFavoriteController {

    private final FavoriteService favoriteService;

    public ApiFavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FavoriteResponse>>> list(HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        return ResponseEntity.ok(ApiResponse.ok(
                favoriteService.getFavoritesByUser(user.getId()).stream().map(FavoriteResponse::from).toList()
        ));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> add(@RequestBody FavoriteRequest request, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        if (request.productId() == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("productId is required"));
        }
        favoriteService.addFavorite(user.getId(), request.productId());
        return ResponseEntity.ok(ApiResponse.ok("favorite added", null));
    }

    @PostMapping("/toggle")
    public ResponseEntity<ApiResponse<Boolean>> toggle(@RequestBody FavoriteRequest request, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        if (request.productId() == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("productId is required"));
        }

        boolean favorited = favoriteService.isFavorited(user.getId(), request.productId());
        if (favorited) {
            favoriteService.removeFavorite(user.getId(), request.productId());
            return ResponseEntity.ok(ApiResponse.ok("favorite removed", false));
        }

        favoriteService.addFavorite(user.getId(), request.productId());
        return ResponseEntity.ok(ApiResponse.ok("favorite added", true));
    }

    @GetMapping("/{productId}/check")
    public ResponseEntity<ApiResponse<Boolean>> check(@PathVariable Long productId, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        return ResponseEntity.ok(ApiResponse.ok(favoriteService.isFavorited(user.getId(), productId)));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> remove(@PathVariable Long productId, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        favoriteService.removeFavorite(user.getId(), productId);
        return ResponseEntity.ok(ApiResponse.ok("favorite removed", null));
    }

    public record FavoriteRequest(Long productId) {
    }

    public record FavoriteResponse(
            Long id,
            Long productId,
            String productTitle,
            BigDecimal productPrice,
            String productImage,
            LocalDateTime createTime
    ) {
        public static FavoriteResponse from(Favorite favorite) {
            return new FavoriteResponse(
                    favorite.getId(),
                    favorite.getProductId(),
                    favorite.getProductTitle(),
                    favorite.getProductPrice(),
                    favorite.getProductImage(),
                    favorite.getCreateTime()
            );
        }
    }
}
