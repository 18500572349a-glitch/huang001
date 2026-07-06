package com.example.demo001.api;

import com.example.demo001.common.TradeStatus;
import com.example.demo001.entity.User;
import com.example.demo001.service.FavoriteService;
import com.example.demo001.service.OrderService;
import com.example.demo001.service.ProductService;
import com.example.demo001.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/api/profile")
public class ApiProfileController {

    private final ProductService productService;
    private final OrderService orderService;
    private final FavoriteService favoriteService;
    private final UserService userService;

    public ApiProfileController(ProductService productService,
                                OrderService orderService,
                                FavoriteService favoriteService,
                                UserService userService) {
        this.productService = productService;
        this.orderService = orderService;
        this.favoriteService = favoriteService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ProfileResponse>> profile(HttpSession session) {
        User current = ApiSessionSupport.currentUser(session);
        if (current == null) {
            return ApiSessionSupport.unauthorized();
        }

        User user = userService.getUserById(current.getId());
        if (user == null) {
            session.removeAttribute("user");
            return ApiSessionSupport.unauthorized();
        }
        session.setAttribute("user", user);
        return ResponseEntity.ok(ApiResponse.ok(ProfileResponse.from(user, stats(user.getId()))));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ApiAuthController.UserResponse>> update(@RequestParam String username,
                                                                              @RequestParam(required = false) String phone,
                                                                              @RequestParam(required = false) String college,
                                                                              @RequestParam(required = false) String dormitory,
                                                                              @RequestParam(required = false) String address,
                                                                              @RequestParam(required = false) String oldPassword,
                                                                              @RequestParam(required = false) String newPassword,
                                                                              @RequestParam(required = false) MultipartFile avatarFile,
                                                                              HttpSession session) {
        User current = ApiSessionSupport.currentUser(session);
        if (current == null) {
            return ApiSessionSupport.unauthorized();
        }
        if (username == null || username.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("昵称不能为空"));
        }

        User user = userService.getUserById(current.getId());
        if (user == null) {
            session.removeAttribute("user");
            return ApiSessionSupport.unauthorized();
        }

        user.setUsername(username.trim());
        user.setPhone(trimToNull(phone));
        user.setCollege(trimToNull(college));
        user.setDormitory(trimToNull(dormitory));
        user.setAddress(trimToNull(address));

        if (newPassword != null && !newPassword.isBlank()) {
            if (oldPassword == null || oldPassword.isBlank()) {
                return ResponseEntity.badRequest().body(ApiResponse.error("修改密码需要填写旧密码"));
            }
            if (!md5(oldPassword).equals(user.getPassword())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("旧密码错误"));
            }
            if (newPassword.length() < 6) {
                return ResponseEntity.badRequest().body(ApiResponse.error("新密码至少需要 6 位"));
            }
            user.setPassword(md5(newPassword));
        }

        try {
            String avatar = saveAvatar(avatarFile);
            if (avatar != null) {
                user.setAvatar(avatar);
            }
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("头像上传失败：" + e.getMessage()));
        }

        if (!userService.updateUser(user)) {
            return ResponseEntity.badRequest().body(ApiResponse.error("资料更新失败"));
        }

        session.setAttribute("user", user);
        return ResponseEntity.ok(ApiResponse.ok("资料已更新", ApiAuthController.UserResponse.from(user)));
    }

    private ProfileStatsResponse stats(Long userId) {
        return new ProfileStatsResponse(
                productService.countByUser(userId),
                productService.countSoldByUser(userId),
                favoriteService.countByUser(userId),
                orderService.countOrdersByUserAndStatus(userId, TradeStatus.ORDER_WAIT_PAY),
                orderService.countSellerOrdersByStatus(userId, TradeStatus.ORDER_WAIT_SHIP),
                orderService.countOrdersByUserAndStatus(userId, TradeStatus.ORDER_WAIT_RECEIVE)
        );
    }

    private String saveAvatar(MultipartFile avatarFile) throws IOException {
        if (avatarFile == null || avatarFile.isEmpty()) {
            return null;
        }

        File uploadDir = new File(System.getProperty("user.dir"), "uploads/avatars");
        if (!uploadDir.exists() && !uploadDir.mkdirs()) {
            throw new IOException("无法创建头像目录");
        }

        String fileName = UUID.randomUUID() + extensionOf(avatarFile.getOriginalFilename());
        avatarFile.transferTo(new File(uploadDir, fileName));
        return "/uploads/avatars/" + fileName;
    }

    private String extensionOf(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            return "";
        }
        return originalFilename.substring(originalFilename.lastIndexOf("."));
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private String md5(String value) {
        return DigestUtils.md5DigestAsHex(value.getBytes(StandardCharsets.UTF_8));
    }

    public record ProfileResponse(
            ApiAuthController.UserResponse user,
            ProfileStatsResponse stats
    ) {
        public static ProfileResponse from(User user, ProfileStatsResponse stats) {
            return new ProfileResponse(ApiAuthController.UserResponse.from(user), stats);
        }
    }

    public record ProfileStatsResponse(
            long productCount,
            long soldCount,
            long favoriteCount,
            long pendingPay,
            long pendingShip,
            long pendingReceive
    ) {
    }
}
