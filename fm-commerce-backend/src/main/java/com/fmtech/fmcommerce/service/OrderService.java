package com.fmtech.fmcommerce.service;

import com.fmtech.fmcommerce.dto.OrderItemRequest;
import com.fmtech.fmcommerce.dto.OrderItemResponse;
import com.fmtech.fmcommerce.dto.OrderRequest;
import com.fmtech.fmcommerce.dto.OrderResponse;
import com.fmtech.fmcommerce.entity.Order;
import com.fmtech.fmcommerce.entity.OrderItem;
import com.fmtech.fmcommerce.entity.OrderStatus;
import com.fmtech.fmcommerce.entity.Product;
import com.fmtech.fmcommerce.entity.User;
import com.fmtech.fmcommerce.exception.OrderException;
import com.fmtech.fmcommerce.exception.ProductNotFoundException;
import com.fmtech.fmcommerce.repository.OrderRepository;
import com.fmtech.fmcommerce.repository.ProductRepository;
import com.fmtech.fmcommerce.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

  private final OrderRepository orderRepository;
  private final ProductRepository productRepository;
  private final UserRepository userRepository;

  public OrderService(
      OrderRepository orderRepository,
      ProductRepository productRepository,
      UserRepository userRepository) {

    this.orderRepository = orderRepository;
    this.productRepository = productRepository;
    this.userRepository = userRepository;
  }

  // ==========================================
  // POST : créer une nouvelle commande
  // ==========================================

  @Transactional
  public OrderResponse createOrder(OrderRequest request, String userEmail) {

    Order order = createOrderEntity(request, userEmail);

    Order savedOrder = orderRepository.save(order);

    return toOrderResponse(savedOrder);
  }

  @Transactional
  public Order createAndSavePendingOrder(OrderRequest request, String userEmail) {

    Order order = createOrderEntity(request, userEmail);

    return orderRepository.save(order);
  }

  @Transactional
  public void saveStripeSessionId(Long orderId, String stripeSessionId) {

    Order order =
        orderRepository
            .findByIdWithLock(orderId)
            .orElseThrow(() -> new OrderException("Commande introuvable."));

    if (order.getStatus() != OrderStatus.PENDING) {
      throw new OrderException("La commande n'est plus en attente de paiement.");
    }

    order.setStripeSessionId(stripeSessionId);

    orderRepository.save(order);
  }

  @Transactional
  public Order createOrderEntity(OrderRequest request, String userEmail) {

    User user =
        userRepository
            .findByEmail(userEmail)
            .orElseThrow(() -> new OrderException("Utilisateur introuvable."));

    Order order = new Order();

    order.setUser(user);
    order.setFirstName(request.getFirstName());
    order.setLastName(request.getLastName());
    order.setEmail(request.getEmail());
    order.setPhone(request.getPhone());
    order.setShippingAddress(request.getAddress());
    order.setCity(request.getCity());
    order.setProvince(request.getProvince());
    order.setPostalCode(request.getPostalCode());
    order.setOrderDate(LocalDateTime.now());
    order.setStatus(OrderStatus.PENDING);
    order.setDeliveryMethod(request.getDeliveryMethod());

    BigDecimal totalAmount = BigDecimal.ZERO;

    for (OrderItemRequest itemRequest : request.getItems()) {

      Product product =
          productRepository
              .findByIdWithLock(itemRequest.getProductId())
              .orElseThrow(() -> new ProductNotFoundException(itemRequest.getProductId()));

      if (!product.isActive()) {
        throw new OrderException("Le produit " + product.getName() + " n'est plus disponible.");
      }

      Integer quantity = itemRequest.getQuantity();

      if (product.getStockQuantity() < quantity) {
        throw new OrderException(
            "Stock insuffisant pour le produit : "
                + product.getName()
                + ". Stock disponible : "
                + product.getStockQuantity());
      }

      BigDecimal unitPrice = product.getPrice();

      BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

      product.setStockQuantity(product.getStockQuantity() - quantity);

      OrderItem orderItem = new OrderItem();

      orderItem.setProduct(product);
      orderItem.setQuantity(quantity);
      orderItem.setUnitPrice(unitPrice);
      orderItem.setSubtotal(subtotal);

      order.addItem(orderItem);

      totalAmount = totalAmount.add(subtotal);
    }

    order.setTotalAmount(totalAmount);

    return order;
  }

  // ==========================================
  // GET : récupérer l'historique des commandes
  // ==========================================

  @Transactional(readOnly = true)
  public List<OrderResponse> getMyOrders(String userEmail) {

    return orderRepository.findByUserEmailOrderByOrderDateDesc(userEmail).stream()
        .map(this::toOrderResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public OrderResponse getMyOrder(Long orderId, String userEmail) {

    Order order =
        orderRepository
            .findByIdAndUserEmail(orderId, userEmail)
            .orElseThrow(() -> new OrderException("Commande introuvable."));

    return toOrderResponse(order);
  }

  @Transactional(readOnly = true)
  public String getMyStripeSessionId(Long orderId, String userEmail) {
    return orderRepository
        .findStripeSessionIdByIdAndUserEmail(orderId, userEmail)
        .filter(sessionId -> !sessionId.isBlank())
        .orElseThrow(
            () -> new OrderException("Commande introuvable ou aucune session Stripe associée."));
  }

  @Transactional
  public void cancelPendingOrder(Long orderId) {

    Order order =
        orderRepository
            .findByIdWithLock(orderId)
            .orElseThrow(() -> new OrderException("Commande introuvable."));

    if (order.getStatus() != OrderStatus.PENDING) {
      return;
    }

    for (OrderItem item : order.getItems()) {

      Product product =
          productRepository
              .findByIdWithLock(item.getProduct().getId())
              .orElseThrow(() -> new ProductNotFoundException(item.getProduct().getId()));

      product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
    }

    order.setStatus(OrderStatus.CANCELLED);

    orderRepository.save(order);
  }

  // ==========================================
  // GET : récupérer toutes les commandes (ADMIN)
  // ==========================================

  @Transactional(readOnly = true)
  public List<OrderResponse> getAllOrders() {

    return orderRepository.findAll().stream()
        .sorted((first, second) -> second.getOrderDate().compareTo(first.getOrderDate()))
        .map(this::toOrderResponse)
        .toList();
  }

  // ==========================================
  // PATCH : annuler une commande client
  // ==========================================

  @Transactional
  public OrderResponse cancelOrder(Long orderId, String userEmail) {

    Order order =
        orderRepository
            .findByIdAndUserEmailWithLock(orderId, userEmail)
            .orElseThrow(() -> new OrderException("Commande introuvable."));

    if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
      throw new OrderException("Cette commande ne peut plus être annulée.");
    }

    for (OrderItem item : order.getItems()) {

      Product product =
          productRepository
              .findByIdWithLock(item.getProduct().getId())
              .orElseThrow(() -> new ProductNotFoundException(item.getProduct().getId()));

      product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
    }

    order.setStatus(OrderStatus.CANCELLED);

    return toOrderResponse(orderRepository.save(order));
  }

  // ==========================================
  // PATCH : modifier le statut (ADMIN)
  // ==========================================

  @Transactional
  public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {

    Order order =
        orderRepository
            .findByIdWithLock(orderId)
            .orElseThrow(() -> new OrderException("Commande introuvable."));

    if (!isValidStatusTransition(order.getStatus(), newStatus)) {
      throw new OrderException("Cette transition de statut n'est pas autorisée.");
    }

    // Restaurer le stock uniquement en cas d'annulation
    if (newStatus == OrderStatus.CANCELLED) {

      for (OrderItem item : order.getItems()) {

        Product product =
            productRepository
                .findByIdWithLock(item.getProduct().getId())
                .orElseThrow(() -> new ProductNotFoundException(item.getProduct().getId()));

        product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
      }
    }

    order.setStatus(newStatus);

    return toOrderResponse(orderRepository.save(order));
  }

  private boolean isValidStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {

    return switch (currentStatus) {
      case PENDING -> newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;

      case CONFIRMED -> newStatus == OrderStatus.PROCESSING || newStatus == OrderStatus.CANCELLED;

      case PROCESSING -> newStatus == OrderStatus.SHIPPED;

      case SHIPPED -> newStatus == OrderStatus.DELIVERED;

      case DELIVERED, CANCELLED -> false;
    };
  }

  // ==========================================
  // CONFIRMER LE PAIEMENT STRIPE (WEBHOOK)
  // ==========================================

  @Transactional
  public void confirmStripePayment(String stripeSessionId) {

    Order order =
        orderRepository
            .findByStripeSessionId(stripeSessionId)
            .orElseThrow(
                () -> new OrderException("Commande introuvable pour cette session Stripe."));

    // Un webhook peut être envoyé plusieurs fois par Stripe.
    if (order.getStatus() == OrderStatus.CONFIRMED) {
      return;
    }

    if (order.getStatus() != OrderStatus.PENDING) {
      throw new OrderException("La commande n'est plus en attente de paiement.");
    }

    order.setStatus(OrderStatus.CONFIRMED);

    orderRepository.save(order);
  }

  // ==========================================
  // RECONCILIER LE PAIEMENT STRIPE
  // ==========================================

  @Transactional
  public void reconcileStripePayment(
      String stripeSessionId,
      Long amountTotalInCents,
      String currency,
      String metadataOrderId,
      String clientReferenceId) {

    Order order =
        orderRepository
            .findByStripeSessionId(stripeSessionId)
            .orElseThrow(
                () -> new OrderException("Commande introuvable pour cette session Stripe."));

    if (amountTotalInCents == null
        || order.getTotalAmount().movePointRight(2).longValueExact() != amountTotalInCents) {
      throw new OrderException("Le montant payé ne correspond pas au montant de la commande.");
    }

    if (!"cad".equalsIgnoreCase(currency)) {
      throw new OrderException("La devise du paiement est invalide.");
    }

    String expectedOrderId = order.getId().toString();

    if (!expectedOrderId.equals(metadataOrderId) || !expectedOrderId.equals(clientReferenceId)) {
      throw new OrderException("Les références de la commande ne correspondent pas.");
    }

    // Un appel répété reste idempotent, après validation des données Stripe.
    if (order.getStatus() == OrderStatus.CONFIRMED) {
      return;
    }

    if (order.getStatus() != OrderStatus.PENDING) {
      throw new OrderException("La commande n'est plus en attente de paiement.");
    }

    order.setStatus(OrderStatus.CONFIRMED);

    orderRepository.save(order);
  }

  // ==========================================
  // MÉTHODES PRIVÉES : conversion des réponses
  // ==========================================

  private OrderResponse toOrderResponse(Order order) {

    OrderResponse response = new OrderResponse();

    response.setId(order.getId());
    response.setOrderDate(order.getOrderDate());
    response.setStatus(order.getStatus());
    response.setDeliveryMethod(order.getDeliveryMethod());
    response.setTotalAmount(order.getTotalAmount());

    response.setFirstName(order.getFirstName());
    response.setLastName(order.getLastName());
    response.setEmail(order.getEmail());
    response.setPhone(order.getPhone());

    response.setShippingAddress(order.getShippingAddress());
    response.setCity(order.getCity());
    response.setProvince(order.getProvince());
    response.setPostalCode(order.getPostalCode());

    response.setItems(order.getItems().stream().map(this::toOrderItemResponse).toList());

    return response;
  }

  private OrderItemResponse toOrderItemResponse(OrderItem item) {

    OrderItemResponse response = new OrderItemResponse();

    response.setProductId(item.getProduct().getId());
    response.setProductName(item.getProduct().getName());
    response.setQuantity(item.getQuantity());
    response.setUnitPrice(item.getUnitPrice());
    response.setSubtotal(item.getSubtotal());

    return response;
  }
}
