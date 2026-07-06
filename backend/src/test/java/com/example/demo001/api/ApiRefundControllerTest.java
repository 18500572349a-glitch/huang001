package com.example.demo001.api;

import com.example.demo001.common.TradeStatus;
import com.example.demo001.entity.Order;
import com.example.demo001.entity.RefundRequest;
import com.example.demo001.entity.User;
import com.example.demo001.service.NotificationService;
import com.example.demo001.service.OrderService;
import com.example.demo001.service.RefundRequestService;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApiRefundControllerTest {

    @Test
    void sellerApprovingRefundCancelsOrderAndNotifiesApplicant() {
        RefundRequestService refundService = mock(RefundRequestService.class);
        OrderService orderService = mock(OrderService.class);
        NotificationService notificationService = mock(NotificationService.class);
        ApiRefundController controller = new ApiRefundController(refundService, orderService, notificationService);
        RefundRequest refund = refund(7L, 88L, 1L, 2L, 2L);

        when(refundService.getById(7L)).thenReturn(refund);

        ResponseEntity<ApiResponse<ApiRefundController.RefundResponse>> response = controller.respond(
                7L,
                new ApiRefundController.HandleRefundRequest(TradeStatus.REFUND_APPROVED, "同意退款"),
                sessionForUser(1L)
        );

        assertTrue(response.getBody().isSuccess());
        verify(refundService).updateStatus(7L, TradeStatus.REFUND_APPROVED, "同意退款");
        verify(orderService).updateOrderStatus(88L, TradeStatus.ORDER_CANCELED);
        verify(notificationService).notifyUser(2L, "refund", "退款/纠纷已同意", "订单退款/纠纷申请已有处理结果。", 7L);
    }

    @Test
    void nonParticipantCannotCreateRefundRequest() {
        RefundRequestService refundService = mock(RefundRequestService.class);
        OrderService orderService = mock(OrderService.class);
        NotificationService notificationService = mock(NotificationService.class);
        ApiRefundController controller = new ApiRefundController(refundService, orderService, notificationService);
        Order order = new Order();
        order.setId(88L);
        order.setBuyerId(2L);
        order.setSellerId(1L);
        order.setStatus(TradeStatus.ORDER_WAIT_RECEIVE);
        when(orderService.getOrderById(88L)).thenReturn(order);

        ResponseEntity<ApiResponse<ApiRefundController.RefundResponse>> response = controller.create(
                new ApiRefundController.CreateRefundRequest(88L, "refund", "商品问题", ""),
                sessionForUser(9L)
        );

        assertTrue(!response.getBody().isSuccess());
    }

    private static RefundRequest refund(Long id, Long orderId, Long sellerId, Long buyerId, Long applicantId) {
        RefundRequest refund = new RefundRequest();
        refund.setId(id);
        refund.setOrderId(orderId);
        refund.setSellerId(sellerId);
        refund.setBuyerId(buyerId);
        refund.setApplicantId(applicantId);
        refund.setStatus(TradeStatus.REFUND_PENDING);
        return refund;
    }

    private static MockHttpSession sessionForUser(Long id) {
        User user = new User();
        user.setId(id);
        user.setUsername("用户" + id);
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", user);
        return session;
    }
}
