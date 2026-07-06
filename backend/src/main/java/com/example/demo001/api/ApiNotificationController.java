package com.example.demo001.api;

import com.example.demo001.entity.Notification;
import com.example.demo001.entity.User;
import com.example.demo001.service.NotificationService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class ApiNotificationController {

    private final NotificationService notificationService;

    public ApiNotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<NotificationListResponse>> list(@RequestParam(required = false) String type,
                                                                       @RequestParam(required = false) Integer read,
                                                                       @RequestParam(defaultValue = "1") Integer page,
                                                                       @RequestParam(defaultValue = "20") Integer size,
                                                                       HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        int safePage = page == null || page < 1 ? 1 : page;
        int safeSize = size == null || size < 1 ? 20 : Math.min(size, 50);
        long total = notificationService.countNotifications(user.getId(), type, read);
        NotificationListResponse response = new NotificationListResponse(
                notificationService.getNotifications(user.getId(), type, read, safePage, safeSize).stream()
                        .map(NotificationResponse::from)
                        .toList(),
                notificationService.countUnread(user.getId()),
                total,
                safePage,
                (long) Math.ceil(total / (double) safeSize)
        );
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Void>> read(@PathVariable Long id, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        notificationService.markAsRead(id, user.getId());
        return ResponseEntity.ok(ApiResponse.ok("notification read", null));
    }

    @PostMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> readAll(HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        notificationService.markAllRead(user.getId());
        return ResponseEntity.ok(ApiResponse.ok("notifications read", null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id, HttpSession session) {
        User user = ApiSessionSupport.currentUser(session);
        if (user == null) {
            return ApiSessionSupport.unauthorized();
        }
        notificationService.deleteNotification(id, user.getId());
        return ResponseEntity.ok(ApiResponse.ok("notification deleted", null));
    }

    public record NotificationListResponse(
            List<NotificationResponse> records,
            long unreadCount,
            long total,
            long currentPage,
            long totalPages
    ) {
    }

    public record NotificationResponse(
            Long id,
            String type,
            String title,
            String content,
            Long relatedId,
            Integer isRead,
            LocalDateTime createTime
    ) {
        public static NotificationResponse from(Notification notification) {
            return new NotificationResponse(
                    notification.getId(),
                    notification.getType(),
                    notification.getTitle(),
                    notification.getContent(),
                    notification.getRelatedId(),
                    notification.getIsRead(),
                    notification.getCreateTime()
            );
        }
    }
}
