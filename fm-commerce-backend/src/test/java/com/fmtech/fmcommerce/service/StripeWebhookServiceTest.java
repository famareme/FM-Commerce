package com.fmtech.fmcommerce.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

class StripeWebhookServiceTest {

  private static final String WEBHOOK_SECRET = "whsec_test_123";
  private static final String PAYLOAD = "{\"id\":\"evt_test_123\"}";
  private static final String SIGNATURE = "signature_test";
  private static final String SESSION_ID = "cs_test_123";

  @Mock private OrderService orderService;

  private StripeWebhookService stripeWebhookService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    stripeWebhookService = new StripeWebhookService(orderService, WEBHOOK_SECRET);
  }

  @Test
  void shouldThrowExceptionWhenWebhookSecretIsMissing() {
    stripeWebhookService = new StripeWebhookService(orderService, null);

    assertThrows(
        IllegalStateException.class, () -> stripeWebhookService.handleWebhook(PAYLOAD, SIGNATURE));

    verify(orderService, never()).confirmStripePayment(anyString());
  }

  @Test
  void shouldThrowExceptionWhenWebhookSecretIsBlank() {
    stripeWebhookService = new StripeWebhookService(orderService, "   ");

    assertThrows(
        IllegalStateException.class, () -> stripeWebhookService.handleWebhook(PAYLOAD, SIGNATURE));

    verify(orderService, never()).confirmStripePayment(anyString());
  }

  @Test
  void shouldIgnoreEventsOtherThanCheckoutSessionCompleted() throws Exception {
    Event event = mock(Event.class);

    when(event.getType()).thenReturn("payment_intent.succeeded");

    try (MockedStatic<Webhook> webhookMock = mockStatic(Webhook.class)) {
      webhookMock
          .when(() -> Webhook.constructEvent(PAYLOAD, SIGNATURE, WEBHOOK_SECRET))
          .thenReturn(event);

      stripeWebhookService.handleWebhook(PAYLOAD, SIGNATURE);
    }

    verify(orderService, never()).confirmStripePayment(anyString());
  }

  @Test
  void shouldIgnoreCheckoutSessionWhenPaymentIsNotPaid() throws Exception {
    Event event = mock(Event.class);
    EventDataObjectDeserializer deserializer = mock(EventDataObjectDeserializer.class);
    Session session = mock(Session.class);

    when(event.getType()).thenReturn("checkout.session.completed");
    when(event.getDataObjectDeserializer()).thenReturn(deserializer);
    when(deserializer.getObject()).thenReturn(Optional.of(session));
    when(session.getPaymentStatus()).thenReturn("unpaid");

    try (MockedStatic<Webhook> webhookMock = mockStatic(Webhook.class)) {
      webhookMock
          .when(() -> Webhook.constructEvent(PAYLOAD, SIGNATURE, WEBHOOK_SECRET))
          .thenReturn(event);

      stripeWebhookService.handleWebhook(PAYLOAD, SIGNATURE);
    }

    verify(orderService, never()).confirmStripePayment(anyString());
  }

  @Test
  void shouldConfirmOrderWhenCheckoutSessionIsPaid() throws Exception {
    Event event = mock(Event.class);
    EventDataObjectDeserializer deserializer = mock(EventDataObjectDeserializer.class);
    Session session = mock(Session.class);

    when(event.getType()).thenReturn("checkout.session.completed");
    when(event.getDataObjectDeserializer()).thenReturn(deserializer);
    when(deserializer.getObject()).thenReturn(Optional.of(session));
    when(session.getPaymentStatus()).thenReturn("paid");
    when(session.getId()).thenReturn(SESSION_ID);

    try (MockedStatic<Webhook> webhookMock = mockStatic(Webhook.class)) {
      webhookMock
          .when(() -> Webhook.constructEvent(PAYLOAD, SIGNATURE, WEBHOOK_SECRET))
          .thenReturn(event);

      stripeWebhookService.handleWebhook(PAYLOAD, SIGNATURE);
    }

    verify(orderService).confirmStripePayment(SESSION_ID);
  }

  @Test
  void shouldThrowExceptionWhenStripeObjectCannotBeDeserialized() throws Exception {
    Event event = mock(Event.class);
    EventDataObjectDeserializer deserializer = mock(EventDataObjectDeserializer.class);

    when(event.getType()).thenReturn("checkout.session.completed");
    when(event.getDataObjectDeserializer()).thenReturn(deserializer);
    when(deserializer.getObject()).thenReturn(Optional.empty());

    try (MockedStatic<Webhook> webhookMock = mockStatic(Webhook.class)) {
      webhookMock
          .when(() -> Webhook.constructEvent(PAYLOAD, SIGNATURE, WEBHOOK_SECRET))
          .thenReturn(event);

      assertThrows(
          IllegalStateException.class,
          () -> stripeWebhookService.handleWebhook(PAYLOAD, SIGNATURE));
    }

    verify(orderService, never()).confirmStripePayment(anyString());
  }

  @Test
  void shouldThrowExceptionWhenStripeObjectIsNotASession() throws Exception {
    Event event = mock(Event.class);
    EventDataObjectDeserializer deserializer = mock(EventDataObjectDeserializer.class);
    StripeObject stripeObject = mock(StripeObject.class);

    when(event.getType()).thenReturn("checkout.session.completed");
    when(event.getDataObjectDeserializer()).thenReturn(deserializer);
    when(deserializer.getObject()).thenReturn(Optional.of(stripeObject));

    try (MockedStatic<Webhook> webhookMock = mockStatic(Webhook.class)) {
      webhookMock
          .when(() -> Webhook.constructEvent(PAYLOAD, SIGNATURE, WEBHOOK_SECRET))
          .thenReturn(event);

      assertThrows(
          IllegalStateException.class,
          () -> stripeWebhookService.handleWebhook(PAYLOAD, SIGNATURE));
    }

    verify(orderService, never()).confirmStripePayment(anyString());
  }

  @Test
  void shouldPropagateStripeSignatureVerificationException() throws Exception {
    SignatureVerificationException exception =
        new SignatureVerificationException("Invalid signature", SIGNATURE);

    try (MockedStatic<Webhook> webhookMock = mockStatic(Webhook.class)) {
      webhookMock
          .when(() -> Webhook.constructEvent(PAYLOAD, SIGNATURE, WEBHOOK_SECRET))
          .thenThrow(exception);

      assertThrows(
          SignatureVerificationException.class,
          () -> stripeWebhookService.handleWebhook(PAYLOAD, SIGNATURE));
    }

    verify(orderService, never()).confirmStripePayment(anyString());
  }
}
