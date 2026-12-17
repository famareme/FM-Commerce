package com.fmtech.fmcommerce.controller;

import com.fmtech.fmcommerce.dto.CheckoutResponse;
import com.fmtech.fmcommerce.dto.OrderRequest;
import com.fmtech.fmcommerce.dto.OrderResponse;
import com.fmtech.fmcommerce.service.OrderService;
import com.fmtech.fmcommerce.service.PaymentService;
import com.fmtech.fmcommerce.service.StripeWebhookService;
import com.stripe.exception.SignatureVerificationException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "API for managing payments in FM-Commerce")
public class PaymentController {

  private final PaymentService paymentService;
  private final StripeWebhookService stripeWebhookService;
  private final OrderService orderService;

  public PaymentController(
      PaymentService paymentService,
      StripeWebhookService stripeWebhookService,
      OrderService orderService) {
    this.paymentService = paymentService;
    this.stripeWebhookService = stripeWebhookService;
    this.orderService = orderService;
  }

  @Operation(
      summary = "Create a Stripe Checkout session",
      description =
          "Creates a pending order and a Stripe Checkout session for the authenticated customer.")
  @PostMapping("/checkout")
  public ResponseEntity<CheckoutResponse> createCheckout(
      @Valid @RequestBody OrderRequest request, Authentication authentication) {

    String userEmail = authentication.getName();

    CheckoutResponse response = paymentService.createCheckout(request, userEmail);

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @Operation(
      summary = "Get payment order status",
      description = "Returns the authenticated customer's order and its current status.")
  @GetMapping("/orders/{orderId}/status")
  public ResponseEntity<OrderResponse> getOrderStatus(
      @PathVariable Long orderId, Authentication authentication) {

    OrderResponse response = orderService.getMyOrder(orderId, authentication.getName());

    return ResponseEntity.ok(response);
  }

  @Operation(
      summary = "Reconcile an existing Stripe payment",
      description = "Verifies an existing paid Stripe session and confirms its order.")
  @PostMapping("/admin/reconcile/{stripeSessionId}")
  public ResponseEntity<Void> reconcileStripePayment(@PathVariable String stripeSessionId) {

    paymentService.reconcileStripePayment(stripeSessionId);

    return ResponseEntity.noContent().build();
  }

  @Operation(
      summary = "Receive Stripe webhook events",
      description = "Verifies Stripe webhook signatures and processes completed payments.")
  @PostMapping("/webhook")
  @ResponseStatus(HttpStatus.OK)
  public void handleStripeWebhook(
      @RequestBody String payload, @RequestHeader("Stripe-Signature") String signature)
      throws SignatureVerificationException {

    stripeWebhookService.handleWebhook(payload, signature);
  }

  @Operation(
      summary = "Cancel an unpaid Stripe checkout",
      description =
          "Expires the Stripe Checkout session and cancels the pending order if payment was not"
              + " completed.")
  @PostMapping("/orders/{orderId}/cancel")
  public ResponseEntity<Void> cancelPayment(
      @PathVariable Long orderId, Authentication authentication) {

    String userEmail = authentication.getName();

    // Vérifier que la commande appartient à l'utilisateur.
    String stripeSessionId = orderService.getMyStripeSessionId(orderId, userEmail);

    // Expirer la session Stripe avant de libérer le stock.
    boolean expired = paymentService.expireCheckoutSession(stripeSessionId);

    if (!expired) {
      return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    // Annuler la commande et restituer le stock.
    orderService.cancelPendingOrder(orderId);

    return ResponseEntity.noContent().build();
  }
}
