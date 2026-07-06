package com.example.demo001.api;

import com.example.demo001.entity.Notification;
import com.example.demo001.entity.User;
import com.example.demo001.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApiNotificationControllerTest {

    @Test
    void listReturnsOnlyCurrentUserNotificationsAndUnreadCount() {
        NotificationService notificationService = mock(NotificationService.class);
        ApiNotificationController controller = new ApiNotificationController(notificationService);
        MockHttpSession session = sessionForUser(12L);
        Notification notification = notification(1L, 12L, "商品审核通过", "商品已上架", 0);

        when(notificationService.getNotifications(12L, "audit", 0, 1, 20)).thenReturn(List.of(notification));
        when(notificationService.countUnread(12L)).thenReturn(3L);
        when(notificationService.countNotifications(12L, "audit", 0)).thenReturn(1L);

        ResponseEntity<ApiResponse<ApiNotificationController.NotificationListResponse>> response = controller.list("audit", 0, 1, 20, session);

        assertTrue(response.getBody().isSuccess());
        assertEquals(3L, response.getBody().getData().unreadCount());
        assertEquals(1L, response.getBody().getData().total());
        assertEquals(1, response.getBody().getData().records().size());
        assertEquals("商品审核通过", response.getBody().getData().records().get(0).title());
        verify(notificationService).getNotifications(12L, "audit", 0, 1, 20);
        verify(notificationService).countUnread(12L);
        verify(notificationService).countNotifications(12L, "audit", 0);
    }

    @Test
    void readMarksOnlyCurrentUsersNotification() {
        NotificationService notificationService = mock(NotificationService.class);
        ApiNotificationController controller = new ApiNotificationController(notificationService);

        ResponseEntity<ApiResponse<Void>> response = controller.read(9L, sessionForUser(12L));

        assertTrue(response.getBody().isSuccess());
        verify(notificationService).markAsRead(9L, 12L);
    }

    @Test
    void readAllMarksOnlyCurrentUsersNotifications() {
        NotificationService notificationService = mock(NotificationService.class);
        ApiNotificationController controller = new ApiNotificationController(notificationService);

        ResponseEntity<ApiResponse<Void>> response = controller.readAll(sessionForUser(12L));

        assertTrue(response.getBody().isSuccess());
        verify(notificationService).markAllRead(12L);
    }

    @Test
    void deleteRemovesOnlyCurrentUsersNotification() {
        NotificationService notificationService = mock(NotificationService.class);
        ApiNotificationController controller = new ApiNotificationController(notificationService);

        ResponseEntity<ApiResponse<Void>> response = controller.delete(9L, sessionForUser(12L));

        assertTrue(response.getBody().isSuccess());
        verify(notificationService).deleteNotification(9L, 12L);
    }

    @Test
    void notificationEndpointsRequireLogin() {
        NotificationService notificationService = mock(NotificationService.class);
        ApiNotificationController controller = new ApiNotificationController(notificationService);
        MockHttpSession session = new MockHttpSession();

        assertEquals(HttpStatus.UNAUTHORIZED, controller.list(null, null, 1, 20, session).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, controller.read(1L, session).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, controller.readAll(session).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, controller.delete(1L, session).getStatusCode());
    }

    private static MockHttpSession sessionForUser(Long userId) {
        User user = new User();
        user.setId(userId);
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", user);
        return session;
    }

    private static Notification notification(Long id, Long userId, String title, String content, Integer isRead) {
        Notification notification = new Notification();
        notification.setId(id);
        notification.setUserId(userId);
        notification.setType("product");
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRelatedId(100L);
        notification.setIsRead(isRead);
        notification.setCreateTime(LocalDateTime.now());
        return notification;
    }
}
