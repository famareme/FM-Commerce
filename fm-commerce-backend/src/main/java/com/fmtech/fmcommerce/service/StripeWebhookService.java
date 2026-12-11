package com.fmtech.fmcommerce.service;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class StripeWebhookService {

  private static final String CHECKOUT_SESSION_COMPLETED = "checkout.session.completed";

  private static final String PAYMENT_STATUS_PAID = "paid";

  private final OrderService orderService;
  private final String stripeWebhookSecret;

  public StripeWebhookService(
      OrderService orderService, @Value("${stripe.webhook-secret:}") String stripeWebhookSecret) {
    this.orderService = orderService;
    this.stripeWebhookSecret = stripeWebhookSecret;
  }

  public void handleWebhook(String payload, String signature)
      throws SignatureVerificationException {

    if (stripeWebhookSecret == null || stripeWebhookSecret.isBlank()) {
      throw new IllegalStateException("La configuration du webhook Stripe est manquante.");
    }

    Event event = Webhook.constructEvent(payload, signature, stripeWebhookSecret);

    if (!CHECKOUT_SESSION_COMPLETED.equals(event.getType())) {
      return;
    }

    EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();

    Optional<StripeObject> stripeObject = deserializer.getObject();

    if (stripeObject.isEmpty() || !(stripeObject.get() instanceof Session session)) {
      throw new IllegalStateException("Impossible de désérialiser la session Stripe.");
    }

    if (!PAYMENT_STATUS_PAID.equals(session.getPaymentStatus())) {
      return;
    }

    orderService.confirmStripePayment(session.getId());
  }
}
