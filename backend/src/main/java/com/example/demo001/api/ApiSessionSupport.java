package com.example.demo001.api;

import com.example.demo001.entity.Admin;
import com.example.demo001.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import javax.servlet.http.HttpSession;

final class ApiSessionSupport {
    private ApiSessionSupport() {
    }

    static User currentUser(HttpSession session) {
        return (User) session.getAttribute("user");
    }

    static Admin currentAdmin(HttpSession session) {
        return (Admin) session.getAttribute("admin");
    }

    static <T> ResponseEntity<ApiResponse<T>> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("请先登录"));
    }

    static <T> ResponseEntity<ApiResponse<T>> adminUnauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("请先登录管理员账号"));
    }

    static <T> ResponseEntity<ApiResponse<T>> forbidden(String message) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error(message));
    }
}
