package com.fmtech.fmcommerce.service;

import com.fmtech.fmcommerce.dto.CheckoutResponse;
import com.fmtech.fmcommerce.dto.OrderRequest;
import com.fmtech.fmcommerce.entity.DeliveryMethod;
import com.fmtech.fmcommerce.entity.Order;
import com.fmtech.fmcommerce.entity.OrderItem;
import com.fmtech.fmcommerce.exception.PaymentException;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

  private final OrderService orderService;
  private final String stripeSecretKey;
  private final String frontendUrl;

  public PaymentService(
      OrderService orderService,
      @Value("${stripe.secret-key:}") String stripeSecretKey,
      @Value("${app.frontend.url}") String frontendUrl) {
    this.orderService = orderService;
    this.stripeSecretKey = stripeSecretKey;
    this.frontendUrl = frontendUrl;
  }

  private void validateStripeConfiguration() {
    if (stripeSecretKey == null || stripeSecretKey.isBlank()) {
      throw new PaymentException("La configuration du service de paiement est manquante.");
    }
  }

  private SessionCreateParams.LineItem createStripeLineItem(OrderItem item) {
    long unitAmount = item.getUnitPrice().movePointRight(2).longValueExact();

    SessionCreateParams.LineItem.PriceData.ProductData productData =
        SessionCreateParams.LineItem.PriceData.ProductData.builder()
            .setName(item.getProduct().getName())
            .build();

    SessionCreateParams.LineItem.PriceData priceData =
        SessionCreateParams.LineItem.PriceData.builder()
            .setCurrency("cad")
            .setUnitAmount(unitAmount)
            .setProductData(productData)
            .build();

    return SessionCreateParams.LineItem.builder()
        .setQuantity(item.getQuantity().longValue())
        .setPriceData(priceData)
        .build();
  }

  private SessionCreateParams buildCheckoutSessionParams(
      Order order, String successUrl, String cancelUrl) {

    SessionCreateParams.Builder builder =
        SessionCreateParams.builder()
            .setMode(SessionCreateParams.Mode.PAYMENT)
            .setSuccessUrl(successUrl)
            .setCancelUrl(cancelUrl)
            .setCustomerEmail(order.getEmail())
            .setClientReferenceId(order.getId().toString())
            .putMetadata("orderId", order.getId().toString());

    if (order.getDeliveryMethod() == DeliveryMethod.DELIVERY) {
      builder.setShippingAddressCollection(
          SessionCreateParams.ShippingAddressCollection.builder()
              .addAllowedCountry(SessionCreateParams.ShippingAddressCollection.AllowedCountry.CA)
              .build());
    }

    for (OrderItem item : order.getItems()) {
      builder.addLineItem(createStripeLineItem(item));
    }

    return builder.build();
  }

  private Session createStripeSession(Order order) throws StripeException {
    validateStripeConfiguration();

    String successUrl = frontendUrl + "/payment/success?session_id={CHECKOUT_SESSION_ID}";

    String cancelUrl = frontendUrl + "/payment/cancel?order_id=" + order.getId();

    SessionCreateParams params = buildCheckoutSessionParams(order, successUrl, cancelUrl);

    RequestOptions requestOptions =
        RequestOptions.builder().setApiKey(stripeSecretKey).setMaxNetworkRetries(2).build();

    return Session.create(params, requestOptions);
  }

  public CheckoutResponse createCheckout(OrderRequest request, String userEmail) {

    // Vérifier Stripe avant de réserver le stock.
    validateStripeConfiguration();

    // Créer la commande et réserver le stock.
    Order order = orderService.createAndSavePendingOrder(request, userEmail);

    Session session;

    try {
      // Créer la session de paiement Stripe.
      session = createStripeSession(order);

    } catch (StripeException ex) {
      // Restaurer le stock si Stripe refuse la création.
      orderService.cancelPendingOrder(order.getId());

      throw new PaymentException("Impossible de créer la session de paiement Stripe.", ex);
    }

    // Enregistrer l'identifiant de session Stripe.
    orderService.saveStripeSessionId(order.getId(), session.getId());

    return new CheckoutResponse(order.getId(), session.getUrl());
  }

  public boolean expireCheckoutSession(String stripeSessionId) {
    validateStripeConfiguration();

    RequestOptions requestOptions =
        RequestOptions.builder().setApiKey(stripeSecretKey).setMaxNetworkRetries(2).build();

    try {
      Session session = Session.retrieve(stripeSessionId, requestOptions);

      if ("complete".equals(session.getStatus()) || "paid".equals(session.getPaymentStatus())) {
        return false;
      }

      if ("open".equals(session.getStatus()) && "unpaid".equals(session.getPaymentStatus())) {
        session = session.expire(requestOptions);
      }

      return "expired".equals(session.getStatus()) && "unpaid".equals(session.getPaymentStatus());

    } catch (StripeException ex) {
      throw new PaymentException("Impossible de vérifier ou d'expirer la session Stripe.", ex);
    }
  }

  public void reconcileStripePayment(String stripeSessionId) {
    validateStripeConfiguration();

    if (stripeSessionId == null || stripeSessionId.isBlank()) {
      throw new PaymentException("L'identifiant de session Stripe est obligatoire.");
    }

    RequestOptions requestOptions =
        RequestOptions.builder().setApiKey(stripeSecretKey).setMaxNetworkRetries(2).build();

    try {
      Session session = Session.retrieve(stripeSessionId, requestOptions);

      if (!"payment".equals(session.getMode())) {
        throw new PaymentException("La session Stripe n'est pas un paiement standard.");
      }

      if (!"complete".equals(session.getStatus()) || !"paid".equals(session.getPaymentStatus())) {
        throw new PaymentException("La session Stripe n'est pas entièrement payée.");
      }

      if (session.getAmountTotal() == null
          || session.getCurrency() == null
          || session.getMetadata() == null) {
        throw new PaymentException("Les informations du paiement Stripe sont incomplètes.");
      }

      String metadataOrderId = session.getMetadata().get("orderId");

      orderService.reconcileStripePayment(
          session.getId(),
          session.getAmountTotal(),
          session.getCurrency(),
          metadataOrderId,
          session.getClientReferenceId());

    } catch (StripeException ex) {
      throw new PaymentException("Impossible de récupérer la session Stripe.", ex);
    }
  }
}
