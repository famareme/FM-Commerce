
package com.fmtech.fmcommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import com.fmtech.fmcommerce.dto.CheckoutResponse;
import com.fmtech.fmcommerce.dto.OrderRequest;
import com.fmtech.fmcommerce.entity.Order;
import com.fmtech.fmcommerce.entity.OrderItem;
import com.fmtech.fmcommerce.entity.Product;
import com.fmtech.fmcommerce.exception.PaymentException;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.param.checkout.SessionCreateParams;

class PaymentServiceTest {

    private static final String USER_EMAIL = "client@test.com";
    private static final String FRONTEND_URL = "http://localhost:4200";
    private static final String STRIPE_SECRET_KEY = "sk_test_123";

    @Mock
    private OrderService orderService;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        paymentService = new PaymentService(
                orderService,
                STRIPE_SECRET_KEY,
                FRONTEND_URL
        );
    }

    @Test
    void shouldThrowExceptionWhenStripeSecretKeyIsMissing() {
        paymentService = new PaymentService(
                orderService,
                null,
                FRONTEND_URL
        );

        assertThrows(
                PaymentException.class,
                () -> paymentService.createCheckout(
                        new OrderRequest(),
                        USER_EMAIL
                )
        );

        verify(orderService, never())
                .createAndSavePendingOrder(
                        any(OrderRequest.class),
                        any(String.class)
                );
    }

    @Test
    void shouldThrowExceptionWhenStripeSecretKeyIsBlank() {
        paymentService = new PaymentService(
                orderService,
                "   ",
                FRONTEND_URL
        );

        assertThrows(
                PaymentException.class,
                () -> paymentService.createCheckout(
                        new OrderRequest(),
                        USER_EMAIL
                )
        );

        verify(orderService, never())
                .createAndSavePendingOrder(
                        any(OrderRequest.class),
                        any(String.class)
                );
    }

    @Test
    void shouldCreateCheckoutSessionSuccessfully() throws StripeException {
        Order order = createOrder();

        when(orderService.createAndSavePendingOrder(
                any(OrderRequest.class),
                eq(USER_EMAIL)
        )).thenReturn(order);

        Session session = mock(Session.class);

        when(session.getId()).thenReturn("cs_test_123");
        when(session.getUrl()).thenReturn(
                "https://checkout.stripe.com/test"
        );

        try (MockedStatic<Session> mockedSession =
                mockStatic(Session.class)) {

            mockedSession.when(() -> Session.create(
                    any(SessionCreateParams.class),
                    any(RequestOptions.class)
            )).thenReturn(session);

            CheckoutResponse response = paymentService.createCheckout(
                    new OrderRequest(),
                    USER_EMAIL
            );

            assertEquals(42L, response.getOrderId());
            assertEquals(
                    "https://checkout.stripe.com/test",
                    response.getCheckoutUrl()
            );

            verify(orderService).saveStripeSessionId(
                    42L,
                    "cs_test_123"
            );

            mockedSession.verify(() -> Session.create(
                    any(SessionCreateParams.class),
                    any(RequestOptions.class)
            ));
        }
    }

    @Test
    void shouldCancelPendingOrderWhenStripeSessionCreationFails()
            throws StripeException {

        Order order = createOrder();

        when(orderService.createAndSavePendingOrder(
                any(OrderRequest.class),
                eq(USER_EMAIL)
        )).thenReturn(order);

        try (MockedStatic<Session> mockedSession =
                mockStatic(Session.class)) {

            mockedSession.when(() -> Session.create(
                    any(SessionCreateParams.class),
                    any(RequestOptions.class)
            )).thenThrow(new TestStripeException());

            PaymentException exception = assertThrows(
                    PaymentException.class,
                    () -> paymentService.createCheckout(
                            new OrderRequest(),
                            USER_EMAIL
                    )
            );

            assertEquals(
                    "Impossible de créer la session de paiement Stripe.",
                    exception.getMessage()
            );

            verify(orderService).cancelPendingOrder(42L);

            verify(orderService, never()).saveStripeSessionId(
                    any(Long.class),
                    any(String.class)
            );
        }
    }

    private Order createOrder() {
        Product product = new Product();
        product.setName("Laptop Dell");

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("125.50"));
        item.setSubtotal(new BigDecimal("251.00"));

        Order order = new Order();
        order.setId(42L);
        order.setItems(List.of(item));

        return order;
    }

    private static class TestStripeException extends StripeException {

        private static final long serialVersionUID = 1L;

        TestStripeException() {
            super("Stripe indisponible", null, null, 500);
        }
    }
}
