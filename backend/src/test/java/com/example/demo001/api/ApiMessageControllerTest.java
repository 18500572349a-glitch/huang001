package com.example.demo001.api;

import com.example.demo001.entity.Message;
import com.example.demo001.entity.User;
import com.example.demo001.service.MessageService;
import com.example.demo001.service.NotificationService;
import com.example.demo001.service.ProductService;
import com.example.demo001.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApiMessageControllerTest {

    @Test
    void sendCreatesNotificationForReceiver() {
        MessageService messageService = mock(MessageService.class);
        UserService userService = mock(UserService.class);
        ProductService productService = mock(ProductService.class);
        NotificationService notificationService = mock(NotificationService.class);
        ApiMessageController controller = new ApiMessageController(
                messageService,
                userService,
                productService,
                notificationService
        );

        User current = new User();
        current.setId(1L);
        current.setUsername("Alice");
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", current);
        when(messageService.sendMessage(any(Message.class))).thenReturn(true);

        ResponseEntity<ApiResponse<ApiMessageController.MessageResponse>> response = controller.send(
                new ApiMessageController.SendMessageRequest(2L, 10L, "hello"),
                session
        );

        assertTrue(response.getBody().isSuccess());
        verify(notificationService).notifyUser(eq(2L), eq("message"), eq("收到一条新消息"), eq("Alice：hello"), eq(1L));
    }
}
