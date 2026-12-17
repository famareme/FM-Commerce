package com.fmtech.fmcommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fmtech.fmcommerce.dto.CheckoutResponse;
import com.fmtech.fmcommerce.dto.OrderRequest;
import com.fmtech.fmcommerce.entity.DeliveryMethod;
import com.fmtech.fmcommerce.entity.Order;
import com.fmtech.fmcommerce.entity.OrderItem;
import com.fmtech.fmcommerce.entity.Product;
import com.fmtech.fmcommerce.exception.PaymentException;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.param.checkout.SessionCreateParams;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

class PaymentServiceTest {

  private static final String USER_EMAIL = "client@test.com";
  private static final String FRONTEND_URL = "http://localhost:4200";
  private static final String STRIPE_SECRET_KEY = "sk_test_123";

  @Mock private OrderService orderService;

  private PaymentService paymentService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    paymentService = new PaymentService(orderService, STRIPE_SECRET_KEY, FRONTEND_URL);
  }

  @Test
  void shouldThrowExceptionWhenStripeSecretKeyIsMissing() {
    paymentService = new PaymentService(orderService, null, FRONTEND_URL);

    assertThrows(
        PaymentException.class,
        () -> paymentService.createCheckout(new OrderRequest(), USER_EMAIL));

    verify(orderService, never())
        .createAndSavePendingOrder(any(OrderRequest.class), any(String.class));
  }

  @Test
  void shouldThrowExceptionWhenStripeSecretKeyIsBlank() {
    paymentService = new PaymentService(orderService, "   ", FRONTEND_URL);

    assertThrows(
        PaymentException.class,
        () -> paymentService.createCheckout(new OrderRequest(), USER_EMAIL));

    verify(orderService, never())
        .createAndSavePendingOrder(any(OrderRequest.class), any(String.class));
  }

  @Test
  void shouldCreateCheckoutSessionSuccessfully() throws StripeException {
    Order order = createOrder();

    when(orderService.createAndSavePendingOrder(any(OrderRequest.class), eq(USER_EMAIL)))
        .thenReturn(order);

    Session session = mock(Session.class);

    when(session.getId()).thenReturn("cs_test_123");
    when(session.getUrl()).thenReturn("https://checkout.stripe.com/test");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.create(any(SessionCreateParams.class), any(RequestOptions.class)))
          .thenReturn(session);

      CheckoutResponse response = paymentService.createCheckout(new OrderRequest(), USER_EMAIL);

      assertEquals(42L, response.getOrderId());
      assertEquals("https://checkout.stripe.com/test", response.getCheckoutUrl());

      verify(orderService).saveStripeSessionId(42L, "cs_test_123");

      mockedSession.verify(
          () -> Session.create(any(SessionCreateParams.class), any(RequestOptions.class)));
    }
  }

  @Test
  void shouldThrowExceptionWhenStripeSessionIdIsNull() {
    assertThrows(PaymentException.class, () -> paymentService.reconcileStripePayment(null));
  }

  @Test
  void shouldRejectStripeSessionWhenStatusIsCompleteButPaymentIsUnpaid() throws StripeException {

    Session session = mock(Session.class);

    when(session.getMode()).thenReturn("payment");
    when(session.getStatus()).thenReturn("complete");
    when(session.getPaymentStatus()).thenReturn("unpaid");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      PaymentException exception =
          assertThrows(
              PaymentException.class, () -> paymentService.reconcileStripePayment("cs_test_123"));

      assertEquals("La session Stripe n'est pas entièrement payée.", exception.getMessage());
    }
  }

  @Test
  void shouldRejectStripeSessionWhenCurrencyIsNull() throws StripeException {

    Session session = mock(Session.class);

    when(session.getMode()).thenReturn("payment");
    when(session.getStatus()).thenReturn("complete");
    when(session.getPaymentStatus()).thenReturn("paid");
    when(session.getAmountTotal()).thenReturn(25100L);
    when(session.getCurrency()).thenReturn(null);
    when(session.getMetadata()).thenReturn(Map.of("orderId", "42"));

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      PaymentException exception =
          assertThrows(
              PaymentException.class, () -> paymentService.reconcileStripePayment("cs_test_123"));

      assertEquals("Les informations du paiement Stripe sont incomplètes.", exception.getMessage());
    }
  }

  @Test
  void shouldRejectStripeSessionWhenMetadataIsNull() throws StripeException {

    Session session = mock(Session.class);

    when(session.getMode()).thenReturn("payment");
    when(session.getStatus()).thenReturn("complete");
    when(session.getPaymentStatus()).thenReturn("paid");
    when(session.getAmountTotal()).thenReturn(25100L);
    when(session.getCurrency()).thenReturn("cad");
    when(session.getMetadata()).thenReturn(null);

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      PaymentException exception =
          assertThrows(
              PaymentException.class, () -> paymentService.reconcileStripePayment("cs_test_123"));

      assertEquals("Les informations du paiement Stripe sont incomplètes.", exception.getMessage());
    }
  }

  @Test
  void shouldIncludeShippingAddressCollectionWhenDeliveryMethodIsDelivery() throws StripeException {

    Order order = createOrder();
    order.setDeliveryMethod(DeliveryMethod.DELIVERY);

    when(orderService.createAndSavePendingOrder(any(OrderRequest.class), eq(USER_EMAIL)))
        .thenReturn(order);

    Session session = mock(Session.class);

    when(session.getId()).thenReturn("cs_test_delivery");
    when(session.getUrl()).thenReturn("https://checkout.stripe.com/test");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.create(any(SessionCreateParams.class), any(RequestOptions.class)))
          .thenAnswer(invocation -> {
            SessionCreateParams params = invocation.getArgument(0);

            assertEquals(
                List.of(SessionCreateParams.ShippingAddressCollection.AllowedCountry.CA),
                params.getShippingAddressCollection().getAllowedCountries());

            return session;
          });

      CheckoutResponse response = paymentService.createCheckout(new OrderRequest(), USER_EMAIL);

      assertEquals(42L, response.getOrderId());
      assertEquals("https://checkout.stripe.com/test", response.getCheckoutUrl());

      verify(orderService).saveStripeSessionId(42L, "cs_test_delivery");
    }
  }

  @Test
  void shouldCancelPendingOrderWhenStripeSessionCreationFails() throws StripeException {

    Order order = createOrder();

    when(orderService.createAndSavePendingOrder(any(OrderRequest.class), eq(USER_EMAIL)))
        .thenReturn(order);

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.create(any(SessionCreateParams.class), any(RequestOptions.class)))
          .thenThrow(new TestStripeException());

      PaymentException exception =
          assertThrows(
              PaymentException.class,
              () -> paymentService.createCheckout(new OrderRequest(), USER_EMAIL));

      assertEquals("Impossible de créer la session de paiement Stripe.", exception.getMessage());

      verify(orderService).cancelPendingOrder(42L);

      verify(orderService, never()).saveStripeSessionId(any(Long.class), any(String.class));
    }
  }

  @Test
  void shouldExpireOpenUnpaidCheckoutSession() throws StripeException {

    Session session = mock(Session.class);
    Session expiredSession = mock(Session.class);

    when(session.getStatus()).thenReturn("open");
    when(session.getPaymentStatus()).thenReturn("unpaid");
    when(session.expire(any(RequestOptions.class))).thenReturn(expiredSession);

    when(expiredSession.getStatus()).thenReturn("expired");
    when(expiredSession.getPaymentStatus()).thenReturn("unpaid");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      boolean result = paymentService.expireCheckoutSession("cs_test_123");

      assertTrue(result);

      verify(session).expire(any(RequestOptions.class));
    }
  }

  @Test
  void shouldNotExpireAlreadyPaidCheckoutSession() throws StripeException {

    Session session = mock(Session.class);

    when(session.getStatus()).thenReturn("complete");
    when(session.getPaymentStatus()).thenReturn("paid");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      boolean result = paymentService.expireCheckoutSession("cs_test_123");

      assertFalse(result);

      verify(session, never()).expire(any(RequestOptions.class));
    }
  }

  @Test
  void shouldReturnTrueWhenCheckoutSessionIsAlreadyExpired() throws StripeException {

    Session session = mock(Session.class);

    when(session.getStatus()).thenReturn("expired");
    when(session.getPaymentStatus()).thenReturn("unpaid");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      boolean result = paymentService.expireCheckoutSession("cs_test_123");

      assertTrue(result);

      verify(session, never()).expire(any(RequestOptions.class));
    }
  }

  @Test
  void shouldNotExpireCheckoutSessionWhenPaymentIsAlreadyPaid() throws StripeException {

    Session session = mock(Session.class);

    when(session.getStatus()).thenReturn("open");
    when(session.getPaymentStatus()).thenReturn("paid");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      boolean result = paymentService.expireCheckoutSession("cs_test_123");

      assertFalse(result);

      verify(session, never()).expire(any(RequestOptions.class));
    }
  }

  @Test
  void shouldReturnFalseWhenExpirationDoesNotProduceExpiredStatus() throws StripeException {

    Session session = mock(Session.class);
    Session resultSession = mock(Session.class);

    when(session.getStatus()).thenReturn("open");
    when(session.getPaymentStatus()).thenReturn("unpaid");
    when(session.expire(any(RequestOptions.class))).thenReturn(resultSession);

    when(resultSession.getStatus()).thenReturn("open");
    when(resultSession.getPaymentStatus()).thenReturn("unpaid");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      boolean result = paymentService.expireCheckoutSession("cs_test_123");

      assertFalse(result);

      verify(session).expire(any(RequestOptions.class));
    }
  }

  @Test
  void shouldReturnFalseWhenExpiredSessionIsNotUnpaid() throws StripeException {

    Session session = mock(Session.class);

    when(session.getStatus()).thenReturn("expired");
    when(session.getPaymentStatus()).thenReturn("paid");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      boolean result = paymentService.expireCheckoutSession("cs_test_123");

      assertFalse(result);

      verify(session, never()).expire(any(RequestOptions.class));
    }
  }

  @Test
  void shouldThrowPaymentExceptionWhenStripeSessionRetrievalFails() throws StripeException {

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenThrow(new TestStripeException());

      assertThrows(
          PaymentException.class, () -> paymentService.expireCheckoutSession("cs_test_123"));
    }
  }

  @Test
  void shouldThrowExceptionWhenStripeSecretKeyIsMissingDuringExpiration() {

    paymentService = new PaymentService(orderService, null, FRONTEND_URL);

    assertThrows(PaymentException.class, () -> paymentService.expireCheckoutSession("cs_test_123"));
  }

  @Test
  void shouldThrowExceptionWhenStripeSecretKeyIsMissingDuringReconciliation() {

    paymentService = new PaymentService(orderService, null, FRONTEND_URL);

    assertThrows(
        PaymentException.class, () -> paymentService.reconcileStripePayment("cs_test_123"));
  }

  @Test
  void shouldThrowExceptionWhenStripeSessionIdIsBlank() {

    assertThrows(PaymentException.class, () -> paymentService.reconcileStripePayment(" "));
  }

  @Test
  void shouldReconcilePaidStripeSessionSuccessfully() throws StripeException {

    Session session = mock(Session.class);

    when(session.getId()).thenReturn("cs_test_123");
    when(session.getMode()).thenReturn("payment");
    when(session.getStatus()).thenReturn("complete");
    when(session.getPaymentStatus()).thenReturn("paid");
    when(session.getAmountTotal()).thenReturn(25100L);
    when(session.getCurrency()).thenReturn("cad");
    when(session.getMetadata()).thenReturn(Map.of("orderId", "42"));
    when(session.getClientReferenceId()).thenReturn("42");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      paymentService.reconcileStripePayment("cs_test_123");

      verify(orderService).reconcileStripePayment("cs_test_123", 25100L, "cad", "42", "42");
    }
  }

  @Test
  void shouldRejectStripeSessionWithInvalidMode() throws StripeException {

    Session session = mock(Session.class);

    when(session.getMode()).thenReturn("subscription");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      PaymentException exception =
          assertThrows(
              PaymentException.class, () -> paymentService.reconcileStripePayment("cs_test_123"));

      assertEquals("La session Stripe n'est pas un paiement standard.", exception.getMessage());

      verify(orderService, never())
          .reconcileStripePayment(
              any(String.class),
              any(Long.class),
              any(String.class),
              any(String.class),
              any(String.class));
    }
  }

  @Test
  void shouldRejectStripeSessionWhenPaymentIsNotCompleted() throws StripeException {

    Session session = mock(Session.class);

    when(session.getMode()).thenReturn("payment");
    when(session.getStatus()).thenReturn("open");
    when(session.getPaymentStatus()).thenReturn("unpaid");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      PaymentException exception =
          assertThrows(
              PaymentException.class, () -> paymentService.reconcileStripePayment("cs_test_123"));

      assertEquals("La session Stripe n'est pas entièrement payée.", exception.getMessage());

      verify(orderService, never())
          .reconcileStripePayment(
              any(String.class),
              any(Long.class),
              any(String.class),
              any(String.class),
              any(String.class));
    }
  }

  @Test
  void shouldRejectStripeSessionWithIncompletePaymentInformation() throws StripeException {

    Session session = mock(Session.class);

    when(session.getMode()).thenReturn("payment");
    when(session.getStatus()).thenReturn("complete");
    when(session.getPaymentStatus()).thenReturn("paid");
    when(session.getAmountTotal()).thenReturn(null);
    when(session.getCurrency()).thenReturn("cad");
    when(session.getMetadata()).thenReturn(null);

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      PaymentException exception =
          assertThrows(
              PaymentException.class, () -> paymentService.reconcileStripePayment("cs_test_123"));

      assertEquals("Les informations du paiement Stripe sont incomplètes.", exception.getMessage());

      verify(orderService, never())
          .reconcileStripePayment(
              any(String.class),
              any(Long.class),
              any(String.class),
              any(String.class),
              any(String.class));
    }
  }

  @Test
  void shouldThrowPaymentExceptionWhenStripeRetrievalFailsDuringReconciliation()
      throws StripeException {

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenThrow(new TestStripeException());

      PaymentException exception =
          assertThrows(
              PaymentException.class, () -> paymentService.reconcileStripePayment("cs_test_123"));

      assertEquals("Impossible de récupérer la session Stripe.", exception.getMessage());

      verify(orderService, never())
          .reconcileStripePayment(
              any(String.class),
              any(Long.class),
              any(String.class),
              any(String.class),
              any(String.class));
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

  @Test
  void shouldNotExpireCheckoutSessionWhenPaymentIsPaidButStatusIsNotComplete()
      throws StripeException {

    Session session = mock(Session.class);

    when(session.getStatus()).thenReturn("open");
    when(session.getPaymentStatus()).thenReturn("paid");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      boolean result = paymentService.expireCheckoutSession("cs_test_123");

      assertFalse(result);

      verify(session, never()).expire(any(RequestOptions.class));
    }
  }

  @Test
  void shouldNotExpireCheckoutSessionWhenStatusIsOpenButPaymentIsNotUnpaid()
      throws StripeException {

    Session session = mock(Session.class);

    when(session.getStatus()).thenReturn("open");
    when(session.getPaymentStatus()).thenReturn("processing");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      boolean result = paymentService.expireCheckoutSession("cs_test_123");

      assertFalse(result);

      verify(session, never()).expire(any(RequestOptions.class));
    }
  }

  @Test
  void shouldReturnFalseWhenExpiredSessionPaymentIsProcessing() throws StripeException {

    Session session = mock(Session.class);

    when(session.getStatus()).thenReturn("expired");
    when(session.getPaymentStatus()).thenReturn("processing");

    try (MockedStatic<Session> mockedSession = mockStatic(Session.class)) {

      mockedSession
          .when(() -> Session.retrieve(eq("cs_test_123"), any(RequestOptions.class)))
          .thenReturn(session);

      boolean result = paymentService.expireCheckoutSession("cs_test_123");

      assertFalse(result);

      verify(session, never()).expire(any(RequestOptions.class));
    }
  }
}
