package com.example.demo001.api;

import com.example.demo001.entity.Cart;
import com.example.demo001.entity.User;
import com.example.demo001.service.CartService;
import com.example.demo001.service.OrderService;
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
import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class ApiCartController {

    private final CartService cartService;
    private final OrderService orderService;

    public ApiCartController(CartService cartService, OrderService orderService) {
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> list(HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }

        List<CartItemResponse> items = cartService.getCartByUser(user.getId()).stream()
                .map(CartItemResponse::from)
                .toList();
        BigDecimal total = items.stream()
                .map(item -> item.price().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return ResponseEntity.ok(ApiResponse.ok(new CartResponse(items, total)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> add(@RequestBody CartMutationRequest request, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        if (request.productId() == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("productId is required"));
        }
        int quantity = request.quantity() == null || request.quantity() < 1 ? 1 : request.quantity();
        cartService.addToCart(user.getId(), request.productId(), quantity);
        return ResponseEntity.ok(ApiResponse.ok("cart item added", null));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> update(@PathVariable Long productId,
                                                    @RequestBody CartMutationRequest request,
                                                    HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        if (request.quantity() == null || request.quantity() < 1) {
            cartService.removeFromCart(user.getId(), productId);
        } else {
            cartService.updateQuantity(user.getId(), productId, request.quantity());
        }
        return ResponseEntity.ok(ApiResponse.ok("cart item updated", null));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> remove(@PathVariable Long productId, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        cartService.removeFromCart(user.getId(), productId);
        return ResponseEntity.ok(ApiResponse.ok("cart item removed", null));
    }

    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<Void>> checkout(@RequestBody CheckoutRequest request, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        if (request.productIds() == null || request.productIds().isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("productIds are required"));
        }

        try {
            orderService.createOrders(request.productIds(), user.getId());
            request.productIds().forEach(productId -> cartService.removeFromCart(user.getId(), productId));
            return ResponseEntity.ok(ApiResponse.ok("checkout success", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    public record CartMutationRequest(Long productId, Integer quantity) {
    }

    public record CheckoutRequest(List<Long> productIds) {
    }

    public record CartResponse(List<CartItemResponse> items, BigDecimal total) {
    }

    public record CartItemResponse(
            Long id,
            Long productId,
            Integer quantity,
            String productTitle,
            String productPlace,
            String productImage,
            BigDecimal price
    ) {
        public static CartItemResponse from(Cart cart) {
            return new CartItemResponse(
                    cart.getId(),
                    cart.getProductId(),
                    cart.getQuantity(),
                    cart.getProductTitle(),
                    cart.getProductPlace(),
                    cart.getProductImage(),
                    cart.getPrice() == null ? BigDecimal.ZERO : cart.getPrice()
            );
        }
    }
}
