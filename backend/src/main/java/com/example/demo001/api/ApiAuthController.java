package com.example.demo001.api;

import com.example.demo001.entity.User;
import com.example.demo001.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
public class ApiAuthController {

    private final UserService userService;

    public ApiAuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/session")
    public ApiResponse<UserResponse> session(HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        return ApiResponse.ok(user == null ? null : UserResponse.from(user));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserResponse>> login(@RequestBody LoginRequest request,
                                                           HttpSession session) {
        if (isBlank(request.studentId()) || isBlank(request.password())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("studentId and password are required"));
        }

        User user = userService.login(request.studentId().trim(), request.password());
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("invalid studentId or password"));
        }

        session.setAttribute("user", user);
        return ResponseEntity.ok(ApiResponse.ok("login success", UserResponse.from(user)));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@RequestBody RegisterRequest request,
                                                              HttpSession session) {
        if (isBlank(request.studentId()) || isBlank(request.username()) || isBlank(request.password())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("studentId, username and password are required"));
        }
        if (request.password().length() < 6) {
            return ResponseEntity.badRequest().body(ApiResponse.error("password must be at least 6 characters"));
        }

        User user = new User();
        user.setStudentId(request.studentId().trim());
        user.setUsername(request.username().trim());
        user.setPassword(request.password());
        user.setPhone(trimToNull(request.phone()));
        user.setCollege(trimToNull(request.college()));
        user.setDormitory(trimToNull(request.dormitory()));

        if (!userService.register(user)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error("studentId already exists"));
        }

        User savedUser = userService.getUserByStudentId(user.getStudentId());
        session.setAttribute("user", savedUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("register success", UserResponse.from(savedUser)));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@RequestBody ResetPasswordRequest request) {
        if (isBlank(request.studentId()) || isBlank(request.phone()) || isBlank(request.newPassword())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("studentId, phone and newPassword are required"));
        }
        if (request.newPassword().length() < 6) {
            return ResponseEntity.badRequest().body(ApiResponse.error("new password must be at least 6 characters"));
        }

        boolean success = userService.resetPassword(
                request.studentId().trim(),
                request.phone().trim(),
                request.newPassword()
        );
        if (!success) {
            return ResponseEntity.badRequest().body(ApiResponse.error("studentId and phone do not match"));
        }
        return ResponseEntity.ok(ApiResponse.ok("password reset success", null));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpSession session) {
        session.removeAttribute("user");
        return ApiResponse.ok("logout success", null);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trimToNull(String value) {
        if (isBlank(value)) {
            return null;
        }
        return value.trim();
    }

    public record LoginRequest(String studentId, String password) {
    }

    public record RegisterRequest(
            String studentId,
            String username,
            String password,
            String phone,
            String college,
            String dormitory
    ) {
    }

    public record ResetPasswordRequest(String studentId, String phone, String newPassword) {
    }

    public record UserResponse(
            Long id,
            String studentId,
            String username,
            String phone,
            String avatar,
            String college,
            String dormitory,
            String address
    ) {
        public static UserResponse from(User user) {
            return new UserResponse(
                    user.getId(),
                    user.getStudentId(),
                    user.getUsername(),
                    user.getPhone(),
                    user.getAvatar(),
                    user.getCollege(),
                    user.getDormitory(),
                    user.getAddress()
            );
        }
    }
}
