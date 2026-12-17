package com.fmtech.fmcommerce.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.fmtech.fmcommerce.dto.CheckoutResponse;
import com.fmtech.fmcommerce.dto.OrderRequest;
import com.fmtech.fmcommerce.dto.OrderResponse;
import com.fmtech.fmcommerce.entity.OrderStatus;
import com.fmtech.fmcommerce.service.OrderService;
import com.fmtech.fmcommerce.service.PaymentService;
import com.fmtech.fmcommerce.service.StripeWebhookService;
import com.stripe.exception.SignatureVerificationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

class PaymentControllerTest {

  @Mock private PaymentService paymentService;
  @Mock private OrderService orderService;

  @Mock private StripeWebhookService stripeWebhookService;

  @Mock private Authentication authentication;

  @InjectMocks private PaymentController paymentController;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldCreateCheckoutSuccessfully() {
    OrderRequest request = new OrderRequest();

    CheckoutResponse serviceResponse =
        new CheckoutResponse(1L, "https://checkout.stripe.com/test-session");

    when(authentication.getName()).thenReturn("client@test.com");

    when(paymentService.createCheckout(request, "client@test.com")).thenReturn(serviceResponse);

    ResponseEntity<CheckoutResponse> response =
        paymentController.createCheckout(request, authentication);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals(1L, response.getBody().getOrderId());
    assertEquals("https://checkout.stripe.com/test-session", response.getBody().getCheckoutUrl());

    verify(authentication).getName();
    verify(paymentService).createCheckout(request, "client@test.com");
  }

  @Test
  void shouldGetOrderStatusSuccessfully() {
    Long orderId = 42L;

    OrderResponse serviceResponse = new OrderResponse();
    serviceResponse.setId(orderId);
    serviceResponse.setStatus(OrderStatus.PENDING);

    when(authentication.getName()).thenReturn("client@test.com");
    when(orderService.getMyOrder(orderId, "client@test.com")).thenReturn(serviceResponse);

    ResponseEntity<OrderResponse> response =
        paymentController.getOrderStatus(orderId, authentication);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals(orderId, response.getBody().getId());
    assertEquals(OrderStatus.PENDING, response.getBody().getStatus());

    verify(authentication).getName();
    verify(orderService).getMyOrder(orderId, "client@test.com");
  }

  @Test
  void shouldHandleStripeWebhookSuccessfully() throws Exception {
    String payload = "{\"id\":\"evt_test_123\"}";
    String signature = "signature_test";

    paymentController.handleStripeWebhook(payload, signature);

    verify(stripeWebhookService).handleWebhook(payload, signature);
  }

  @Test
  void shouldPropagateInvalidStripeWebhookSignature() throws Exception {
    String payload = "{\"id\":\"evt_test_123\"}";
    String signature = "invalid_signature";

    SignatureVerificationException exception =
        new SignatureVerificationException("Invalid signature", signature);

    org.mockito.Mockito.doThrow(exception)
        .when(stripeWebhookService)
        .handleWebhook(payload, signature);

    SignatureVerificationException thrown =
        assertThrows(
            SignatureVerificationException.class,
            () -> paymentController.handleStripeWebhook(payload, signature));

    assertEquals(exception, thrown);
    verify(stripeWebhookService).handleWebhook(payload, signature);
  }

  @Test
  void shouldReconcileStripePaymentSuccessfully() {

    String stripeSessionId = "cs_test_123";

    ResponseEntity<Void> response = paymentController.reconcileStripePayment(stripeSessionId);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

    verify(paymentService).reconcileStripePayment(stripeSessionId);
    verifyNoMoreInteractions(paymentService);
  }

  @Test
  void shouldCancelPaymentSuccessfully() {

    Long orderId = 42L;
    String userEmail = "client@test.com";
    String stripeSessionId = "cs_test_123";

    when(authentication.getName()).thenReturn(userEmail);
    when(orderService.getMyStripeSessionId(orderId, userEmail)).thenReturn(stripeSessionId);
    when(paymentService.expireCheckoutSession(stripeSessionId)).thenReturn(true);

    ResponseEntity<Void> response = paymentController.cancelPayment(orderId, authentication);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

    verify(authentication).getName();
    verify(orderService).getMyStripeSessionId(orderId, userEmail);
    verify(paymentService).expireCheckoutSession(stripeSessionId);
    verify(orderService).cancelPendingOrder(orderId);
  }

  @Test
  void shouldReturnConflictWhenStripeSessionCannotBeExpired() {

    Long orderId = 42L;
    String userEmail = "client@test.com";
    String stripeSessionId = "cs_test_123";

    when(authentication.getName()).thenReturn(userEmail);
    when(orderService.getMyStripeSessionId(orderId, userEmail)).thenReturn(stripeSessionId);
    when(paymentService.expireCheckoutSession(stripeSessionId)).thenReturn(false);

    ResponseEntity<Void> response = paymentController.cancelPayment(orderId, authentication);

    assertEquals(HttpStatus.CONFLICT, response.getStatusCode());

    verify(authentication).getName();
    verify(orderService).getMyStripeSessionId(orderId, userEmail);
    verify(paymentService).expireCheckoutSession(stripeSessionId);
    verify(orderService, never()).cancelPendingOrder(orderId);
  }
}
