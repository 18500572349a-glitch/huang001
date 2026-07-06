package com.example.demo001.api;

import com.example.demo001.common.TradeStatus;
import com.example.demo001.entity.BargainOffer;
import com.example.demo001.entity.Order;
import com.example.demo001.entity.Product;
import com.example.demo001.entity.User;
import com.example.demo001.service.BargainOfferService;
import com.example.demo001.service.NotificationService;
import com.example.demo001.service.OrderService;
import com.example.demo001.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApiBargainOfferControllerTest {

    @Test
    void sellerAcceptingOfferCreatesDiscountOrderAndNotifiesBuyer() {
        BargainOfferService offerService = mock(BargainOfferService.class);
        ProductService productService = mock(ProductService.class);
        OrderService orderService = mock(OrderService.class);
        NotificationService notificationService = mock(NotificationService.class);
        ApiBargainOfferController controller = new ApiBargainOfferController(
                offerService,
                productService,
                orderService,
                notificationService
        );
        BargainOffer offer = offer(8L, 1L, 2L, 100L, new BigDecimal("88.00"));
        Order order = new Order();
        order.setId(99L);
        order.setOrderSn("ORD99");

        when(offerService.getById(8L)).thenReturn(offer);
        when(orderService.createOrder(100L, 2L, new BigDecimal("88.00"))).thenReturn(order);

        ResponseEntity<ApiResponse<ApiBargainOfferController.OfferResponse>> response = controller.accept(
                8L,
                new ApiBargainOfferController.HandleOfferRequest("可以"),
                sessionForUser(1L, "卖家")
        );

        assertTrue(response.getBody().isSuccess());
        verify(orderService).createOrder(100L, 2L, new BigDecimal("88.00"));
        verify(offerService).updateOfferStatus(8L, TradeStatus.OFFER_ACCEPTED, "可以", 99L);
        verify(notificationService).notifyUser(2L, "offer", "卖家接受了你的议价",
                "你的出价已被接受，订单 ORD99 已生成，请及时付款。", 99L);
    }

    @Test
    void buyerCannotCreateOfferForOwnProduct() {
        BargainOfferService offerService = mock(BargainOfferService.class);
        ProductService productService = mock(ProductService.class);
        OrderService orderService = mock(OrderService.class);
        NotificationService notificationService = mock(NotificationService.class);
        ApiBargainOfferController controller = new ApiBargainOfferController(
                offerService,
                productService,
                orderService,
                notificationService
        );
        Product product = new Product();
        product.setId(100L);
        product.setUserId(2L);
        product.setStatus(TradeStatus.PRODUCT_ON_SALE);
        when(productService.getDetail(100L)).thenReturn(product);

        ResponseEntity<ApiResponse<ApiBargainOfferController.OfferResponse>> response = controller.create(
                new ApiBargainOfferController.CreateOfferRequest(100L, new BigDecimal("88.00"), "自取"),
                sessionForUser(2L, "买家")
        );

        assertTrue(!response.getBody().isSuccess());
    }

    private static BargainOffer offer(Long id, Long sellerId, Long buyerId, Long productId, BigDecimal amount) {
        BargainOffer offer = new BargainOffer();
        offer.setId(id);
        offer.setSellerId(sellerId);
        offer.setBuyerId(buyerId);
        offer.setProductId(productId);
        offer.setAmount(amount);
        offer.setStatus(TradeStatus.OFFER_PENDING);
        return offer;
    }

    private static MockHttpSession sessionForUser(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", user);
        return session;
    }
}
